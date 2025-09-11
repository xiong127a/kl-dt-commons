package com.zb.kl.kldtmetadata.a2a.core;

import com.fasterxml.jackson.core.JacksonException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.zb.kl.kldtmetadata.a2a.domain.Method;
import com.zb.kl.kldtmetadata.a2a.domain.entity.AgentCard;
import com.zb.kl.kldtmetadata.a2a.domain.error.InvalidRequestError;
import com.zb.kl.kldtmetadata.a2a.domain.error.JSONParseError;
import com.zb.kl.kldtmetadata.a2a.domain.error.MethodNotFoundError;
import com.zb.kl.kldtmetadata.a2a.domain.message.*;
import com.zb.kl.kldtmetadata.a2a.server.A2AServer;
import com.zb.kl.kldtmetadata.a2a.util.Util;
import jakarta.validation.ValidationException;
import jakarta.validation.Validator;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.web.servlet.function.RouterFunction;
import org.springframework.web.servlet.function.RouterFunctions;
import org.springframework.web.servlet.function.ServerRequest;
import org.springframework.web.servlet.function.ServerResponse;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.time.Duration;
import java.util.Collections;
import java.util.Map;

/**
 * @author PheonixHkbxoic
 */
@Data
@Slf4j
public class WebMvcSseServerAdapter implements ServerAdapter {
    private ObjectMapper om;
    private String messageEndpoint = "/a2a/api/{abilitycode}/entity/{entitycode}/userid/{userid}";
    private String agentCardEndpoint = "/.well-known/agent.json";
    private String jwksEndpoint = "/.well-known/jwks.json";
    private final AgentCard agentCard;
    private final RouterFunction<ServerResponse> routerFunction;
    private TaskManager taskManager;
    private Validator validator;
    private PushNotificationSenderAuth auth;

    private volatile boolean isClosing = true;
    private final A2AServer server;

    public WebMvcSseServerAdapter(AgentCard agentCard, TaskManager taskManager, Validator validator, PushNotificationSenderAuth auth) {
        this(new ObjectMapper(), null, null, agentCard, taskManager, validator, null, auth);
    }

    public WebMvcSseServerAdapter(ObjectMapper objectMapper, String messageEndpoint,
                                  String agentCardEndpoint, AgentCard agentCard, TaskManager taskManager,
                                  Validator validator, String jwksEndpoint, PushNotificationSenderAuth auth) {
        om = objectMapper;
        if (messageEndpoint != null) {
            this.messageEndpoint = messageEndpoint;
        }
        if (agentCardEndpoint != null) {
            this.agentCardEndpoint = agentCardEndpoint;
        }
        if (jwksEndpoint != null) {
            this.jwksEndpoint = jwksEndpoint;
        }
        this.agentCard = agentCard;
        this.taskManager = taskManager;
        this.validator = validator;
        this.auth = auth;
        this.routerFunction = RouterFunctions.route()
                .GET(this.agentCardEndpoint, this::handleAgentCard)
                .GET(this.jwksEndpoint, this::handleJwks)
                .POST(this.messageEndpoint, this::handleMessage)
                .build();
        this.server = new A2AServer(this.agentCard, this);
    }

    @Override
    public Mono<Void> closeGracefully() {
        this.isClosing = true;
        return this.taskManager.closeGracefully();
    }

    @Override
    public void start() {
        this.isClosing = false;
    }

    @Override
    public A2AServer getServer() {
        return this.server;
    }

    private ServerResponse handleAgentCard(ServerRequest request) {
        if (this.isClosing) {
            return ServerResponse.status(HttpStatus.SERVICE_UNAVAILABLE).body("Server is shutting down");
        }

        try {
            return ServerResponse.ok().body(agentCard);
        } catch (Exception e) {
            log.error("Failed to get agent card: {}", e.getMessage());
            return ServerResponse.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * 生成认证信息
     * @param request
     * @return
     */
    private ServerResponse handleJwks(ServerRequest request) {
        if (this.isClosing) {
            return ServerResponse.status(HttpStatus.SERVICE_UNAVAILABLE).body("Server is shutting down");
        }
        try {
            Map<String, Object> data = Collections.singletonMap("keys", Collections.singletonList(auth.getPublicKey().toJSONObject()));
            return ServerResponse.ok().body(data);
        } catch (Exception e) {
            log.error("Failed to get agent card: {}", e.getMessage());
            return ServerResponse.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @SuppressWarnings("unchecked")
    private ServerResponse handleMessage(ServerRequest request) {
        if (this.isClosing) {
            return ServerResponse.status(HttpStatus.SERVICE_UNAVAILABLE).body("Server is shutting down");
        }

        JsonRpcRequest<Object> req;
        try {
            String body = request.body(String.class);
            req = om.readValue(body, JsonRpcRequest.class);

            String abilityCode = request.pathVariable("abilitycode");
            String entityCode = request.pathVariable("entitycode");
            String userId = request.pathVariable("userid");
            // streaming request
            if (Method.isSse(req.getMethod())) {
                return this.handleRequestSse(req, abilityCode, entityCode, userId);
            }

            // common request
            return handleRequest(req, abilityCode, entityCode, userId);
        } catch (JacksonException e) {
            log.error("json parse error: {}", e.getMessage(), e);
            return ServerResponse.badRequest().body(new JSONParseError());
        } catch (IllegalArgumentException | IllegalStateException | ValidationException e) {
            log.error("invalid request error: {}", e.getMessage(), e);
            return ServerResponse.badRequest().body(new InvalidRequestError(e.getMessage()));
        } catch (Exception e) {
            log.error("handle request error: {}", e.getMessage(), e);
            return ServerResponse.status(HttpStatus.INTERNAL_SERVER_ERROR).body(new InternalError());
        }
    }


    public <T> ServerResponse handleRequestSse(JsonRpcRequest<T> request, String abilityCode, String entityCode, String userId) {
        Mono<? extends JsonRpcResponse<?>> monoResponse;
        String taskId;
        if (Method.TASKS_SENDSUBSCRIBE.equalsIgnoreCase(request.getMethod())) {
            SendTaskStreamingRequest req = om.convertValue(request, new TypeReference<>() {
            });
            Util.validate(validator, req);
            monoResponse = taskManager.onSendTaskSubscribe(req, abilityCode, entityCode, userId);
            taskId = req.getParams().getId();
        } else if (Method.TASKS_RESUBSCRIBE.equalsIgnoreCase(request.getMethod())) {
            TaskResubscriptionRequest req = om.convertValue(request, new TypeReference<>() {
            });
            Util.validate(validator, req);
            monoResponse = taskManager.onResubscribeTask(req);
            taskId = req.getParams().getId();
        } else {
            return ServerResponse.badRequest().body(new MethodNotFoundError());
        }

        // exception return rpcResponse
        return monoResponse
                // business error return status ok
                .flatMap(error -> Mono.just(ServerResponse.ok().body(error)))
                // sse response
                .switchIfEmpty(Mono.fromSupplier(() -> ServerResponse.sse(sseBuilder -> {
                    sseBuilder.onComplete(() -> log.debug("SSE connection completed for request: {}", request.getId()));
                    sseBuilder.onTimeout(() -> log.debug("SSE connection timed out for request: {}", request.getId()));

                    // sse handle
                    taskManager.dequeueEvent(taskId)
                            .subscribeOn(Schedulers.boundedElastic())
                            .doOnError(sseBuilder::error)
                            .doOnComplete(sseBuilder::complete)
                            .subscribe(updateEvent -> {
                                log.debug("dequeueEvent taskId: {}, updateEvent: {}", taskId, updateEvent);
                                this.sendMessage(sseBuilder, taskId, new SendTaskStreamingResponse(request.getId(), updateEvent));
                            });
                }, Duration.ofMinutes(5))))
                .block();
    }

    public void sendMessage(ServerResponse.SseBuilder sseBuilder, String sessionId, JsonRpcMessage message) {
        try {
            sseBuilder.id(sessionId).event(EVENT_MESSAGE).data(message);
        } catch (Exception e) {
            log.error("Failed to send message to session {}: {}", sessionId, e.getMessage());
            sseBuilder.error(e);
        }
    }

    public <T> ServerResponse handleRequest(JsonRpcRequest<T> request, String abilityCode, String entityCode, String userId) {
        Mono<? extends JsonRpcResponse<?>> response;
        if (Method.TASKS_GET.equalsIgnoreCase(request.getMethod())) {
            GetTaskRequest req = om.convertValue(request, new TypeReference<>() {
            });
            Util.validate(validator, req);
            response = taskManager.onGetTask(req);
        } else if (Method.TASKS_SEND.equalsIgnoreCase(request.getMethod())) {
            SendTaskRequest req = om.convertValue(request, new TypeReference<>() {
            });
            Util.validate(validator, req);
            response = taskManager.onSendTask(req, abilityCode, entityCode, userId);
        } else if (Method.TASKS_CANCEL.equalsIgnoreCase(request.getMethod())) {
            CancelTaskRequest req = om.convertValue(request, new TypeReference<>() {
            });
            Util.validate(validator, req);
            response = taskManager.onCancelTask(req);
        } else {
            return ServerResponse.badRequest().body(Mono.just(new MethodNotFoundError()));
        }
        return ServerResponse.ok().body(response);
    }

}


