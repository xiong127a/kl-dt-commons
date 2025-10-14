package com.zb.kl.kldtskeleton.skeleton;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.zb.kl.kldtcommons.entity.DigitalTwinEntityConfig;
import com.zb.kl.kldtmetadata.metadata.annotations.*;
import com.zb.kl.kldtmetadata.types.CategoryType;
import com.zb.kl.kldtmetadata.types.ConfType;
import com.zb.kl.kldtskeleton.digital_system.definition.DigitalSystem;
import com.zb.kl.kldtskeleton.digital_system.definition.DigitalSystemConnParam;
import com.zb.kl.kldtskeleton.entity.AgentState;
import com.zb.kl.kldtskeleton.entity.LocalStoreInfo;
import com.zb.kl.kldtskeleton.service.IA2AServiceProvider;
import com.zb.kl.kldtskeleton.utils.SpringContextUtil;
import com.zb.kl.kldtskeleton.utils.ThreadLocalUtil;
import com.zb.kl.kldtskeleton.utils.ThreadPoolUtil;
import io.a2a.spec.*;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import okhttp3.*;
import org.apache.commons.lang3.StringUtils;
import org.json.JSONArray;
import org.json.JSONObject;
import org.slf4j.MDC;
import org.springframework.http.HttpStatusCode;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.publisher.Sinks;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ThreadPoolExecutor;

/**
 * @date 2025/9/3 10:15
 * @author chenghuikang
 * @version 1.0
 * @description
 **/

@KLConfigurationTables(definitions = {
        @KLConfigurationTable(code = "config", name = "配置", description = "配置", type = ConfType.GENERAL, items = {
                @KLFieldDefinition(code = "obtainAgentCardUrl", name = "获取AgentCard信息的url地址", dataType = "STRING", ordinal = 0),
                @KLFieldDefinition(code = "authSchemas", name = "支持的认证模式", dataType = "STRING_ARRAY", extraInfos = {"required:false"}, ordinal = 1),
                @KLFieldDefinition(code = "credentials", name = "认证信息，如token", dataType = "STRING", extraInfos = {"required:false"}, ordinal = 2),
                @KLFieldDefinition(code = "authParams", name = "认证附件参数", dataType = "JSON", extraInfos = {"required:false"}, ordinal = 3)
        })
})
@KLDigitalSystem(code = "A2AProtocolProxy")
@KLDigitalTwin(code = "A2AProtocolProxy", name = "A2A协议代理", description = "A2A协议代理")
@Slf4j
public class A2AProtocolProxy<T extends DigitalSystemConnParam, E> extends DigitalSystem<T, E> implements IA2AServiceProvider {
    protected String states;
    @Setter
    @Getter
    AgentState agentState = AgentState.IDLE; // 默认IDLE
    //    final InMemoryTaskManager taskManager = SpringContextUtil.getBean(InMemoryTaskManager.class);
    final OkHttpClient okHttpClient = SpringContextUtil.getBean(OkHttpClient.class);
    // 会话id -> 线程id
    protected final Map<String, String> sessionThreadMap = new ConcurrentHashMap<>();
    // 线程id -> 任务取消状态
    protected final Map<String, Boolean> threadCancelMap = new ConcurrentHashMap<>();
    protected final ThreadPoolExecutor executorService = ThreadPoolUtil.createThreadPool("agentExecutePoll");

    // [taskId,sink]
    private final Map<String, Sinks.Many<String>> sinkMap = new ConcurrentHashMap<>();

    @Override
    public void init(DigitalSystemConnParam connParam) {

    }

    @Override
    public void init() {

    }

    @Override
    public boolean checkConnected() {
        return true;
    }

    @Override
    @KLServiceDefinition(code = "agentCard", name = "agentCard", description = "agentCard", category = CategoryType.AGENT)
    @KLServiceResult(code = "result", name = "agentCard", description = "agentCard", dataType = "STRING")
    public String agentCard() {
        try {
            LocalStoreInfo storeInfo = ThreadLocalUtil.getLocalStoreInfo();
            if (storeInfo == null) {
                log.error("引擎模块运行时数据不完整");
                return null;
            }

            DigitalTwinEntityConfig configuration = entityConfigMapper.getByEntityCode(storeInfo.getEntityCode());
            if (configuration == null || StringUtils.isBlank(configuration.getConfigInfo())) {
                log.error("当前智能体[{}]的配置为空，请编辑保存该智能体的配置信息。", storeInfo.getEntityCode());
                return null;
            }

            JSONObject settingInfo = new JSONObject(configuration.getConfigInfo());
            JSONArray config;
            if (!settingInfo.has("config") || (config = settingInfo.getJSONArray("config")).isEmpty()) {
                log.error("当前智能体的配置为空，请编辑保存该智能体的配置信息。");
                return null;
            }

            JSONObject jsonObject = config.getJSONObject(0);
            String obtainAgentCardUrl = jsonObject.getString("obtainAgentCardUrl");

            Request request = new Request.Builder()
                    .url(obtainAgentCardUrl)
                    .build();

            log.info("发起AgentCard请求：[{}]", obtainAgentCardUrl);
            try (Response response = okHttpClient.newCall(request).execute()) {
                if (!response.isSuccessful()) {
                    log.error("请求出错{}", response);
                    return null;
                }

                ResponseBody body = response.body();
                if (null == body) {
                    log.error("请求A2A实例未返回结果");
                    return null;
                }
                return body.string();
            } catch (Exception e) {
                log.error("请求A2A实例出错", e);
                return null;
            }
        } catch (Exception e) {
            log.error("获取A2A实例信息AgentCard出错", e);
            return null;
        }
    }

    @Override
    @KLServiceDefinition(code = "executeTaskBlock", name = "阻塞回复用户提问", description = "阻塞回复用户提问", category = CategoryType.AGENT)
    @KLServiceResult(code = "result", name = "任务执行结果", description = "任务执行结果", dataType = "MONO")
    public Mono<String> executeTaskBlock(
            @KLServiceParameter(code = "task", name = "页面A2A请求JSON字符串", description = "页面A2A请求JSON字符串", dataType = "STRING", extraInfos = {"isRequired:true"}) String task,
            @KLServiceParameter(code = "userId", name = "用户id", description = "用户id", dataType = "STRING", extraInfos = {"isRequired:true"}) String userId,
            @KLServiceParameter(code = "sessionId", name = "会话id", description = "会话id", dataType = "STRING", extraInfos = {"isRequired:true"}) String sessionId,
            @KLServiceParameter(code = "satoken", name = "satoken", description = "satoken", dataType = "STRING", extraInfos = {"isRequired:false"}) String satoken,
            @KLServiceParameter(code = "withPlan", name = "是否使用规划功能", description = "是否使用规划功能：是-true，否-false", dataType = "BOOLEAN", extraInfos = {"isRequired:false"}) Boolean withPlan,
            @KLServiceParameter(code = "historicalQuantity", name = "请求大模型时，携带的会话历史记录数量", description = "请求大模型时，携带的会话历史记录数量（每次prompt提问属于一次历史记录）",
                    dataType = "INT", extraInfos = {"isRequired:false"}) Integer historicalQuantity,
            @KLServiceParameter(code = "agentEntityCode", name = "agentEntityCode", description = "智能体编码", dataType = "STRING", extraInfos = {"isRequired:true"}) String agentEntityCode) {
        try {
            log.info("执行任务:{}", task);

            String agentCardStr = agentCard();
            if (null == agentCardStr) {
                log.error("获取A2A实例信息AgentCard出错");
                throw new RuntimeException("获取A2A实例信息AgentCard出错");
            }

            SendMessageRequest sendMessageRequest = objectMapper.readValue(task, SendMessageRequest.class);

            MessageSendParams params = sendMessageRequest.getParams();
            Message message = params.message();
            SendMessageRequest changedMessageRequest = new SendMessageRequest.Builder()
                    .id(sendMessageRequest.getId())
                    .method(sendMessageRequest.getMethod())
                    .jsonrpc(sendMessageRequest.getJsonrpc())
                    .params(new MessageSendParams.Builder().configuration(params.configuration())
                            .metadata(params.metadata())
                            .message(new Message.Builder(message)
                                    .role(Message.Role.USER)
                                    .messageId(UUID.randomUUID().toString())
                                    .taskId("SUPPLEMENT_" + message.getTaskId())
                                    .parts(message.getParts())
                                    .contextId("SUPPLEMENT_" + message.getContextId()).build()).build()).build();

            String documentEntityCode = "ENTITY_document_" + agentEntityCode.replace("ENTITY_agent_", "");

            Map<String, String> extension = Map.of("entityCode", documentEntityCode,
                    "userId", userId,
                    "satoken", satoken);

            String requestBodyStr = objectMapper.writeValueAsString(changedMessageRequest);
            Request request = new Request.Builder()
                    .url(objectMapper.readValue(agentCardStr, AgentCard.class).url())
                    .header("ExtraInfo", objectMapper.writeValueAsString(extension))
                    .header("Content-Type", "application/json")
                    .post(RequestBody.create(requestBodyStr, MediaType.parse("application/json")))
                    .build();

            log.info("发起A2A补充参数请求：[url={} requestBody={}]", request.url(), requestBodyStr);

            // 将补充参数信息填充到会话记录中
            TaskArtifactUpdateEvent updateEvent = new TaskArtifactUpdateEvent.Builder()
                    .taskId(message.getTaskId())
                    .artifact(new Artifact.Builder().artifactId(UUID.randomUUID().toString())
                            .parts(message.getParts()).build())
                    .metadata(Map.of("isSupplement", true))
                    .contextId(message.getContextId()).build();
            SendStreamingMessageResponse sendStreamingMessageResponse = new SendStreamingMessageResponse(sendMessageRequest.getId(), updateEvent);
            sinkMap.get(message.getTaskId()).tryEmitNext(objectMapper.writeValueAsString(sendStreamingMessageResponse));

            Object error = "";
            try (Response response = okHttpClient.newCall(request).execute()) {
                log.info("A2A补充参数请求结果：[{}]", response);
                if (!response.isSuccessful()) {
                    log.error("请求出错{}", response);
                    throw new RuntimeException("请求出错");
                }

                if (null == response.body()) {
                    log.error("请求A2A实例未返回结果");
                    return Mono.empty();
                }

                Map<String, Object> resultMap = objectMapper.readValue(response.body().string(), new TypeReference<>() {
                });
                error = resultMap.get("error");
                if (null != error) {
                    log.error("补充参数出错[detailsMsg={}]", error);
                    return Mono.just(objectMapper.writeValueAsString(error));
                }

                return Mono.empty();
            } catch (Exception e) {
                log.error("补充参数出错", e);
                return Mono.just(objectMapper.writeValueAsString(error));
            }
        } catch (Exception e) {
            log.error("补充参数请求出错", e);
            return Mono.just("补充参数请求出错，具体请查看后台日志");
        } finally {
            removeSessionThreadMap(sessionId);
        }
    }

    private void removeSessionThreadMap(String sessionId) {
        String threadId = sessionThreadMap.remove(sessionId);
        if (null != threadId) {
            this.threadCancelMap.remove(threadId);
        }
    }

    @Override
    @KLServiceDefinition(code = "executeTask", name = "流式回复用户提问", description = "流式回复用户提问", category = CategoryType.AGENT)
    @KLServiceResult(code = "result", name = "任务执行结果", description = "任务执行结果", dataType = "STREAM")
    public Flux<String> executeTask(
            @KLServiceParameter(code = "task", name = "页面A2A请求JSON字符串", description = "页面A2A请求JSON字符串", dataType = "STRING", extraInfos = {"isRequired:true"}) String task,
            @KLServiceParameter(code = "userId", name = "用户id", description = "用户id", dataType = "STRING", extraInfos = {"isRequired:true"}) String userId,
            @KLServiceParameter(code = "sessionId", name = "会话id", description = "会话id", dataType = "STRING", extraInfos = {"isRequired:true"}) String sessionId,
            @KLServiceParameter(code = "satoken", name = "satoken", description = "satoken", dataType = "STRING", extraInfos = {"isRequired:false"}) String satoken,
            @KLServiceParameter(code = "withPlan", name = "是否使用规划功能", description = "是否使用规划功能：是-true，否-false", dataType = "BOOLEAN", extraInfos = {"isRequired:false"}) Boolean withPlan,
            @KLServiceParameter(code = "historicalQuantity", name = "请求大模型时，携带的会话历史记录数量", description = "请求大模型时，携带的会话历史记录数量（每次prompt提问属于一次历史记录）",
                    dataType = "INT", extraInfos = {"isRequired:false"}) Integer historicalQuantity,
            @KLServiceParameter(code = "agentEntityCode", name = "agentEntityCode", description = "智能体编码", dataType = "STRING", extraInfos = {"isRequired:true"}) String agentEntityCode) {
        log.info("执行任务:task={} userId={} sessionId={} withPlan={}", task, userId, sessionId, withPlan);

        // 创建一个 Sink，用于发布实时数据流
        Sinks.Many<String> eventSink = Sinks.many().multicast().onBackpressureBuffer();
        try {
            String agentCardStr = agentCard();
            if (null == agentCardStr) {
                log.error("获取A2A实例信息AgentCard出错");
                eventSink.tryEmitNext("获取A2A实例信息AgentCard出错");
                eventSink.tryEmitComplete();
                return eventSink.asFlux();
            }

            LocalStoreInfo localStoreInfo = ThreadLocalUtil.getLocalStoreInfo();
            executorService.execute(() -> {
                try {
                    ThreadLocalUtil.setLocalStoreInfo(localStoreInfo);
                    String a2aUrl = objectMapper.readValue(agentCardStr, AgentCard.class).url();

                    log.info("发起外部A2A请求：[url={} requestBody={}]", a2aUrl, task);

                    String documentEntityCode = "ENTITY_document_" + agentEntityCode.replace("ENTITY_agent_", "");

                    SendStreamingMessageRequest sendStreamingMessageRequest = DigitalTwin.objectMapper.readValue(task, SendStreamingMessageRequest.class);
                    final String taskId = sendStreamingMessageRequest.getParams().message().getTaskId();
                    sinkMap.put(taskId, eventSink);

                    WebClient.create()
                            .post()
                            .uri(a2aUrl)
                            .headers(headers -> {
                                headers.set("Content-Type", "application/json");
                                headers.set("X-Trace-Id", MDC.get("traceId"));
                                headers.set("Accept", "text/event-stream");

                                Map<String, String> extension = Map.of("entityCode", documentEntityCode,
                                        "userId", userId,
                                        "satoken", satoken);
                                try {
                                    headers.set("ExtraInfo", objectMapper.writeValueAsString(extension));
                                } catch (JsonProcessingException e) {
                                    throw new RuntimeException(e);
                                }
                            })
                            .bodyValue(task)
                            .retrieve()
                            .onStatus(HttpStatusCode::is4xxClientError, r ->
                                    r.bodyToMono(String.class).map(body ->
                                            new RuntimeException("Client error: " + body))
                            )
                            .bodyToFlux(String.class)
                            .<String>handle((s, sink) -> {
                                log.info("外部A2A [{}]返回结果：{}", localStoreInfo.getEntityCode(), s);

                                try {
                                    SendStreamingMessageResponse sendStreamingMessageResponse = DigitalTwin.objectMapper.readValue(s, SendStreamingMessageResponse.class);
                                    StreamingEventKind streamingEventKind = sendStreamingMessageResponse.getResult();
                                    if (streamingEventKind instanceof TaskStatusUpdateEvent taskStatusUpdateEvent) {

                                        TaskStatus status = taskStatusUpdateEvent.getStatus();
                                        if (TaskState.INPUT_REQUIRED == status.state()) {
                                            TaskStatusUpdateEvent updateEvent = new TaskStatusUpdateEvent.Builder()
                                                    .taskId(taskStatusUpdateEvent.getTaskId())
                                                    .contextId(taskStatusUpdateEvent.getContextId())
                                                    .isFinal(taskStatusUpdateEvent.isFinal())
                                                    .status(status)
                                                    .metadata(Map.of("entityCode", localStoreInfo.getEntityCode()))
                                                    .build();

                                            SendStreamingMessageResponse messageResponse = new SendStreamingMessageResponse(sendStreamingMessageResponse.getId(), updateEvent);
                                            eventSink.tryEmitNext(DigitalTwin.objectMapper.writeValueAsString(messageResponse));
                                            return;
                                        }
                                    }

                                    eventSink.tryEmitNext(DigitalTwin.objectMapper.writeValueAsString(sendStreamingMessageResponse));
                                } catch (JsonProcessingException e) {
                                    // 兼容markdown_agent todo
                                    try {
                                        TaskStatusUpdateEvent taskStatusUpdateEvent = DigitalTwin.objectMapper.readValue(s, TaskStatusUpdateEvent.class);
                                        SendStreamingMessageResponse messageResponse = new SendStreamingMessageResponse(UUID.randomUUID().toString(), taskStatusUpdateEvent);
                                        eventSink.tryEmitNext(DigitalTwin.objectMapper.writeValueAsString(messageResponse));
                                        return;
                                    } catch (Exception agentException) {
                                        log.error("外部A2A [{}]返回结果解析失败，非markdown_agent：{}", localStoreInfo.getEntityCode(), s);
                                    }

                                    eventSink.tryEmitError(e);
                                }
                            })
                            .doOnComplete(() -> {
                                log.info("外部A2A智能体[{}]任务执行完成", localStoreInfo.getEntityCode());
                                eventSink.tryEmitComplete();
                                if (null != taskId) {
                                    sinkMap.remove(taskId);
                                }
                            })
                            .publish()
                            .connect();
                } catch (Exception e) {
                    log.error("调用外部A2A智能体失败", e);
                    eventSink.tryEmitError(e);
                } finally {
                    ThreadLocalUtil.clear();
                }
            });

            return eventSink.asFlux();
        } catch (Exception e) {
            log.error("调用外部A2A智能体失败", e);
            eventSink.tryEmitNext(String.format("调用外部A2A智能体失败[%s]", e.getMessage()));
            eventSink.tryEmitComplete();
            return eventSink.asFlux();
        }
    }

    public Flux<String> interruptExecutionReturn(Sinks.Many<String> sink, String msg) {
        setAgentState(AgentState.IDLE);
        log.warn(msg);
        if (null != sink) {
            sink.tryEmitNext(msg);
            sink.tryEmitComplete();
            return sink.asFlux();
        }

        return null;
    }

    @Override
    public Flux<String> resubscribe(String task, String userId, String sessionId) {
        return null;
    }

    @Override
    public Task getTask(String taskId, Integer historyLength) {
        return null;
    }

    @Override
    public boolean cancelTask(String taskId, String sessionId) {
        log.info("Cancelling task: {}", taskId);
        return true;
    }

    @Override
    public boolean sendPushNotification(PushNotificationConfig request, String task, String userId, String sessionId) {
        return false;
    }

    @Override
    public void receivePushNotification(String taskId, String task, String userId, String sessionId) {

    }
}
