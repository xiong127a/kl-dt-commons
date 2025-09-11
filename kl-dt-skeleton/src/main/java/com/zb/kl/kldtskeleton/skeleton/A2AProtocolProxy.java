package com.zb.kl.kldtskeleton.skeleton;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.zb.kl.kldtcommons.entity.DigitalTwinEntityConfig;
import com.zb.kl.kldtcommons.utils.SnowflakeIdWorker;
import com.zb.kl.kldtmetadata.a2a.domain.entity.*;
import com.zb.kl.kldtmetadata.a2a.domain.message.JsonRpcResponse;
import com.zb.kl.kldtmetadata.a2a.domain.message.SendTaskRequest;
import com.zb.kl.kldtmetadata.a2a.domain.message.SendTaskResponse;
import com.zb.kl.kldtmetadata.a2a.domain.message.SendTaskStreamingRequest;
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
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import okhttp3.*;
import org.apache.commons.lang3.StringUtils;
import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.http.HttpStatusCode;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.publisher.Sinks;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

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
    protected final SnowflakeIdWorker idWorker = new SnowflakeIdWorker(1, 1);
    protected final ExecutorService executorService = Executors.newFixedThreadPool(10);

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
                log.error("当前智能体的配置为空，请编辑保存该智能体的配置信息。");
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
            @KLServiceParameter(code = "task", name = "用户问题", description = "用户问题", dataType = "STRING", extraInfos = {"isRequired:true"}) String task,
            @KLServiceParameter(code = "userId", name = "用户id", description = "用户id", dataType = "STRING", extraInfos = {"isRequired:true"}) String userId,
            @KLServiceParameter(code = "sessionId", name = "会话id", description = "会话id", dataType = "STRING", extraInfos = {"isRequired:true"}) String sessionId,
            @KLServiceParameter(code = "withPlan", name = "是否使用规划功能", description = "是否使用规划功能：是-true，否-false", dataType = "BOOLEAN", extraInfos = {"isRequired:false"}) Boolean withPlan,
            @KLServiceParameter(code = "historicalQuantity", name = "请求大模型时，携带的会话历史记录数量", description = "请求大模型时，携带的会话历史记录数量（每次prompt提问属于一次历史记录）",
                    dataType = "INT", extraInfos = {"isRequired:false"}) Integer historicalQuantity) {
        try {
            log.info("执行任务:{}", task);

            String agentCardStr = agentCard();
            if (null == agentCardStr) {
                log.error("获取A2A实例信息AgentCard出错");
                return Mono.just("获取A2A实例信息AgentCard出错");
            }

            SendTaskRequest sendTaskRequest = new SendTaskRequest(TaskSendParams.builder()
                    .id(idWorker.nextId() + "")
                    .sessionId(sessionId)
                    .message(Message.builder().role(Role.USER).parts(List.of(new TextPart(task))).build())
                    .build());
            Request request = new Request.Builder()
                    .url(objectMapper.readValue(agentCardStr, AgentCard.class).getUrl())
                    .post(RequestBody.create(DigitalTwin.objectMapper.writeValueAsString(sendTaskRequest), MediaType.get("application/json")))
                    .build();

            try (Response response = okHttpClient.newCall(request).execute()) {
                if (!response.isSuccessful()) {
                    log.error("请求出错{}", response);
                    return Mono.just("请求出错");
                }

                if (null == response.body()) {
                    log.error("请求A2A实例未返回结果");
                    return Mono.just("请求A2A实例未返回结果");
                }

                JsonRpcResponse<SendTaskResponse> jsonRpcResponse = DigitalTwin.objectMapper.readValue(response.body().string(), new TypeReference<>() {
                });

                List<Artifact> artifacts = jsonRpcResponse.getResult().getResult().getArtifacts();
                return Mono.just(DigitalTwin.objectMapper.writeValueAsString(artifacts));
            } catch (Exception e) {
                log.error("请求A2A实例出错", e);
                return Mono.just("请求A2A实例出错");
            }
        } catch (Exception e) {
            log.error("请求出错", e);
            return Mono.just("请求出错");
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
            @KLServiceParameter(code = "task", name = "用户问题", description = "用户问题", dataType = "STRING", extraInfos = {"isRequired:true"}) String task,
            @KLServiceParameter(code = "userId", name = "用户id", description = "用户id", dataType = "STRING", extraInfos = {"isRequired:true"}) String userId,
            @KLServiceParameter(code = "sessionId", name = "会话id", description = "会话id", dataType = "STRING", extraInfos = {"isRequired:true"}) String sessionId,
            @KLServiceParameter(code = "withPlan", name = "是否使用规划功能", description = "是否使用规划功能：是-true，否-false", dataType = "BOOLEAN", extraInfos = {"isRequired:false"}) Boolean withPlan,
            @KLServiceParameter(code = "historicalQuantity", name = "请求大模型时，携带的会话历史记录数量", description = "请求大模型时，携带的会话历史记录数量（每次prompt提问属于一次历史记录）", dataType = "INT", extraInfos = {"isRequired:false"}) Integer historicalQuantity
    ) {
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

            SendTaskStreamingRequest request = new SendTaskStreamingRequest(TaskSendParams.builder()
                    .id(String.valueOf(idWorker.nextId()))
                    .sessionId(sessionId)
                    .message(Message.builder()
                            .role(Role.USER)
                            .parts(List.of(new TextPart(task)))
                            .build())
                    .build());

            LocalStoreInfo localStoreInfo = ThreadLocalUtil.getLocalStoreInfo();
            executorService.execute(() -> {
                try {
                    ThreadLocalUtil.setLocalStoreInfo(localStoreInfo);
                    String a2aUrl = objectMapper.readValue(agentCardStr, AgentCard.class).getUrl();

                    log.info("发起外部A2A请求：[{}]", a2aUrl);

                    WebClient.create()
                            .post()
                            .uri(a2aUrl)
                            .bodyValue(request)
                            .retrieve()
                            .onStatus(HttpStatusCode::is4xxClientError, r ->
                                    r.bodyToMono(String.class).map(body ->
                                            new RuntimeException("Client error: " + body))
                            )
                            .bodyToFlux(String.class)
                            .map(s -> {
                                try {
                                    JsonRpcResponse<UpdateEvent> jsonRpcResponse = DigitalTwin.objectMapper.readValue(s, new TypeReference<>() {
                                    });

                                    UpdateEvent updateEvent = jsonRpcResponse.getResult();
                                    if (updateEvent instanceof TaskStatusUpdateEvent taskStatusUpdateEvent) {
                                        if (taskStatusUpdateEvent.isFinalFlag()) {
                                            eventSink.tryEmitComplete();
                                        }
                                        taskStatusUpdateEvent.getStatus().getMessage().getParts().forEach(part -> {
                                            if (part instanceof TextPart textPart) {
                                                eventSink.tryEmitNext(textPart.getText());
                                            } else if (part instanceof FilePart filePart) {
                                                try {
                                                    eventSink.tryEmitNext(DigitalTwin.objectMapper.writeValueAsString(filePart.getFile()));
                                                } catch (JsonProcessingException e) {
                                                    throw new RuntimeException(e);
                                                }
                                            } else if (part instanceof DataPart dataPart) {
                                                try {
                                                    eventSink.tryEmitNext(DigitalTwin.objectMapper.writeValueAsString(dataPart.getData()));
                                                } catch (JsonProcessingException e) {
                                                    throw new RuntimeException(e);
                                                }
                                            }
                                        });
                                    } else if (updateEvent instanceof TaskArtifactUpdateEvent taskArtifactUpdateEvent) {
                                        Artifact artifact = taskArtifactUpdateEvent.getArtifact();
                                        eventSink.tryEmitNext(DigitalTwin.objectMapper.writeValueAsString(artifact));
                                        if (artifact.getLastChunk()) {
                                            eventSink.tryEmitComplete();
                                        }
                                    }

                                } catch (JsonProcessingException e) {
                                    log.error("json解析异常", e);
                                    eventSink.tryEmitComplete();
                                }
                                return s;
                            })
                            .doOnComplete(() -> log.info("外部A2A任务执行完成"))
                            .publish()
                            .connect();
                } catch (Exception e) {
                    log.error("调用外部A2A智能体失败", e);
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
        log.info("Getting task {}", taskId);

        TaskQueryParams taskQueryParams = new TaskQueryParams(historyLength);
        taskQueryParams.setId(taskId);

//        GetTaskResponse taskResponse = taskManager.onGetTask(new GetTaskRequest(taskQueryParams)).block();
//        return taskResponse != null ? taskResponse.getResult() : null;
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
