package com.zb.kl.kldtskeleton.skeleton.agent;

import com.alibaba.fastjson.JSON;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.zb.kl.kldtcommons.common.Constant;
import com.zb.kl.kldtcommons.common.exceptions.StatusCode;
import com.zb.kl.kldtcommons.common.exceptions.StatusCodeException;
import com.zb.kl.kldtcommons.entity.DigitalTwinEntity;
import com.zb.kl.kldtcommons.entity.DigitalTwinEntityConfig;
import com.zb.kl.kldtcommons.entity.TwinEntityQuery;
import com.zb.kl.kldtmetadata.metadata.annotations.*;
import com.zb.kl.kldtmetadata.types.ConfType;
import com.zb.kl.kldtmetadata.types.DataSet;
import com.zb.kl.kldtmetadata.types.basictypes.BasicString;
import com.zb.kl.kldtmetadata.types.collections.KVCollection;
import com.zb.kl.kldtmetadata.utils.JSONUtilities;
import com.zb.kl.kldtskeleton.digital_system.definition.DigitalSystem;
import com.zb.kl.kldtskeleton.entity.LocalStoreInfo;
import com.zb.kl.kldtskeleton.llm.Message;
import com.zb.kl.kldtskeleton.managers.DigitalSystemManager;
import com.zb.kl.kldtskeleton.managers.DigitalTwinManager;
import com.zb.kl.kldtskeleton.skeleton.DigitalTwin;
import com.zb.kl.kldtskeleton.utils.DigitalEntityReserver;
import com.zb.kl.kldtskeleton.utils.ThreadLocalUtil;
import io.a2a.spec.*;
import lombok.AccessLevel;
import lombok.experimental.Accessors;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.jetbrains.annotations.NotNull;
import org.json.JSONArray;
import org.json.JSONObject;
import org.slf4j.MDC;
import org.springframework.http.HttpStatusCode;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Sinks;

import java.time.Duration;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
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

    final String PLAN_PROMPT = """
            #角色定义
              你是协同规划智能体，你的工作包括：
              1、接收来自用户的指令。
              2、根据<skill></skill>标签中不同子智能体具有的能力（description字段描述），将任务拆分成各个子任务，并交由子智能体执行。任务规划应分步骤、明确每个步骤的任务内容、负责执行具体任务的子智能体、输入、输出参数。
              3、向各智能体下达任务指令，并收集他们的反馈。
              4、汇总所有结果，形成最终报告给用户。

              输出格式请按照<result><\\/result>标签中输出格式来输出。

              <skill>%s</skill>
                  <result>[{"step":"数据收集与研究","agentEntityCode":"ENTITY_Space_Based","param":"数据收集与研究"},{"step":"数据整理与分析","agentEntityCode":"ENTITY_Vacuous_Basis","param":"数据整理与分析"},{"step":"网页开发与设计","agentEntityCode":"ENTITY_Sea_Based","param":"网页开发与设计"},{"step":"网页部署与测试","agentEntityCode":"ENTITY_Planning","param":"网页部署与测试"},{"step":"微信公众号发布准备","agentEntityCode":"ENTITY_Planning","param":"微信公众号发布准备"},{"step":"结果交付","agentEntityCode":"ENTITY_Planning","param":"结果交付"}]<\\/result>
                  """;

    final String SUMMARY_PROMPT = """
            #角色定义
              你是协同规划智能体，你的工作包括：
              1、接受整体任务、已规划子任务及子任务执行结果，汇总结果，形成最终报告给用户。
            """;

    public List<Map<String, Object>> getTaskStates(String taskId) {
        return taskStates.get(taskId);
    }

    @Override
    public Flux<String> executeTask(
            @KLServiceParameter(code = "task", name = "页面A2A请求JSON字符串", description = "页面A2A请求JSON字符串", dataType = "STRING", extraInfos = {"isRequired:true"}) String task,
            @KLServiceParameter(code = "userId", name = "用户id", description = "用户id", dataType = "STRING", extraInfos = {"isRequired:true"}) String userId,
            @KLServiceParameter(code = "sessionId", name = "会话id", description = "会话id", dataType = "STRING", extraInfos = {"isRequired:true"}) String sessionId,
            @KLServiceParameter(code = "satoken", name = "satoken", description = "satoken", dataType = "STRING", extraInfos = {"isRequired:false"}) String satoken,
            @KLServiceParameter(code = "withPlan", name = "是否使用规划功能", description = "是否使用规划功能：是-true，否-false", dataType = "BOOLEAN", extraInfos = {"isRequired:false"}) Boolean withPlan,
            @KLServiceParameter(code = "historicalQuantity", name = "请求大模型时，携带的会话历史记录数量", description = "请求大模型时，携带的会话历史记录数量（每次prompt提问属于一次历史记录）",
                    dataType = "INT", extraInfos = {"isRequired:false"}) Integer historicalQuantity) {
        log.info("执行任务:task={} userId={} sessionId={} withPlan={} satoken={}", task, userId, sessionId, withPlan, satoken);

        // 创建一个 Sink，用于发布实时数据流
        Sinks.Many<String> eventSink = Sinks.many().multicast().onBackpressureBuffer();
//        wordForWord("协同规划智能体开始执行任务。\\n", eventSink);
        eventSink.tryEmitNext("协同规划智能体开始执行任务。\\n");
        AtomicReference<String> taskIdReference = new AtomicReference<>();
        try {
            DigitalTwin a2AProtocolProxy = DigitalTwinManager.getInstance().getEntity("A2AProtocolProxy");
            if (null == a2AProtocolProxy) {
                log.error("A2AProtocolProxy智能体未初始化成功，请在管理平台重新编辑并保存一下。");
                eventSink.tryEmitNext("A2AProtocolProxy智能体未初始化成功，请在管理平台重新编辑并保存一下。\\n");
                eventSink.tryEmitComplete();
                return eventSink.asFlux();
            }

            DigitalTwinEntityConfig configuration = entityConfigMapper.getByEntityCode(ThreadLocalUtil.getEntityCode());
            if (configuration == null || StringUtils.isBlank(configuration.getConfigInfo())) {
                return interruptExecutionReturn(sessionId, eventSink, "当前智能体的配置为空，请编辑保存该智能体的配置信息。\\n");
            }
            JSONObject settingInfo = new JSONObject(configuration.getConfigInfo());
            JSONArray datasource;
            // VLLM数据源
            if (!settingInfo.has("datasource") || (datasource = settingInfo.getJSONArray("datasource")).isEmpty()) {
                return interruptExecutionReturn(sessionId, eventSink, "请选择大模型并保存当前配置");
            }
            if (!datasource.getJSONObject(0).has("vllmDatasource")) {
                return interruptExecutionReturn(sessionId, eventSink, "请选择大模型并保存当前配置");
            }
            String llmCode = datasource.getJSONObject(0).getString("vllmDatasource");
            DigitalSystem<?, ?> llmDigitalSystem = DigitalSystemManager.getInstance().getEntity(llmCode);
            if (llmDigitalSystem == null) {
                return interruptExecutionReturn(sessionId, eventSink, String.format("数据源实例[id=%s]不存在，请检查数据源实例初始化逻辑", llmCode));
            }

            final LocalStoreInfo localStoreInfo = ThreadLocalUtil.getLocalStoreInfo();
            executorService.execute(() -> {
                try {
                    ThreadLocalUtil.setLocalStoreInfo(localStoreInfo);

                    List<Map<String, Object>> list = new ArrayList<>();
                    Map<String, String> internalAgentMap = new HashMap<>();

                    obtainAgentCard(userId, satoken, a2AProtocolProxy, list, internalAgentMap);

                    if (list.isEmpty()) {
                        log.warn("未找到A2A协议代理子智能体");
                        eventSink.tryEmitNext("未找到A2A协议代理子智能体\\n");
                        eventSink.tryEmitComplete();
                        return;
                    }

                    List<Message> requestLlmMessages = new ArrayList<>();
                    requestLlmMessages.add(new Message().setRole("system").setContent(String.format(PLAN_PROMPT, JSON.toJSONString(list))));
                    SendStreamingMessageRequest sendStreamingMessageRequest = DigitalTwin.objectMapper.readValue(task, new TypeReference<>() {
                    });

                    String taskDetails = extractUserQuery(sendStreamingMessageRequest.getParams());
                    requestLlmMessages.add(new Message().setRole("user").setContent(taskDetails));

                    String content = getContent(JSON.toJSONString(requestLlmMessages), llmDigitalSystem);
                    String[] split = content.split("</think>");
                    String result = split[1];
                    if (!result.contains("<result>") || !result.contains("</result>")) {
                        log.info("大模型未进行任务规划，返回数据为[{}]", content);
                        eventSink.tryEmitNext(content);
//                        wordForWord("协同规划智能体任务处理结束。", eventSink);
                        eventSink.tryEmitNext("协同规划智能体任务处理结束。");
                        eventSink.tryEmitComplete();
                        return;
                    }

                    List<Map> resultList;
                    try {
                        String resultLabel = result.substring(result.lastIndexOf("<result>") + 8, result.indexOf("</result>"));
                        resultList = JSON.parseArray(resultLabel, Map.class);
                    } catch (Exception e) {
                        log.info("大模型未进行任务规划，返回数据为[{}]", content);
                        eventSink.tryEmitNext(content);
                        eventSink.tryEmitComplete();
                        return;
                    }

                    log.info("规划出来的结果为: [{}]", JSON.toJSONString(resultList));

                    String taskId = sendStreamingMessageRequest.getParams().message().getTaskId();
                    taskIdReference.set(taskId);
                    taskStates.put(taskId, resultList.stream()
                            .map(subTask ->
                                    {
                                        Map<String, Object> map = new HashMap<>();
                                        map.put("name", subTask.get("step"));
                                        map.put("taskState", TaskState.SUBMITTED.asString());
                                        return map;
                                    }
                            )
                            .collect(Collectors.toList()));

//                    wordForWord("我将按照下列计划进行工作：\\n", eventSink);
                    eventSink.tryEmitNext("我将按照下列计划进行工作：\\n");
                    StringBuilder requestBuilder = new StringBuilder("完整任务：").append(taskDetails).append("；分步任务：");
                    for (Map<String, Object> resultMap : resultList) {
                        String step = (String) resultMap.get("step");
                        requestBuilder.append(step).append("、");
                        eventSink.tryEmitNext(step + "\\n");
                    }
                    requestBuilder.deleteCharAt(requestBuilder.length() - 1).append("；");

//                    wordForWord("在我的工作过程中，你可以随时打断我，告诉我新的信息或者调整计划。\\n", eventSink);
                    eventSink.tryEmitNext("在我的工作过程中，你可以随时打断我，告诉我新的信息或者调整计划。\\n");

                    // 调用子智能体的服务
                    StringBuilder stringBuilder = new StringBuilder();
                    List<Part<?>> textParts = new ArrayList<>();
                    textParts.add(new TextPart(requestBuilder.toString()));
                    for (Map<String, Object> resultMap : resultList) {
                        String step = (String) resultMap.get("step");
                        stringBuilder.append("规划出来的子任务：").append(step).append("\n\r");

                        textParts.add(new TextPart(step));
//                        wordForWord(step + "\\n", eventSink);
                        // 前端展示标题
                        eventSink.tryEmitNext("#PARAGRAPH#" + step + "\\n");

                        Object agentEntityCode = resultMap.get("agentEntityCode");

                        // 内部智能体执行逻辑
                        List<String> lineage = igniteCacheAble.getHashValue(Constant.ENTITY_BASE_INFO_PRE + agentEntityCode, "lineage");
                        if (!lineage.contains("A2AProtocolProxy")) {
                            SendStreamingMessageRequest request = new SendStreamingMessageRequest.Builder()
                                    .params(new MessageSendParams.Builder()
                                            .message(new io.a2a.spec.Message.Builder()
                                                    .role(io.a2a.spec.Message.Role.USER)
                                                    .taskId("#SUB_TASK#" + taskId)
                                                    .parts(Collections.unmodifiableList(textParts))
                                                    .contextId(sendStreamingMessageRequest.getParams().message().getContextId())
                                                    .build()).build()).build();

                            internalAgentExecute(request, userId, satoken, agentEntityCode, internalAgentMap, localStoreInfo, eventSink, stringBuilder);
                        } else {
                            KVCollection kvCollection = new KVCollection();

                            SendStreamingMessageRequest request = new SendStreamingMessageRequest.Builder()
                                    .params(new MessageSendParams.Builder()
                                            .message(new io.a2a.spec.Message.Builder()
                                                    .role(io.a2a.spec.Message.Role.USER)
                                                    .taskId(taskId)
                                                    .parts(Collections.unmodifiableList(textParts))
                                                    .contextId(sendStreamingMessageRequest.getParams().message().getContextId())
                                                    .build()).build()).build();

                            kvCollection.put("task", new BasicString(DigitalTwin.objectMapper.writeValueAsString(request)));
                            kvCollection.put("userId", new BasicString(userId));
                            kvCollection.put("sessionId", new BasicString(sessionId));
                            kvCollection.put("satoken", new BasicString(satoken));

                            a2aProtocolProxyAgentExecute(kvCollection, agentEntityCode, textParts, a2AProtocolProxy, eventSink, stringBuilder);
                        }

                        for (Map<String, Object> subTask : taskStates.get(taskId)) {
                            if (step.equals(subTask.get("name"))) {
                                subTask.put("taskState", TaskState.COMPLETED.asString());
                            }
                        }
                    }

                    // 做最后总结
                    List<Message> requestLlmSummaryMessages = new ArrayList<>();
                    requestLlmSummaryMessages.add(new Message().setRole("system").setContent(SUMMARY_PROMPT));
                    String summeryPrompt = "完整任务：%s\n\r已规划子任务及子任务执行结果：%s";
                    requestLlmSummaryMessages.add(new Message().setRole("user").setContent(String.format(summeryPrompt, taskDetails, stringBuilder)));
                    String summeryResult = getContent(JSON.toJSONString(requestLlmSummaryMessages), llmDigitalSystem);
                    log.info("总结结果为: [{}]", summeryResult);
//                    wordForWord("协同规划智能体的工作已经完成，以下是我的总结：", eventSink);
                    eventSink.tryEmitNext("协同规划智能体的工作已经完成，以下是我的总结：");
                    eventSink.tryEmitNext(summeryResult);

//                    wordForWord("协同规划智能体任务处理结束。", eventSink);
                    eventSink.tryEmitNext("协同规划智能体任务处理结束。");
                    eventSink.tryEmitComplete();
                } catch (Exception e) {
                    log.error("协同规划智能体执行异常", e);
                    eventSink.tryEmitNext("协同规划智能体执行异常：" + e.getMessage());
                    eventSink.tryEmitComplete();
                } finally {
                    ThreadLocalUtil.clear();
                    /*if (!taskIdReference.get().isEmpty()){
                        taskStates.remove(taskIdReference.get());
                    }*/
                }
            });


            return eventSink.asFlux();
        } catch (Exception e) {
            return interruptExecutionReturn(sessionId, eventSink, e.getMessage());
        }
    }

    private static void obtainAgentCard(String userId, String satoken, DigitalTwin a2AProtocolProxy, List<Map<String, Object>> list, Map<String, String> agentEntityCodeMap) throws Exception {
        // 通过配置找到A2A协议代理子智能体
        TwinEntityQuery twinEntityQuery = new TwinEntityQuery();
        twinEntityQuery.setAbilityCode(ThreadLocalUtil.getAbilityCode());
        twinEntityQuery.setTwinCode("A2AProtocolProxy");
        List<DigitalTwinEntity> a2aEntities = digitalTwinEntityMapper.getDigitalTwinEntityList(twinEntityQuery);
        Map<String, Object> map;
        String agentCard = "agentCard";
        for (DigitalTwinEntity a2aProtocolProxyEntity : a2aEntities) {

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
    }

    private static void a2aProtocolProxyAgentExecute(KVCollection kvCollection, Object agentEntityCode, List<Part<?>> textParts, DigitalTwin a2AProtocolProxy,
                                                     Sinks.Many<String> eventSink, StringBuilder stringBuilder) throws Exception {
        StringBuilder subResult = new StringBuilder();
        try (DigitalEntityReserver ignore = new DigitalEntityReserver(LocalStoreInfo.builder()
                .twinCode("A2AProtocolProxy")
                .entityCode(agentEntityCode.toString())
                .serviceCode("executeTask")
                .build())) {

            log.info("规划智能体：发送A2A镜像代理请求：[{}]", agentEntityCode);

            Flux<String> subAgentFlux = (Flux<String>) a2AProtocolProxy.executeService("executeTask", kvCollection);

            // 子智能体产物
            subAgentFlux.doOnComplete(new Runnable() {
                        @Override
                        public void run() {
                            log.info("规划智能体：外部子智能体[{}]doOnComplete处理完毕", agentEntityCode);
                        }
                    })
                    .doOnTerminate(new Runnable() {
                        @Override
                        public void run() {
                            log.info("规划智能体：外部子智能体[{}]doOnTerminate处理完毕", agentEntityCode);
                        }
                    })
                    // 此流发出的两个信号之间的超时时间
                    .timeout(Duration.ofMinutes(5))
                    .subscribe(s -> {
                        try {
                            SendStreamingMessageResponse sendStreamingMessageResponse = DigitalTwin.objectMapper.readValue(s, new TypeReference<>() {
                            });
                            StreamingEventKind streamingEventKind = sendStreamingMessageResponse.getResult();
                            if (streamingEventKind instanceof TaskStatusUpdateEvent taskStatusUpdateEvent) {
                                io.a2a.spec.Message message = taskStatusUpdateEvent.getStatus().message();
                                if (null == message) {
                                    eventSink.tryEmitNext(s);
                                    subResult.append(s);
                                    return;
                                }
                                message.getParts().forEach(part -> {
                                    if (part instanceof TextPart textPart) {
                                        textParts.add(JSON.parseObject(JSON.toJSONString(textPart), TextPart.class));
                                    } else if (part instanceof FilePart filePart) {
                                        textParts.add(JSON.parseObject(JSON.toJSONString(filePart), FilePart.class));
                                    } else if (part instanceof DataPart dataPart) {
                                        textParts.add(JSON.parseObject(JSON.toJSONString(dataPart), DataPart.class));
                                    }
                                });
                            } else if (streamingEventKind instanceof TaskArtifactUpdateEvent taskArtifactUpdateEvent) {
                                Artifact artifact = taskArtifactUpdateEvent.getArtifact();
                                if (artifact == null || artifact.parts().isEmpty()) {
                                    eventSink.tryEmitNext(s);
                                    subResult.append(s);
                                    return;
                                }
                                artifact.parts().forEach(part -> {
                                    if (part instanceof TextPart textPart) {
                                        textParts.add(JSON.parseObject(JSON.toJSONString(textPart), TextPart.class));
                                    } else if (part instanceof FilePart filePart) {
                                        textParts.add(JSON.parseObject(JSON.toJSONString(filePart), FilePart.class));
                                    } else if (part instanceof DataPart dataPart) {
                                        textParts.add(JSON.parseObject(JSON.toJSONString(dataPart), DataPart.class));
                                    }
                                });
                            }
                        } catch (JsonProcessingException e) {
                            log.error("规划智能体：外部子智能体[{}]处理消息[{}]异常", agentEntityCode, s);
                            eventSink.tryEmitError(e);
                            throw new RuntimeException(e);
                        }

                        log.info("规划智能体：外部子智能体[{}]收到消息[{}]", agentEntityCode, s);
                        eventSink.tryEmitNext(s);
                        subResult.append(s);
                    });

            subAgentFlux.blockLast();

            stringBuilder.append("规划智能体：外部子任务的执行结果：").append(subResult).append("\r");
        }
    }

    private static void internalAgentExecute(SendStreamingMessageRequest request, String userId, String satoken, Object agentEntityCode, Map<String, String> internalAgentMap,
                                             LocalStoreInfo localStoreInfo, Sinks.Many<String> eventSink, StringBuilder stringBuilder) {
        StringBuilder subResult = new StringBuilder();
        try {
            String a2aUrl = internalAgentMap.get(agentEntityCode.toString());
            log.info("规划智能体：发起内部A2A请求：[{}]", a2aUrl);
            CountDownLatch countDownLatch = new CountDownLatch(1);

            WebClient.create()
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
                    .<String>handle((s, sink) -> {
                        log.info("规划智能体：外部A2A [{}]返回结果：{}", agentEntityCode, s);

                        try {
                            SendStreamingMessageResponse sendStreamingMessageResponse = DigitalTwin.objectMapper.readValue(s, new TypeReference<>() {
                            });
                            StreamingEventKind streamingEventKind = sendStreamingMessageResponse.getResult();
                            if (streamingEventKind instanceof TaskStatusUpdateEvent taskStatusUpdateEvent) {

                                TaskStatus status = taskStatusUpdateEvent.getStatus();
                                if (TaskState.INPUT_REQUIRED == status.state()) {
                                    status.message().getParts().forEach(part -> {
                                        if (part instanceof DataPart dataPart) {
                                            Map<String, Object> data = dataPart.getData();
                                            if (null != data) {
                                                Map<String, String> extension = Map.of("entityCode", localStoreInfo.getEntityCode());
                                                data.put("ExtraInfo", extension);
                                            }
                                        }
                                    });
                                }
                            }

                            eventSink.tryEmitNext(DigitalTwin.objectMapper.writeValueAsString(sendStreamingMessageResponse));
                        } catch (JsonProcessingException e) {
                            eventSink.tryEmitError(e);
                        }
                    })
                    .doOnComplete(() -> {
                        log.info("规划智能体：调用内部子智能体[{}]处理完毕", agentEntityCode);
                    })
                    .doOnTerminate(new Runnable() {
                        @Override
                        public void run() {
                            log.info("规划智能体：调用内部子智能体[{}]处理完毕,countDownLatch.countDown()", agentEntityCode);
                            countDownLatch.countDown();
                        }
                    })
                    .publish()
                    .connect();

            if (!countDownLatch.await(3, TimeUnit.MINUTES)) {
                log.error("规划智能体：调用内部智能体A2A任务执行超时");
            }

            stringBuilder.append("规划智能体：内部子任务的执行结果：").append(subResult).append("\r");
        } catch (Exception e) {
            log.error("内部智能体执行逻辑异常", e);
        }
    }

    private static void addInternalAgent(String userId, String satoken, String agentCard, List<Map<String, Object>> list, Map<String, String> agentEntityCodeMap) {
        TwinEntityQuery twinEntityQuery = new TwinEntityQuery();
        twinEntityQuery.setAbilityCode("17060192942944");
        twinEntityQuery.setEntityType(2);
        List<DigitalTwinEntity> a2aEntities = digitalTwinEntityMapper.getDigitalTwinEntityList(twinEntityQuery);
        Map<String, Object> map;
        String magicUrl;
        if (null != a2aEntities && !a2aEntities.isEmpty()) {
            Map<String, Object> detailMap;
            for (DigitalTwinEntity a2aProtocolProxyEntity : a2aEntities) {

                String entityCode = a2aProtocolProxyEntity.getEntityCode();
                Object description = igniteCacheAble.getHashValue(Constant.ENTITY_BASE_INFO_PRE + entityCode, "description");
                if (null == description) {
                    log.warn("获取[{}]实体描述信息失败", entityCode);
                    continue;
                }

                detailMap = new HashMap<>();
                magicUrl = String.format("http://%s:7667/kunlun/a2a/api/%s/entity/%s/userid/%s/satoken/%s",
                        LOCAL_HOST_IPV4, a2aProtocolProxyEntity.getAbilityCode(), a2aProtocolProxyEntity.getEntityCode(), userId, satoken);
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
