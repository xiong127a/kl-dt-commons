package com.zb.kl.kldtskeleton.skeleton.agent;

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.zb.kl.kldtcommons.common.AIConstant;
import com.zb.kl.kldtcommons.common.Constant;
import com.zb.kl.kldtcommons.common.exceptions.StatusCode;
import com.zb.kl.kldtcommons.common.exceptions.StatusCodeException;
import com.zb.kl.kldtcommons.entity.DigitalTwinEntity;
import com.zb.kl.kldtcommons.entity.TwinEntityQuery;
import com.zb.kl.kldtmetadata.a2a.core.SubTaskRecordAble;
import com.zb.kl.kldtmetadata.metadata.annotations.*;
import com.zb.kl.kldtmetadata.types.CategoryType;
import com.zb.kl.kldtmetadata.types.ConfType;
import com.zb.kl.kldtmetadata.types.DataSet;
import com.zb.kl.kldtmetadata.types.basictypes.BasicString;
import com.zb.kl.kldtmetadata.types.collections.KVCollection;
import com.zb.kl.kldtmetadata.utils.JSONUtilities;
import com.zb.kl.kldtskeleton.config.YmlPropConfig;
import com.zb.kl.kldtskeleton.digital_system.definition.DigitalSystem;
import com.zb.kl.kldtskeleton.entity.LocalStoreInfo;
import com.zb.kl.kldtskeleton.llm.Message;
import com.zb.kl.kldtskeleton.managers.DigitalSystemManager;
import com.zb.kl.kldtskeleton.managers.DigitalTwinManager;
import com.zb.kl.kldtskeleton.skeleton.DigitalTwin;
import com.zb.kl.kldtskeleton.utils.DigitalEntityReserver;
import com.zb.kl.kldtskeleton.utils.RunningOnlyTimeoutThreadPool;
import com.zb.kl.kldtskeleton.utils.SpringContextUtil;
import com.zb.kl.kldtskeleton.utils.ThreadLocalUtil;
import io.a2a.spec.*;
import lombok.AccessLevel;
import lombok.experimental.Accessors;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.json.JSONArray;
import org.json.JSONObject;
import org.slf4j.MDC;
import org.springframework.http.HttpStatusCode;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.Disposable;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Sinks;
import reactor.core.scheduler.Schedulers;

import java.time.Duration;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * @date 2025/9/3 10:13
 * @author chenghuikang
 * @version 1.0
 * @description 协同规划智能体
 **/

@KLConfigurationTables(definitions = {
        @KLConfigurationTable(code = "datasource", name = "模型", description = "模型", hidden = false, multiRow = false, order = -1009, type = ConfType.LLM, items = {
                @KLFieldDefinition(code = "vllmDatasource", name = "VLLM数据源", dataType = "STRING", description = "VLLM数据源", ordinal = 1, extraInfos = {"confType:DATASOURCE_VLLM", "isRequired:true"}),
                @KLFieldDefinition(code = "temperature", name = "温度", dataType = "STRING", description = "核采样阈值。用于决定结果随机性取值越高随机性越强即相同的问题得到的不同答案的可能性越高。", ordinal = 2, extraInfos = {"isRequired:true"}),
                @KLFieldDefinition(code = "topp", name = "Top P", dataType = "STRING", description = "生成过程中核采样方法概率阈值。取值越大，生成的随机性越高;取值越小，生成的确定性越高。", ordinal = 3, extraInfos = {"isRequired:true"})
        })})
@Slf4j
@Accessors(chain = true)
@FieldDefaults(level = AccessLevel.PRIVATE)
@KLDigitalTwin(code = "CollaborativePlanningAgent", name = "协同规划智能体", description = "协同规划智能体")
public class CollaborativePlanningAgent extends ToolAgent {
    // {taskId, [{subTask, taskState}], [{subTask, taskState}]}
    private final Map<String, List<Map<String, Object>>> taskStates = new ConcurrentHashMap<>();
    private final SubTaskRecordAble subTaskRecordAble = SpringContextUtil.getBean(SubTaskRecordAble.class);
    private final YmlPropConfig ymlPropConfig = SpringContextUtil.getBean(YmlPropConfig.class);
    // {sessionId,{innerExternal,externalSubAgentCode}}
    private final Map<String, Map<Integer, String>> subAgentCodeMap = new ConcurrentHashMap<>();

    @KLServiceDefinition(code = "cancelTask", name = "取消任务", description = "取消任务", category = CategoryType.AGENT)
    @KLServiceResult(code = "result", name = "任务执行结果", description = "任务执行结果", dataType = "BOOLEAN")
    @Override
    public boolean cancelTask(
            @KLServiceParameter(code = "taskId", name = "任务id", description = "任务id", dataType = "STRING", extraInfos = {"isRequired:false"}) String taskId,
            @KLServiceParameter(code = "sessionId", name = "会话id", description = "会话id", dataType = "STRING", extraInfos = {"isRequired:true"}) String sessionId) {
        log.info("取消任务:{} {}", taskId, sessionId);

        String threadId = sessionThreadMap.get(sessionId);
        if (null != threadId) {
            threadCancelMap.put(threadId, true);
        }

        Map<Integer, String> innerExternalMap = subAgentCodeMap.get(sessionId);
        if (null == innerExternalMap) {
            return true;
        }
        Integer innerExternal = innerExternalMap.keySet().stream().toList().get(0);
        String subAgentCode = innerExternalMap.values().stream().toList().get(0);
        String twinCode;
        if (0 == innerExternal) {
            twinCode = "AIAgent";
        } else {
            twinCode = "A2AProtocolProxy";
        }

        // 停止外部子智能体的执行
        LocalStoreInfo localStoreInfo = LocalStoreInfo.builder()
                .abilityCode(ymlPropConfig.getSuperAIAbilityCode())
                .twinCode(twinCode)
                .entityCode(subAgentCode)
                .serviceCode("cancelTask").build();

        try (DigitalEntityReserver ignore = new DigitalEntityReserver(localStoreInfo)) {
            KVCollection kvCollection = new KVCollection();
            kvCollection.put("sessionId", new BasicString(sessionId));
            DigitalTwin digitalTwin = DigitalTwinManager.getInstance().getEntity(twinCode);
            if (null == digitalTwin) {
                log.error("无法获取[{}]实例", twinCode);
                return false;
            }

            Object cancelTaskResult = digitalTwin.executeService("cancelTask", kvCollection);
            if (cancelTaskResult instanceof DataSet dataSet) {
                if (dataSet.getFirstRow().getValue("result") instanceof Boolean) {
                    log.info("停止子智能体[{}]的执行成功", subAgentCode);
                    return true;
                }
            } else {
                log.error("停止子智能体[{}]的执行失败", subAgentCode);
            }
        } catch (Exception e) {
            log.error("停止子智能体的执行失败", e);
        }
        return false;
    }

    @Override
    public Flux<String> executeTask(
            @KLServiceParameter(code = "task", name = "页面A2A请求JSON字符串", description = "页面A2A请求JSON字符串", dataType = "STRING", extraInfos = {"isRequired:true"}) String task,
            @KLServiceParameter(code = "userId", name = "用户id", description = "用户id", dataType = "STRING", extraInfos = {"isRequired:true"}) String userId,
            @KLServiceParameter(code = "sessionId", name = "会话id", description = "会话id", dataType = "STRING", extraInfos = {"isRequired:true"}) String sessionId,
            @KLServiceParameter(code = "satoken", name = "satoken", description = "satoken", dataType = "STRING", extraInfos = {"isRequired:false"}) String satoken,
            @KLServiceParameter(code = "withPlan", name = "是否使用规划功能", description = "是否使用规划功能：是-true，否-false", dataType = "BOOLEAN", extraInfos = {"isRequired:false"}) Boolean withPlan,
            @KLServiceParameter(code = "historicalQuantity", name = "请求大模型时，携带的会话历史记录数量", description = "请求大模型时，携带的会话历史记录数量（每次prompt提问属于一次历史记录）",
                    dataType = "INT", extraInfos = {"isRequired:false"}) Integer historicalQuantity,
            @KLServiceParameter(code = "agentEntityCode", name = "agentEntityCode", description = "智能体编码", dataType = "STRING", extraInfos = {"isRequired:true"}) String agentEntityCode) {
        log.info("执行任务:task={} userId={} sessionId={} withPlan={} satoken={}", task, userId, sessionId, withPlan, satoken);

        // 创建一个 Sink，用于发布实时数据流
        Sinks.Many<String> eventSink = Sinks.many().multicast().onBackpressureBuffer(1024, false);
        try {
            SendStreamingMessageRequest sendStreamingMessageRequest = DigitalTwin.objectMapper.readValue(task, SendStreamingMessageRequest.class);

            String taskDetails = extractUserQuery(sendStreamingMessageRequest.getParams());
            eventSink.tryEmitNext(String.format("好的，我将处理%s这个任务。这需要一些时间来收集和处理数据，请耐心等待。\\n", taskDetails));
            DigitalTwin a2AProtocolProxy = DigitalTwinManager.getInstance().getEntity("A2AProtocolProxy");
            if (null == a2AProtocolProxy) {
                log.error("A2AProtocolProxy智能体未初始化成功，请在管理平台重新编辑并保存一下。");
                eventSink.tryEmitNext("A2AProtocolProxy智能体未初始化成功，请在管理平台重新编辑并保存一下。\\n");
                eventSink.tryEmitComplete();
                return eventSink.asFlux();
            }

            DigitalSystem<?, ?> llmDigitalSystem = DigitalSystemManager.getInstance().getEntity(ymlPropConfig.getDatasourceId());
            if (llmDigitalSystem == null) {
                return interruptExecutionReturn(sessionId, eventSink, String.format("数据源实例[id=%s]不存在，请检查数据源实例初始化逻辑", ymlPropConfig.getDatasourceId()));
            }

            final LocalStoreInfo localStoreInfo = ThreadLocalUtil.getLocalStoreInfo();
            try {
                RunningOnlyTimeoutThreadPool.submit(() -> {
                    try {
                        setSessionThreadMap(sessionId);

                        planExecute(userId, sessionId, satoken, agentEntityCode, sendStreamingMessageRequest, localStoreInfo, a2AProtocolProxy, eventSink, taskDetails, llmDigitalSystem);
                    } catch (Exception e) {
                        log.error("任务执行失败[{}]", task, e);
                    }
                });
            } catch (RejectedExecutionException e) {
                log.warn("任务 {} 被拒绝（队列满）", task, e);
            }

            return eventSink.asFlux();
        } catch (Exception e) {
            return interruptExecutionReturn(sessionId, eventSink, e.getMessage());
        }
    }

    private void planExecute(String userId, String sessionId, String satoken, String agentEntityCode,
                             SendStreamingMessageRequest sendStreamingMessageRequest, LocalStoreInfo localStoreInfo,
                             DigitalTwin a2AProtocolProxy, Sinks.Many<String> eventSink, String taskDetails, DigitalSystem<?, ?> llmDigitalSystem) {
        String taskId = sendStreamingMessageRequest.getParams().message().getTaskId();
        try {
            ThreadLocalUtil.setLocalStoreInfo(localStoreInfo);

            List<Map<String, Object>> list = new ArrayList<>();
            Map<String, String> internalAgentMap = new HashMap<>();

            boolean canceled = obtainAgentCardAndTaskState(userId, satoken, a2AProtocolProxy, list, internalAgentMap);
            if (canceled) {
                eventSink.tryEmitNext("任务已取消\\n");
                eventSink.tryEmitComplete();
            }

            if (list.isEmpty()) {
                log.warn("未找到A2A协议代理子智能体");
                eventSink.tryEmitNext("未找到A2A协议代理子智能体\\n");
                eventSink.tryEmitComplete();
                return;
            }

            List<Message> requestLlmMessages = new ArrayList<>();
            String PLAN_PROMPT = """
                    #角色定义
                      你是协同规划智能体，你的工作包括：
                      1、接收来自用户的指令。
                      2、根据<skill></skill>标签中不同子智能体具有的能力（description字段描述），将任务拆分成各个子任务，并交由子智能体执行。任务规划应分步骤、明确每个步骤的任务内容、负责执行具体任务的子智能体、输入参数。
                      3、向各智能体下达任务指令，并收集他们的反馈。
                      4、汇总所有结果，形成最终报告给用户。
                      注意：若规划子任务中有涉及PPT子智能体的任务，需要先规划选择PPT主题，再规划选择PPT大纲。生成result标签中的agentEntityCode要从skill标签中获取。
                      

                      输出格式请按照<result><\\/result>标签中输出格式来输出。
                                
                      <skill>%s</skill>
                      <result>[{"step":"数据收集与研究","agentEntityCode":"ENTITY_Space_Based","param":"数据收集与研究"},{"step":"数据整理与分析","agentEntityCode":"ENTITY_Vacuous_Basis","param":"数据整理与分析"},{"step":"网页开发与设计","agentEntityCode":"ENTITY_Sea_Based","param":"网页开发与设计"},{"step":"网页部署与测试","agentEntityCode":"ENTITY_Planning","param":"网页部署与测试"},{"step":"微信公众号发布准备","agentEntityCode":"ENTITY_Publish","param":"微信公众号发布准备"}]<\\/result>
                          """;
            requestLlmMessages.add(new Message().setRole("system").setContent(String.format(PLAN_PROMPT, JSON.toJSONString(list))));
            requestLlmMessages.add(new Message().setRole("user").setContent(taskDetails));

            if (getCurrentThreadCancelState()) {
                eventSink.tryEmitNext("任务已取消\\n");
                eventSink.tryEmitComplete();
            }
            List<Map> resultList = planTasks(eventSink, llmDigitalSystem, requestLlmMessages, taskId);
            if (resultList == null) return;

            if (getCurrentThreadCancelState()) {
                eventSink.tryEmitNext("任务已取消\\n");
                eventSink.tryEmitComplete();
            }

            StringBuilder stepBuilder = new StringBuilder("我将按照下列计划进行工作：\\n");
            resultList.forEach(resultMap -> stepBuilder.append("  ").append(resultMap.get("step")).append("\\n"));
            stepBuilder.append("在我的工作过程中，你可以随时打断我，告诉我新的信息或者调整计划。\\n");

            eventSink.tryEmitNext(stepBuilder.toString());

            List<String> magicAgentEntities = digitalTwinEntityMapper.selectList(Wrappers.lambdaQuery(DigitalTwinEntity.class).in(DigitalTwinEntity::getTwinCode, "MagicAgent", "PlanExecuteAgent"))
                    .stream().map(DigitalTwinEntity::getEntityCode).toList();

            List<Part<?>> parts = new ArrayList<>();
            parts.add(new TextPart("完整任务：【" + taskDetails + "】"));
            for (Map<String, Object> resultMap : resultList) {
                String step = (String) resultMap.get("step");

                for (Map<String, Object> subTask : taskStates.get(taskId)) {
                    if (step.equals(subTask.get("name"))) {
                        subTask.put("taskState", TaskState.WORKING.asString());
                    }
                }
                saveSubTaskStates(taskId, true);

                parts.add(new TextPart("子任务：【" + step + "】"));
                // 前端展示标题
                eventSink.tryEmitNext(AIConstant.PARAGRAPH + step + "\\n");

                String subAgentEntityCode = (String) resultMap.get("agentEntityCode");

                // 如果是Magic Agent智能体，增加标识，让前端调用（服务器端调不到客户机端）
                if (magicAgentEntities.contains(subAgentEntityCode)) {
                    // 前端调用Magic Agent服务
                    Map<String,Object> magicAgentInvokeMap = new HashMap<>();

                    magicAgentInvokeMap.put("url", "magicAgentEntityCode");
                    eventSink.tryEmitNext(AIConstant.MAGIC_AGENT + DigitalTwin.objectMapper.writeValueAsString(magicAgentInvokeMap));
                }

                String contextId = sendStreamingMessageRequest.getParams().message().getContextId();
                Map<Integer, String> innerExternalMap;
                // 内部智能体执行逻辑
                List<String> lineage = igniteCacheAble.getHashValue(Constant.ENTITY_BASE_INFO_PRE + subAgentEntityCode, "lineage");
                if (!lineage.contains("A2AProtocolProxy")) {
                    SendStreamingMessageRequest request = new SendStreamingMessageRequest.Builder()
                            .params(new MessageSendParams.Builder()
                                    .message(new io.a2a.spec.Message.Builder()
                                            .role(io.a2a.spec.Message.Role.USER)
                                            .taskId(AIConstant.SUB_TASK + taskId)
                                            .parts(Collections.unmodifiableList(parts))
                                            .contextId(contextId)
                                            .build()).build()).build();

                    innerExternalMap = new HashMap<>();
                    innerExternalMap.put(0, subAgentEntityCode);
                    subAgentCodeMap.put(sessionId, innerExternalMap);

                    internalAgentExecute(request, userId, satoken, subAgentEntityCode, internalAgentMap, localStoreInfo, eventSink);
                } else {
                    KVCollection kvCollection = new KVCollection();

                    SendStreamingMessageRequest request = new SendStreamingMessageRequest.Builder()
                            .params(new MessageSendParams.Builder()
                                    .message(new io.a2a.spec.Message.Builder()
                                            .role(io.a2a.spec.Message.Role.USER)
                                            .taskId(taskId)
                                            .parts(Collections.unmodifiableList(parts))
                                            .contextId(contextId)
                                            .build()).build()).build();

                    kvCollection.put("task", new BasicString(DigitalTwin.objectMapper.writeValueAsString(request)));
                    kvCollection.put("userId", new BasicString(userId));
                    kvCollection.put("sessionId", new BasicString(sessionId));
                    kvCollection.put("satoken", new BasicString(satoken));
                    kvCollection.put("agentEntityCode", new BasicString(agentEntityCode));

                    innerExternalMap = new HashMap<>();
                    innerExternalMap.put(1, subAgentEntityCode);
                    subAgentCodeMap.put(sessionId, innerExternalMap);

                    a2aProtocolProxyAgentExecute(kvCollection, subAgentEntityCode, parts, a2AProtocolProxy, eventSink, step);
                }

                if (getCurrentThreadCancelState()) {
                    eventSink.tryEmitNext("任务已取消\\n");
                    eventSink.tryEmitComplete();

                    for (Map<String, Object> subTask : taskStates.get(taskId)) {
                        if (step.equals(subTask.get("name"))) {
                            subTask.put("taskState", TaskState.CANCELED.asString());
                        }
                    }
                    saveSubTaskStates(taskId, true);
                    break;
                }

                for (Map<String, Object> subTask : taskStates.get(taskId)) {
                    if (step.equals(subTask.get("name"))) {
                        subTask.put("taskState", TaskState.COMPLETED.asString());
                    }
                }
                saveSubTaskStates(taskId, true);
            }

            eventSink.tryEmitNext("协同规划智能体任务处理结束。");
            eventSink.tryEmitComplete();
        } catch (Exception e) {
            log.error("协同规划智能体执行异常", e);
            eventSink.tryEmitNext("协同规划智能体执行异常：" + e.getMessage());
            eventSink.tryEmitComplete();
        } finally {
            ThreadLocalUtil.clear();
            removeSessionThreadMap(sessionId);
            taskStates.remove(taskId);
            subAgentCodeMap.remove(sessionId);
        }
    }

    @Nullable
    private List<Map> planTasks(Sinks.Many<String> eventSink, DigitalSystem<?, ?> llmDigitalSystem, List<Message> requestLlmMessages, String taskId) {
        String content = getContent(JSON.toJSONString(requestLlmMessages), llmDigitalSystem);
        String[] split = content.split("</think>");
        String result = split[1];
        if (!result.contains("<result>") || !result.contains("</result>")) {
            log.info("大模型未进行任务规划，返回数据为[{}]", content);
            eventSink.tryEmitNext(content);
            eventSink.tryEmitNext("协同规划智能体任务处理结束。");
            eventSink.tryEmitComplete();
            return null;
        }

        List<Map> resultList;
        try {
            String resultLabel = result.substring(result.lastIndexOf("<result>") + 8, result.indexOf("</result>"));
            resultList = JSON.parseArray(resultLabel, Map.class);
        } catch (Exception e) {
            log.info("大模型未进行任务规划，返回数据为[{}]", content);
            eventSink.tryEmitNext(content);
            eventSink.tryEmitComplete();
            return null;
        }

        log.info("规划出来的结果为: [{}]", JSON.toJSONString(resultList));
        List<Map<String, Object>> subTaskStates = resultList.stream()
                .map(subTask ->
                        {
                            Map<String, Object> map = new HashMap<>();
                            map.put("name", subTask.get("step"));
                            map.put("taskState", TaskState.SUBMITTED.asString());
                            return map;
                        }
                )
                .toList();
        taskStates.put(taskId, subTaskStates);

        saveSubTaskStates(taskId, false);
        return resultList;
    }

    private void saveSubTaskStates(String taskId, boolean update) {
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("Attr_TaskId", taskId);
        jsonObject.put("Attr_SubTaskStates", JSON.toJSONString(taskStates.get(taskId)));
        if (update) {
            jsonObject.put("idKey", "Attr_TaskId");
            jsonObject.put("idValue", taskId);
        }
        JSONArray jsonArray = new JSONArray();
        jsonArray.put(jsonObject);
        subTaskRecordAble.save(taskId, jsonArray, ThreadLocalUtil.getAbilityCode(), ThreadLocalUtil.getEntityCode());
    }

    private boolean obtainAgentCardAndTaskState(String userId, String satoken, DigitalTwin a2AProtocolProxy, List<Map<String, Object>> list, Map<String, String> agentEntityCodeMap) throws Exception {
        // 通过配置找到A2A协议代理子智能体
        TwinEntityQuery twinEntityQuery = new TwinEntityQuery();
        twinEntityQuery.setAbilityCode(ThreadLocalUtil.getAbilityCode());
        twinEntityQuery.setTwinCode("A2AProtocolProxy");
        List<DigitalTwinEntity> a2aEntities = digitalTwinEntityMapper.getDigitalTwinEntityList(twinEntityQuery);
        Map<String, Object> map;
        String agentCard = "agentCard";
        for (DigitalTwinEntity a2aProtocolProxyEntity : a2aEntities) {

            // 判断任务是否取消
            if (getCurrentThreadCancelState()) {
                return true;
            }

            LocalStoreInfo localStoreInfo = LocalStoreInfo.builder()
                    .entityCode(a2aProtocolProxyEntity.getEntityCode())
                    .serviceCode(agentCard)
                    .twinCode(a2aProtocolProxyEntity.getTwinCode())
                    .build();

            try (DigitalEntityReserver ignore = new DigitalEntityReserver(localStoreInfo)) {
                // 获取a2a协议代理子智能体的agentCard信息
                DataSet agentCardDataSet = (DataSet) a2AProtocolProxy.executeService(agentCard, null);
                String entityCode = ThreadLocalUtil.getEntityCode();
                KVCollection firstRow;
                if (agentCardDataSet.isEmpty() || (firstRow = agentCardDataSet.getFirstRow()).isEmpty()) {
                    log.error("获取[{}]智能体的agentCard信息失败", entityCode);
                    continue;
                }

                map = new HashMap<>();
                map.put("agentEntityCode", entityCode);
                map.put(agentCard, JSON.parseObject(firstRow.getStringValue("result"), AgentCard.class));
                list.add(map);
            }
        }
        // 增加【通用智能体】空间下的智能体
        addInternalAgent(userId, satoken, agentCard, list, agentEntityCodeMap);
        return false;
    }

    private void a2aProtocolProxyAgentExecute(KVCollection kvCollection, String agentEntityCode, List<Part<?>> parts, DigitalTwin a2AProtocolProxy,
                                              Sinks.Many<String> eventSink, String step) throws Exception {
        try (DigitalEntityReserver ignore = new DigitalEntityReserver(LocalStoreInfo.builder()
                .twinCode("A2AProtocolProxy")
                .entityCode(agentEntityCode)
                .serviceCode("executeTask")
                .build())) {

            CountDownLatch latch = new CountDownLatch(1);   // 等待全部处理完
            log.info("规划智能体：发起外部子智能体A2A请求：[{}]", agentEntityCode);

            // 子智能体产物
            Flux<String> flux = (Flux<String>) a2AProtocolProxy.executeService("executeTask", kvCollection);
            flux.doOnComplete(() -> {
                        log.info("✅ 规划智能体：全部数据已处理完，即将关闭规划智能体请求外部子智能体A2A通道[{}]", agentEntityCode);
                        // 如果子任务执行完毕，没有结果，则将该条任务删掉
                        Part<?> lastPart = parts.get(parts.size() - 1);
                        if (lastPart instanceof TextPart && ((TextPart) lastPart).getText().equals("子任务：【" + step + "】")) {
                            parts.remove(parts.size() - 1);
                        }
                        latch.countDown();
                    }).doOnError(e -> {
                        log.error("❌ 规划智能体：请求外部子智能体A2A通道[{}]返回流异常：" + e.getMessage(), agentEntityCode);
                        latch.countDown();
                    })
                    .doOnNext(s -> {
                        handleExternalSubAgentData(parts, eventSink, s);
                    }).subscribe();

            /*
             * 阻塞到外部子智能体处理完成、任务取消、超时（外部子智能体超时，自己断开）
             */
            latch.await();
        }
    }

    private static void handleExternalSubAgentData(List<Part<?>> parts, Sinks.Many<String> eventSink, String s) {
        try {
            SendStreamingMessageResponse sendStreamingMessageResponse = DigitalTwin.objectMapper.readValue(s, SendStreamingMessageResponse.class);
            StreamingEventKind streamingEventKind = sendStreamingMessageResponse.getResult();
            if (streamingEventKind instanceof TaskArtifactUpdateEvent taskArtifactUpdateEvent) {
                Map<String, Object> metadata = taskArtifactUpdateEvent.getMetadata();
                // 上个子智能体执行结果收集起来，作为下个子智能体的输入
                if (null == metadata || metadata.isEmpty() || !metadata.containsKey("isresult")) {
                    eventSink.tryEmitNext(s);
                    return;
                }

                parts.addAll(taskArtifactUpdateEvent.getArtifact().parts());
            }
        } catch (JsonProcessingException ignore) {
            // 取消任务
        }

        eventSink.tryEmitNext(s);
    }

    private void internalAgentExecute(SendStreamingMessageRequest request, String userId, String satoken, String agentEntityCode, Map<String, String> internalAgentMap,
                                      LocalStoreInfo localStoreInfo, Sinks.Many<String> eventSink) {
        try {
            String a2aUrl = internalAgentMap.get(agentEntityCode);
            log.info("规划智能体：发起内部子智能体A2A请求：[{}]", a2aUrl);
            CountDownLatch latch = new CountDownLatch(1);   // 等待全部处理完

            Disposable disposable = WebClient.create()
                    .post()
                    .uri(a2aUrl)
                    .headers(headers -> {
                        headers.set("X-Trace-Id", MDC.get("traceId"));
                        headers.set("Accept", "text/event-stream");
                        Map<String, String> extension = Map.of("entityCode", localStoreInfo.getEntityCode(),
                                "userId", userId,
                                "satoken", satoken);
                        headers.set("ExtraInfo", JSON.toJSONString(extension));
                    })
                    .bodyValue(JSON.toJSONString(request))
                    .retrieve()
                    .onStatus(HttpStatusCode::is4xxClientError, r ->
                            r.bodyToMono(String.class).map(body ->
                                    new RuntimeException("Client error: " + body))
                    )
                    .bodyToFlux(String.class)
                    .doOnComplete(() -> {
                        log.info("✅ 规划智能体：全部数据已处理完，即将关闭规划智能体请求内部子智能体A2A通道[{}]", a2aUrl);
                        latch.countDown();
                    })
                    .doOnError(e -> {
                        log.error("❌ 规划智能体：请求内部子智能体A2A通道[{}]返回流异常：" + e.getMessage(), a2aUrl);
                        latch.countDown();
                    })
                    .doOnNext(s -> {
                        handleInnerSubAgentData(agentEntityCode, localStoreInfo, eventSink, s);
                    })
                    .subscribe();

            detectTaskCancelState(eventSink, disposable, a2aUrl, latch, Thread.currentThread().getId());
        } catch (Exception e) {
            log.error("内部智能体执行逻辑异常", e);
        }
    }

    @Override
    public void detectTaskCancelState(Sinks.Many<String> eventSink, Disposable disposable, Object a2aUrl, CountDownLatch latch, long threadId) throws InterruptedException {
        // 3 分钟总时长
        Duration totalTime = Duration.ofMinutes(ymlPropConfig.getSubTaskTimeOut());

        // 每秒一次的定时器，检测任务取消状态，如果任务取消状态为true，随时取消该任务
        Disposable timingDisposable = Flux.interval(Duration.ZERO, Duration.ofSeconds(1), Schedulers.parallel())
                .take(totalTime)                 // 到 3 分钟自动 complete
                .doOnNext(tick -> {
                    if (getCurrentThreadCancelState(threadId)) {
                        log.info("内部子智能体任务已取消[{}]", a2aUrl); // 由后面输出
                        // 规划出来的任务，如果某一个执行不成功，继续往下执行，将该任务通道断开
                        if (!disposable.isDisposed()) {
                            log.info("取消规划智能体请求内部子智能体[{}]订阅", a2aUrl);
                            disposable.dispose();   // 立即关闭连接
                        }
                        latch.countDown(); // 往下执行，取消定时检测
                    }
                })
                .subscribe();

        /*
         * 阻塞到处理完或任务取消
         */
        if (!latch.await(ymlPropConfig.getSubTaskTimeOut(), TimeUnit.MINUTES)) {
            log.info("规划智能体：等待内部子智能体A2A通道[{}]流数据超时", a2aUrl);
            eventSink.tryEmitNext(String.format("规划智能体：等待内部子智能体A2A通道[%s]流数据超时", a2aUrl));
            if (!disposable.isDisposed()) {
                log.info("取消规划智能体请求内部子智能体[{}]订阅", a2aUrl);
                disposable.dispose();   // 立即关闭连接
            }
        }
        // 如果 3 分钟之内请求A2A通道关闭，则停止该定时器
        timingDisposable.dispose();
    }

    private static void handleInnerSubAgentData(String agentEntityCode, LocalStoreInfo localStoreInfo, Sinks.Many<String> eventSink, String s) {
        log.info("规划智能体：请求内部子智能体A2A通道[{}]返回结果：[{}]", agentEntityCode, s);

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
            // 发起A2A流式接口->WebMvcSseServerAdapter.handleMessage->InMemoryTaskManager.onSendTaskSubscribe->onSendTaskSubscribe.enqueueEvent->WebMvcSseServerAdapter.sendMessage
            // 接收到内部子智能体产物->再继续后续逻辑
            eventSink.tryEmitNext(DigitalTwin.objectMapper.writeValueAsString(sendStreamingMessageResponse));
        } catch (JsonProcessingException e) {
            eventSink.tryEmitError(e);
            log.error("规划智能体：处理内部子智能体[{}]数据异常", agentEntityCode, e);
        }
    }

    private void addInternalAgent(String userId, String satoken, String agentCard, List<Map<String, Object>> list, Map<String, String> agentEntityCodeMap) {
        TwinEntityQuery twinEntityQuery = new TwinEntityQuery();
        twinEntityQuery.setAbilityCode(ymlPropConfig.getCommonAIAbilityCode());
        twinEntityQuery.setEntityType(2);
        List<DigitalTwinEntity> a2aEntities = digitalTwinEntityMapper.getDigitalTwinEntityList(twinEntityQuery);
        Map<String, Object> map;
        String magicUrl;
        String ipAddress;
        if (null != a2aEntities && !a2aEntities.isEmpty()) {
            Map<String, Object> detailMap;
            for (DigitalTwinEntity commonAIEntityCode : a2aEntities) {

                String entityCode = commonAIEntityCode.getEntityCode();
                Object description = igniteCacheAble.getHashValue(Constant.ENTITY_BASE_INFO_PRE + entityCode, "description");
                if (null == description) {
                    log.warn("获取[{}]实体描述信息失败", entityCode);
                    continue;
                }

                detailMap = new HashMap<>();

                // magic智能体管理 规划AI员工管理 组织下的ip要替换成用户对应的客户机的ip
                if (ymlPropConfig.getCommonAIManagerCode().equals(commonAIEntityCode.getOrganizationCode())) {
                    ipAddress = LOCAL_HOST_IPV4;
                } else {
                    ipAddress = obtainCloneMachineIp(userId, entityCode);
                    if (ipAddress == null) {
                        log.warn("获取[{}]实体ip地址失败", entityCode);
                        continue;
                    }
                }

                magicUrl = String.format("http://%s:7667/kunlun/a2a/api/%s/entity/%s/userid/%s/satoken/%s",
                        ipAddress, commonAIEntityCode.getAbilityCode(), commonAIEntityCode.getEntityCode(), userId, satoken);
                detailMap.put("url", magicUrl);
                detailMap.put("description", description);

                map = new HashMap<>();
                map.put("agentEntityCode", entityCode);
                map.put(agentCard, detailMap);

                list.add(map);

                agentEntityCodeMap.put(entityCode, magicUrl);
            }
        }
    }

    private String obtainCloneMachineIp(String userId, String entityCode) {
        LocalStoreInfo localStoreInfo = LocalStoreInfo.builder()
                .twinCode("DT_MagicComputerManage")
                .serviceCode("dataDetailsByKeyValue")
                .entityCode(entityCode)
                .abilityCode(ymlPropConfig.getCloneMachineAbilityCode())
                .build();

        try (DigitalEntityReserver ignore = new DigitalEntityReserver(localStoreInfo)) {
            DigitalTwin digitalTwin = DigitalTwinManager.getInstance().getEntity("DT_MagicComputerManage");
            if (digitalTwin == null) {
                log.error("获取DT_MagicComputerManage实例失败");
                return null;
            }

            KVCollection kvCollection = new KVCollection();
            kvCollection.put("propCode", new BasicString("PROP_MagicComputerManage"));
            kvCollection.put("field", new BasicString("Attr_UserID"));
            kvCollection.put("value", new BasicString(userId));
            DataSet dataSet = (DataSet) digitalTwin.executeService("dataDetailsByKeyValue", kvCollection);
            if (dataSet.getFirstRow().isEmpty()) {
                log.error("未查询到用户[{}]克隆机ip信息", entityCode);
                return null;
            }

            JSONObject jsonObject = (JSONObject) dataSet.getFirstRow().getValue("result");
            return jsonObject.getString("ATTR_VMADDRESS");
        } catch (Exception e) {
            log.error("获取克隆机ip异常", e);
        }

        return null;
    }


    String extractUserQuery(MessageSendParams ps) {
        List<Part<?>> parts = ps.message().getParts();
        return parts.stream()
                .filter(p -> p instanceof TextPart)
                .map(p -> ((TextPart) p).getText())
                .collect(Collectors.joining("\n"));
    }

    @NotNull
    private String getContent(String reqContent, DigitalSystem<?, ?> llmDigitalSystem) {
        // 组织提示词访问大模型
        DataSet dataSet;
        try {
            KVCollection params = new KVCollection();
            params.setStringValue("content", reqContent);
            dataSet = (DataSet) llmDigitalSystem.executeService("chatNoStreamOrigin", params);

            if (dataSet == null) {
                throw new IllegalStateException("大模型返回数据集为空");
            }
        } catch (Exception e) {
            log.error("请求大模型错误", e);
            throw StatusCodeException.error(StatusCode.E_SERVICE_UNAVAILABLE, "请求大模型错误", e);
        }

        if (null == dataSet.getFirstRow() || dataSet.getFirstRow().isEmpty()) {
            log.error("协同规划智能体思考出错，大模型返回数据为空");
            throw StatusCodeException.error(StatusCode.E_INTERNAL_ERROR, "协同规划智能体思考出错，大模型返回数据为空");
        }
        Object value = dataSet.getFirstRow().getValue("result");
        if (value == null) {
            throw StatusCodeException.error(StatusCode.E_INTERNAL_ERROR, "大模型返回结果字段为空");
        }
        JSONObject llmResponseJSON = JSONUtilities.readJSON(value.toString());
        log.info("大模型返回数据{}", llmResponseJSON.toString());

        JSONObject choice = llmResponseJSON.optJSONArray("choices")
                .optJSONObject(0);
        if (choice == null) { // 新增choice校验
            throw StatusCodeException.error(StatusCode.E_INTERNAL_ERROR, "大模型返回choice格式异常");
        }

        JSONObject messageJSONObject = choice.optJSONObject("message");
        String content = messageJSONObject.optString("content");
        if (content.isEmpty()) {
            log.error("大模型返回结果为空");
            throw StatusCodeException.error(StatusCode.E_INTERNAL_ERROR, "大模型返回结果为空");
        }
        log.info("大模型返回结果{}", content);
        return content;
    }

}
