package com.zb.kl.kldtmetadata.a2a.core;

import cn.hutool.core.date.DateUtil;
import com.fasterxml.jackson.core.JacksonException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.zb.kl.kldtcommons.common.AIConstant;
import com.zb.kl.kldtmetadata.a2a.domain.Method;
import com.zb.kl.kldtmetadata.a2a.server.A2AServer;
import com.zb.kl.kldtmetadata.a2a.util.Util;
import io.a2a.spec.*;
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

import java.lang.InternalError;
import java.time.Duration;
import java.util.Map;

/**
 * @author PheonixHkbxoic
 */
@Data
@Slf4j
public class WebMvcSseServerAdapter implements ServerAdapter {
    private ObjectMapper om;
    private String messageEndpoint = "/a2a/api/{abilitycode}/entity/{entitycode}/userid/{userid}/satoken/{satoken}";
    private String agentCardEndpoint = "/.well-known/agent.json";
    private String jwksEndpoint = "/.well-known/jwks.json";
    private final RouterFunction<ServerResponse> routerFunction;
    private TaskManager taskManager;
    private Validator validator;

    private volatile boolean isClosing = true;
    private final A2AServer server;

    public WebMvcSseServerAdapter(TaskManager taskManager, Validator validator) {
        this(new ObjectMapper(), null, null, taskManager, validator, null);
    }

    public WebMvcSseServerAdapter(ObjectMapper objectMapper, String messageEndpoint,
                                  String agentCardEndpoint, TaskManager taskManager,
                                  Validator validator, String jwksEndpoint) {
        om = objectMapper;
        om.registerModule(new JavaTimeModule());
        if (messageEndpoint != null) {
            this.messageEndpoint = messageEndpoint;
        }
        if (agentCardEndpoint != null) {
            this.agentCardEndpoint = agentCardEndpoint;
        }
        if (jwksEndpoint != null) {
            this.jwksEndpoint = jwksEndpoint;
        }
        this.taskManager = taskManager;
        this.validator = validator;
        this.routerFunction = RouterFunctions.route()
                .POST(this.messageEndpoint, this::handleMessage)
                .build();
        this.server = new A2AServer(this);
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

    @SuppressWarnings("unchecked")
    private ServerResponse handleMessage(ServerRequest request) {
        if (this.isClosing) {
            return ServerResponse.status(HttpStatus.SERVICE_UNAVAILABLE).body("Server is shutting down");
        }

//        JSONRPCRequest<Object> req;
        Map<String, Object> req;
        try {
            String body = request.body(String.class);
//            req = om.readValue(body, map.class);
            req = om.readValue(body, Map.class);

            String abilityCode = request.pathVariable("abilitycode");
            String entityCode = request.pathVariable("entitycode");
            String userId = request.pathVariable("userid");
            String satoken = request.pathVariable("satoken");
            // streaming request
            if (Method.isSse(req.get("method").toString())) {
                return this.handleRequestSse(req, abilityCode, entityCode, userId, satoken);
            }

            // common request
            return handleRequest(req, abilityCode, entityCode, userId, satoken);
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


    public <T> ServerResponse handleRequestSse(Map<String, Object> request, String abilityCode, String entityCode, String userId, String satoken) {
        Mono<? extends JSONRPCResponse<?>> monoResponse;
        String taskId;
        if (Method.MESSAGE_STREAM.equalsIgnoreCase(request.get("method").toString())) {
            SendStreamingMessageRequest req = om.convertValue(request, new TypeReference<>() {
            });
            Util.validate(validator, req);
            monoResponse = taskManager.onSendTaskSubscribe(req, abilityCode, entityCode, userId, satoken);
            taskId = req.getParams().message().getTaskId();
        } else {
            return ServerResponse.badRequest().body(new MethodNotFoundError());
        }

        // exception return rpcResponse
        return monoResponse
                // business error return status ok
                .flatMap(error -> Mono.just(ServerResponse.ok().body(error)))
                // sse response
                .switchIfEmpty(Mono.fromSupplier(() -> ServerResponse.sse(sseBuilder -> {
                    sseBuilder.onComplete(() -> log.debug("SSE connection completed for request: {}", taskId));
                    sseBuilder.onTimeout(() -> log.debug("SSE connection timed out for request: {}", taskId));

                    // sse handle
                    taskManager.dequeueEvent(taskId)
                            .subscribeOn(Schedulers.boundedElastic())
                            .doOnError(sseBuilder::error)
                            .doOnComplete(sseBuilder::complete)
                            .subscribe(updateEvent -> {
                                log.debug("dequeueEvent taskId: {}, updateEvent: {}", taskId, updateEvent);
                                this.sendMessage(sseBuilder, taskId, new SendStreamingMessageResponse(request.get("id"), updateEvent));
                            });
                }, Duration.ofMinutes(10))))
                .block();
    }

    public void sendMessage(ServerResponse.SseBuilder sseBuilder, String taskId, JSONRPCMessage message) {
        try {
            if (message instanceof SendStreamingMessageResponse streamingMessageResponse) {
                StreamingEventKind result = streamingMessageResponse.getResult();

                // 接收到内部子智能体的消息后，将子智能体的任务id前缀切除，通过协同智能体的sseBuilder对象返回到SSE通道中
                if (taskId.startsWith(AIConstant.SUB_TASK)) {

                    // 子智能体处理完后往规划智能体发送消息
                    boolean isSubAgentSendReq = false;
                    StreamingEventKind streamingEventKind = null;
                    if (result instanceof TaskArtifactUpdateEvent taskArtifactUpdateEvent) {
                        // 子智能体处理将数据返回给规划智能体前，任务id前缀没有切除
                        if (taskArtifactUpdateEvent.getTaskId().startsWith(AIConstant.SUB_TASK)) {
                            isSubAgentSendReq = true;
                        }
                        streamingEventKind = new TaskArtifactUpdateEvent.Builder()
                                .taskId(taskId.replace(AIConstant.SUB_TASK, ""))
                                .artifact(taskArtifactUpdateEvent.getArtifact())
                                .contextId(taskArtifactUpdateEvent.getContextId())
                                .append(taskArtifactUpdateEvent.isAppend())
                                .lastChunk(taskArtifactUpdateEvent.isLastChunk())
                                .metadata(taskArtifactUpdateEvent.getMetadata())
                                .build();

                    } else if (result instanceof TaskStatusUpdateEvent taskStatusUpdateEvent) {
                        if (taskStatusUpdateEvent.getTaskId().startsWith(AIConstant.SUB_TASK)) {
                            isSubAgentSendReq = true;
                        }
                        streamingEventKind = new TaskStatusUpdateEvent.Builder()
                                .taskId(taskId.replace(AIConstant.SUB_TASK, ""))
                                .isFinal(taskStatusUpdateEvent.isFinal())
                                .status(taskStatusUpdateEvent.getStatus())
                                .metadata(taskStatusUpdateEvent.getMetadata())
                                .contextId(taskStatusUpdateEvent.getContextId())
                                .build();
                    }

                    if (isSubAgentSendReq) {
                        SendStreamingMessageResponse messageResponse = new SendStreamingMessageResponse(streamingMessageResponse.getId(), streamingEventKind);
                        log.info("通过A2A协议往协同规划智能体推送SSE事件消息[taskId={}] [dateTime={}] [message={}]", taskId, DateUtil.now(), om.writeValueAsString(messageResponse));
                        // 内部子智能体返回数据到子智能体的SSE通道中
                        sseBuilder.id(taskId).event(EVENT_MESSAGE).data(messageResponse);
                        return;
                    }
                } else if (result instanceof TaskArtifactUpdateEvent taskArtifactUpdateEvent
                        && taskArtifactUpdateEvent.getMetadata() != null
                        && taskArtifactUpdateEvent.getMetadata().containsKey("isSupplement")) {
                    // 如果是补充参数填充会话记录，则不往前端发送
                    log.info("补充信息不往前端推送[{}]", result);
                }
                // 接收到内部子智能体的消息后，通过规划智能体的通道推送给前端
                log.info("通过A2A协议往外推送SSE事件消息[taskId={}] [dateTime={}] [message={}]", taskId, DateUtil.now(), om.writeValueAsString(message));
                sseBuilder.id(taskId.replace(AIConstant.SUB_TASK, "")).event(EVENT_MESSAGE).data(message);
            }
        } catch (Exception e) {
            log.error("Failed to send message to session {}: {}", taskId, e.getMessage());
            sseBuilder.error(e);
        }
    }

    public <T> ServerResponse handleRequest(Map<String, Object> request, String abilityCode, String entityCode, String userId, String satoken) {
        Mono<? extends JSONRPCResponse<?>> response;
        String method = request.get("method").toString();
        if (Method.TASKS_GET.equalsIgnoreCase(method)) {
            GetTaskRequest req = om.convertValue(request, new TypeReference<>() {
            });
            Util.validate(validator, req);
            response = taskManager.onGetTask(req);
        } else if (Method.MESSAGE_SEND.equalsIgnoreCase(method)) {
            SendMessageRequest req = om.convertValue(request, new TypeReference<>() {
            });
            Util.validate(validator, req);
            response = taskManager.onSendTask(req, abilityCode, entityCode, userId, satoken);
        } else if (Method.TASKS_CANCEL.equalsIgnoreCase(method)) {
            CancelTaskRequest req = om.convertValue(request, new TypeReference<>() {
            });
            Util.validate(validator, req);
            response = taskManager.onCancelTask(req, abilityCode, entityCode, userId);
        } else {
            return ServerResponse.badRequest().body(Mono.just(new MethodNotFoundError()));
        }
        return ServerResponse.ok().body(response);
    }

}


