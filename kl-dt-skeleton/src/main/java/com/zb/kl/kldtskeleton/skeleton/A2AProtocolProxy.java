package com.zb.kl.kldtskeleton.skeleton;

import com.zb.kl.kldtcommons.entity.DigitalTwinEntityConfig;
import com.zb.kl.kldtmetadata.a2a.core.InMemoryTaskManager;
import com.zb.kl.kldtmetadata.a2a.domain.entity.*;
import com.zb.kl.kldtmetadata.a2a.domain.message.*;
import com.zb.kl.kldtmetadata.metadata.annotations.KLConfigurationTable;
import com.zb.kl.kldtmetadata.metadata.annotations.KLDigitalSystem;
import com.zb.kl.kldtmetadata.metadata.annotations.KLDigitalTwin;
import com.zb.kl.kldtmetadata.metadata.annotations.KLFieldDefinition;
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
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.publisher.Sinks;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @date 2025/9/3 10:15
 * @author chenghuikang
 * @version 1.0
 * @description
 **/

@KLConfigurationTable(code = "config", name = "配置", description = "配置", items = {
        @KLFieldDefinition(code = "baseUrl", name = "baseUrl", dataType = "STRING", ordinal = 0),
        @KLFieldDefinition(code = "authSchemas", name = "支持的认证模式", dataType = "STRING_ARRAY", extraInfos = {"required:false"}, ordinal = 1),
        @KLFieldDefinition(code = "credentials", name = "认证信息，如token", dataType = "STRING", extraInfos = {"required:false"}, ordinal = 2),
        @KLFieldDefinition(code = "authParams", name = "认证附件参数", dataType = "JSON", extraInfos = {"required:false"}, ordinal = 3)
})
@KLDigitalSystem(code = "A2AProtocolProxy")
@KLDigitalTwin(code = "A2AProtocolProxy", name = "A2A协议代理", description = "A2A协议代理")
@Slf4j
public class A2AProtocolProxy<T extends DigitalSystemConnParam, E> extends DigitalSystem<T, E> implements IA2AServiceProvider {
    protected String states;
    @Setter
    @Getter
    AgentState agentState = AgentState.IDLE; // 默认IDLE
    final InMemoryTaskManager taskManager = SpringContextUtil.getBean(InMemoryTaskManager.class);
    final OkHttpClient okHttpClient = SpringContextUtil.getBean(OkHttpClient.class);
    // 会话id -> 线程id
    protected final Map<String, String> sessionThreadMap = new ConcurrentHashMap<>();
    // 线程id -> 任务取消状态
    protected final Map<String, Boolean> threadCancelMap = new ConcurrentHashMap<>();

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
    public AgentCard agentCard() {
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
            String baseUrl = jsonObject.getString("baseUrl");

            GetTaskRequest sendTaskRequest = new GetTaskRequest();
            Request request = new Request.Builder()
                    .url(baseUrl)
                    .post(RequestBody.create(objectMapper.writeValueAsString(sendTaskRequest), MediaType.get("application/json")))
                    .build();

            try (Response response = okHttpClient.newCall(request).execute()) {
                if (!response.isSuccessful()) {
                    log.error("请求出错{}", response);
                    return null;
                }

                if (null == response.body()) {
                    log.error("请求A2A实例未返回结果");
                    return null;
                }
                GetAgentCardResponse agentCardResponse = objectMapper.readValue(response.body().string(), GetAgentCardResponse.class);
                return agentCardResponse.getResult();
            } catch (Exception e) {
                log.error("请求A2A实例出错", e);
                return null;
            }
        } catch (Exception e) {
            log.error("获取A2A实例信息AgentCard出错", e);
            return null;
        }
    }

    private void setSessionThreadMap(String sessionId) {
        sessionThreadMap.put(sessionId, String.valueOf(Thread.currentThread().getId()));
    }

    @Override
    public Mono<String> executeTaskBlock(String task, String userId, String sessionId, Boolean withPlan, Integer historicalQuantity) {
        try {
            log.info("执行任务:{}", task);

            if (!AgentState.IDLE.equals(getAgentState())) {
                log.error("AiAgent状态非空闲，请稍后再试");
                return Mono.just("AiAgent状态非空闲，请稍后再试");
            }

            LocalStoreInfo storeInfo = ThreadLocalUtil.getLocalStoreInfo();
            if (storeInfo == null) {
                log.error("引擎模块运行时数据不完整");
                return Mono.just("引擎模块运行时数据不完整");
            }

            DigitalTwinEntityConfig configuration = entityConfigMapper.getByEntityCode(storeInfo.getEntityCode());
            if (configuration == null || StringUtils.isBlank(configuration.getConfigInfo())) {
                log.error("当前智能体的配置为空，请编辑保存该智能体的配置信息。");
                return Mono.just("当前智能体的配置为空，请编辑保存该智能体的配置信息。");
            }

            JSONObject settingInfo = new JSONObject(configuration.getConfigInfo());
            setSessionThreadMap(sessionId);
            JSONArray config;
            if (!settingInfo.has("config") || (config = settingInfo.getJSONArray("config")).isEmpty()) {
                log.error("当前智能体的配置为空，请编辑保存该智能体的配置信息。");
                return Mono.just("当前智能体的配置为空，请编辑保存该智能体的配置信息。");
            }

            JSONObject jsonObject = config.getJSONObject(0);
            String baseUrl = jsonObject.getString("baseUrl");

            SendTaskRequest sendTaskRequest = new SendTaskRequest(TaskSendParams.builder()
                    .id(idWorker.nextId() + "")
                    .sessionId(sessionId)
                    .message(Message.builder().role(Role.USER).parts(List.of(new TextPart(task))).build())
                    .build());
            Request request = new Request.Builder()
                    .url(baseUrl)
                    .post(RequestBody.create(objectMapper.writeValueAsString(sendTaskRequest), MediaType.get("application/json")))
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
                SendTaskResponse sendTaskResponse = objectMapper.readValue(response.body().string(), SendTaskResponse.class);
                Artifact artifact = sendTaskResponse.getResult().getArtifacts().get(0);
                TextPart textPart = (TextPart) artifact.getParts().get(0);
                return Mono.just(textPart.getText());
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
    public Flux<String> executeTask(String task, String userId, String sessionId, Boolean withPlan, Integer historicalQuantity) {
        return null;
        /*log.info("执行任务:task={} userId={} sessionId={} withPlan={}", task, userId, sessionId, withPlan);

        // 创建一个 Sink，用于发布实时数据流
        Sinks.Many<String> eventSink = Sinks.many().multicast().onBackpressureBuffer();

        try {
            if (null != getAgentState() && !AgentState.IDLE.equals(getAgentState())) {
                eventSink.tryEmitNext("智能体状态非空闲，请稍后再试\\n");
                eventSink.tryEmitComplete();
                return eventSink.asFlux();
            }

            final LocalStoreInfo localStoreInfo = ThreadLocalUtil.getLocalStoreInfo();
            if (localStoreInfo == null) {
                return interruptExecutionReturn(eventSink, "引擎模块运行时数据不完整\\n");
            }
            DigitalTwinEntityConfig configuration = entityConfigMapper.getByEntityCode(localStoreInfo.getEntityCode());
            if (configuration == null || StringUtils.isBlank(configuration.getConfigInfo())) {
                return interruptExecutionReturn(eventSink, "当前智能体的配置为空，请编辑保存该智能体的配置信息。\\n");
            }
            JSONObject settingInfo = new JSONObject(configuration.getConfigInfo());
            JSONArray config;
            if (!settingInfo.has("config") || (config = settingInfo.getJSONArray("config")).isEmpty()) {
                return interruptExecutionReturn(eventSink, "请选择大模型并保存当前配置");
            }
            JSONObject jsonObject = config.getJSONObject(0);
            String baseUrl = jsonObject.getString("baseUrl");

            SendTaskStreamingRequest request = new SendTaskStreamingRequest(TaskSendParams.builder()
                    .id(String.valueOf(idWorker.nextId()))
                    .sessionId(sessionId)
                    .message(Message.builder()
                            .role(Role.USER)
                            .parts(List.of(new TextPart(task)))
                            .build())
                    .build());

            return Mono.fromCallable(() -> {
                log.debug("onSendTaskSubscribe request: {}", request);
                TaskSendParams ps = request.getParams();
                String taskId = ps.getId();

                try {
                    // 1. check
                    JsonRpcResponse<Object> error = taskManager.validRequest(request);
                    if (error != null) {
                        return new SendTaskResponse(request.getId(), error.getError());
                    }
                    // 2. check and set pushNotification
                    if (ps.getPushNotification() != null) {
                        boolean verified = taskManager.verifyPushNotificationInfo(ps.getPushNotification());
                        if (!verified) {
                            return new SendTaskResponse(request.getId(), new InvalidParamsError("Push notification URL is invalid"));
                        }
                    }

                    // 5. subscribe agent stream data
                    agentInvoker.invokeStream(request, abilityCode, entityCode, userId)
                            .filter(Objects::nonNull)
                            .subscribeOn(Schedulers.boundedElastic())
                            .subscribe(streamData -> {
                                Message message = streamData.getMessage();
                                Artifact artifact = streamData.getArtifact();
                                TaskStatus taskStatus = new TaskStatus(streamData.getState(), message);
                                Task latestTask = this.updateStore(taskId, taskStatus, Collections.singletonList(artifact));
                                // 6. send notification
                                this.sendTaskNotification(latestTask);

                                // 7. artifact event
                                if (artifact != null) {
                                    TaskArtifactUpdateEvent taskArtifactUpdateEvent = new TaskArtifactUpdateEvent(taskId, artifact);
                                    this.enqueueEvent(taskId, taskArtifactUpdateEvent);
                                }

                                // 6. status event
                                TaskStatusUpdateEvent taskStatusUpdateEvent = new TaskStatusUpdateEvent(taskId, taskStatus, streamData.isEndStream());
                                this.enqueueEvent(taskId, taskStatusUpdateEvent);
                            });
                } catch (Exception e) {
                    log.error("Error in SSE stream, requestId: {}, error: {}", request.getId(), e.getMessage(), e);
                    return new JsonRpcResponse<>(request.getId(), new InternalError("An error occurred while streaming the response"));
                }
                return null;
            });

            return eventSink.asFlux();
        } catch (Exception e) {
            log.error("初始化配置失败", e);
            eventSink.tryEmitNext(String.format("初始化配置失败[%s]", e.getMessage()));
            eventSink.tryEmitComplete();
            return eventSink.asFlux();
        }*/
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

        GetTaskResponse taskResponse = taskManager.onGetTask(new GetTaskRequest(taskQueryParams)).block();
        return taskResponse != null ? taskResponse.getResult() : null;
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
