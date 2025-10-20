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
import com.zb.kl.kldtskeleton.utils.RunningOnlyTimeoutThreadPool;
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
import reactor.core.Disposable;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.publisher.Sinks;
import reactor.core.scheduler.Schedulers;

import java.time.Duration;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.*;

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

            Map<String, String> extension = Map.of("entityCode", agentEntityCode.replace("agent", "document"),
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
        Sinks.Many<String> eventSink = Sinks.many().multicast().onBackpressureBuffer(1024, false);
        try {
            String agentCardStr = agentCard();
            if (null == agentCardStr) {
                log.error("获取A2A实例信息AgentCard出错");
                eventSink.tryEmitNext("获取A2A实例信息AgentCard出错");
                eventSink.tryEmitComplete();
                return eventSink.asFlux();
            }

            LocalStoreInfo localStoreInfo = ThreadLocalUtil.getLocalStoreInfo();
            try {
                RunningOnlyTimeoutThreadPool.submit(() -> {
                    try {
                        setSessionThreadMap(sessionId);
                        execute(task, userId, satoken, agentEntityCode, localStoreInfo, agentCardStr, eventSink);
                    } catch (Exception e) {
                        log.error("任务执行失败[{}]", task, e);
                    }
                });
            } catch (RejectedExecutionException e) {
                log.warn("任务 {} 被拒绝（队列满）", task, e);
            }

            return eventSink.asFlux();
        } catch (Exception e) {
            log.error("调用外部A2A智能体失败", e);
            eventSink.tryEmitNext(String.format("调用外部A2A智能体失败[%s]", e.getMessage()));
            eventSink.tryEmitComplete();
            return eventSink.asFlux();
        }
    }

    /**
     * 绑定会话与线程关系
     *
     * @param sessionId
     */
    public void setSessionThreadMap(String sessionId) {
        sessionThreadMap.put(sessionId, String.valueOf(Thread.currentThread().getId()));
    }

    public boolean getCurrentThreadCancelState() {
        return threadCancelMap.getOrDefault(String.valueOf(Thread.currentThread().getId()), false);
    }

    private void execute(String task, String userId, String satoken, String agentEntityCode, LocalStoreInfo localStoreInfo, String agentCardStr, Sinks.Many<String> eventSink) {
        try {
            ThreadLocalUtil.setLocalStoreInfo(localStoreInfo);
            String a2aUrl = objectMapper.readValue(agentCardStr, AgentCard.class).url();
            log.info("外部子智能体：发起外部A2A请求：[url={} requestBody={}]", a2aUrl, task);

            SendStreamingMessageRequest sendStreamingMessageRequest = DigitalTwin.objectMapper.readValue(task, SendStreamingMessageRequest.class);
            final String taskId = sendStreamingMessageRequest.getParams().message().getTaskId();
            sinkMap.put(taskId, eventSink);
            CountDownLatch latch = new CountDownLatch(1);   // 等待全部处理完

            Disposable disposable = WebClient.create()
                    .post()
                    .uri(a2aUrl)
                    .headers(headers -> {
                        headers.set("Content-Type", "application/json");
                        headers.set("X-Trace-Id", MDC.get("traceId"));
                        headers.set("Accept", "text/event-stream");

                        Map<String, String> extension = Map.of("entityCode", agentEntityCode.replace("agent", "document"),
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
                    .doOnNext(s -> {
                        handleExtraAgentData(localStoreInfo, eventSink, s, a2aUrl);
                    })
                    .doOnError(e -> {
                        log.error("❌ 外部子智能体：请求智能体A2A通道[{}]返回流异常：", a2aUrl, e);
                        latch.countDown();
                    })
                    .doOnComplete(() -> {
                        log.info("✅ 外部子智能体：全部数据已处理完，即将关闭子智能体请求外部智能体A2A通道[{}]", a2aUrl);
                        latch.countDown();
                        eventSink.tryEmitComplete();
                        if (null != taskId) {
                            sinkMap.remove(taskId);
                        }
                    }).subscribe();

            detectTaskCancelState(eventSink, disposable, a2aUrl, latch);
        } catch (Exception e) {
            log.error("外部子智能体：调用外部智能体失败", e);
            eventSink.tryEmitError(e);
        } finally {
            ThreadLocalUtil.clear();
        }
    }

    @Override
    public void detectTaskCancelState(Sinks.Many<String> eventSink, Disposable disposable, Object a2aUrl, CountDownLatch latch) throws InterruptedException {
        // 3 分钟总时长
        Duration totalTime = Duration.ofMinutes(ymlPropConfig.getSubTaskTimeOut());

        // 每秒一次的定时器，检测任务取消状态，如果任务取消状态为true，随时取消该任务
        Disposable timingDisposable = Flux.interval(Duration.ZERO, Duration.ofSeconds(1), Schedulers.parallel())
                .take(totalTime)                 // 到 3 分钟自动 complete
                .doOnNext(tick -> {
                    if (getCurrentThreadCancelState()) {
                        if (!disposable.isDisposed()) {
                            log.warn("取消规划智能体请求子智能体[{}]订阅", a2aUrl);
                            disposable.dispose();   // 立即关闭连接
                        }
                        eventSink.tryEmitNext("任务已取消\n");
                        eventSink.tryEmitComplete();
                    }
                })
                .doOnComplete(() -> {
                    log.info("请求内部子智能体数据流处理完成，即将断开");
                    eventSink.tryEmitNext("请求内部子智能体数据流处理完成，即将断开\n");
                    eventSink.tryEmitComplete();
                })
                .subscribe();

        /*
         * 阻塞到处理完或任务取消
         */
        if (!latch.await(ymlPropConfig.getSubTaskTimeOut(), TimeUnit.MINUTES) && latch.getCount() > 0) {
            log.info("规划智能体：等待子智能体A2A通道[{}]流数据超时", a2aUrl);
            if (!disposable.isDisposed()) {
                log.warn("取消规划智能体请求子智能体[{}]订阅", a2aUrl);
                disposable.dispose();   // 立即关闭连接
            }
        }
        // 如果 3 分钟之内请求A2A通道关闭，则停止该定时器
        timingDisposable.dispose();
    }

    private static void handleExtraAgentData(LocalStoreInfo localStoreInfo, Sinks.Many<String> eventSink, String s, String a2aUrl) {
        log.info("子智能体：请求外部智能体A2A通道[{}]返回结果：[{}]", a2aUrl, s);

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

    @KLServiceDefinition(code = "cancelTask", name = "取消任务", description = "取消任务", category = CategoryType.AGENT)
    @KLServiceResult(code = "result", name = "任务执行结果", description = "任务执行结果", dataType = "BOOLEAN")
    @Override
    public boolean cancelTask(
            @KLServiceParameter(code = "taskId", name = "任务id", description = "任务id", dataType = "STRING", extraInfos = {"isRequired:false"}) String taskId,
            @KLServiceParameter(code = "sessionId", name = "会话id", description = "会话id", dataType = "STRING", extraInfos = {"isRequired:true"}) String sessionId) {
        log.info("取消任务:{} {}", taskId, sessionId);

        String treadId = sessionThreadMap.get(sessionId);
        if (null != treadId) {
            threadCancelMap.put(treadId, true);
        }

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
