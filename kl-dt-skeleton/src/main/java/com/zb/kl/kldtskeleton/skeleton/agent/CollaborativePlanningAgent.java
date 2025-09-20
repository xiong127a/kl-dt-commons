package com.zb.kl.kldtskeleton.skeleton.agent;

import com.alibaba.fastjson.JSON;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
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
import com.zb.kl.kldtskeleton.llm.tool.QASingle;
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
import reactor.core.publisher.Flux;
import reactor.core.publisher.Sinks;

import java.time.Duration;
import java.util.*;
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

    @Override
    public Flux<String> executeTask(
            @KLServiceParameter(code = "task", name = "页面A2A请求JSON字符串", description = "页面A2A请求JSON字符串", dataType = "STRING", extraInfos = {"isRequired:true"}) String task,
            @KLServiceParameter(code = "userId", name = "用户id", description = "用户id", dataType = "STRING", extraInfos = {"isRequired:true"}) String userId,
            @KLServiceParameter(code = "sessionId", name = "会话id", description = "会话id", dataType = "STRING", extraInfos = {"isRequired:true"}) String sessionId,
            @KLServiceParameter(code = "withPlan", name = "是否使用规划功能", description = "是否使用规划功能：是-true，否-false", dataType = "BOOLEAN", extraInfos = {"isRequired:false"}) Boolean withPlan,
            @KLServiceParameter(code = "historicalQuantity", name = "请求大模型时，携带的会话历史记录数量", description = "请求大模型时，携带的会话历史记录数量（每次prompt提问属于一次历史记录）",
                    dataType = "INT", extraInfos = {"isRequired:false"}) Integer historicalQuantity) {
        log.info("执行任务:task={} userId={} sessionId={} withPlan={}", task, userId, sessionId, withPlan);

        // 创建一个 Sink，用于发布实时数据流
        Sinks.Many<String> eventSink = Sinks.many().multicast().onBackpressureBuffer();
        eventSink.tryEmitNext("协同规划智能体开始执行任务");

        try {

            DigitalTwin a2AProtocolProxy = DigitalTwinManager.getInstance().getEntity("A2AProtocolProxy");
            if (null == a2AProtocolProxy) {
                log.error("A2AProtocolProxy智能体未初始化成功，请在管理平台重新编辑并保存一下。");
                eventSink.tryEmitNext("A2AProtocolProxy智能体未初始化成功，请在管理平台重新编辑并保存一下。\\n");
                eventSink.tryEmitComplete();
                return eventSink.asFlux();
            }
            List<Map<String, Object>> list = new ArrayList<>();

            Map<String, Object> map;
            // 通过配置找到A2A协议代理子智能体
            TwinEntityQuery twinEntityQuery = new TwinEntityQuery();
            twinEntityQuery.setAbilityCode(ThreadLocalUtil.getAbilityCode());
            twinEntityQuery.setTwinCode("A2AProtocolProxy");
            List<DigitalTwinEntity> a2aEntities = digitalTwinEntityMapper.getDigitalTwinEntityList(twinEntityQuery);
            if (null == a2aEntities || a2aEntities.isEmpty()) {
                log.warn("未找到A2A协议代理子智能体");
                eventSink.tryEmitNext("未找到A2A协议代理子智能体\\n");
                eventSink.tryEmitComplete();
                return eventSink.asFlux();
            }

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
                    map.put(agentCard, firstRow.getStringValue("result"));
                    list.add(map);
                }
            }
            if (list.isEmpty()) {
                log.warn("未找到A2A协议代理子智能体");
                eventSink.tryEmitNext("未找到A2A协议代理子智能体\\n");
                eventSink.tryEmitComplete();
                return eventSink.asFlux();
            }

            QASingle qaSingle = new QASingle();
            SendStreamingMessageRequest sendStreamingMessageRequest = DigitalTwin.objectMapper.readValue(task, new TypeReference<>() {
            });

            String taskDetails = extractUserQuery(sendStreamingMessageRequest.getParams());
            qaSingle.addMessage(new Message().setRole("user").setContent(taskDetails));
            DigitalTwinEntityConfig configuration = entityConfigMapper.getByEntityCode(ThreadLocalUtil.getEntityCode());
            if (configuration == null || StringUtils.isBlank(configuration.getConfigInfo())) {
                return interruptExecutionReturn(eventSink, "当前智能体的配置为空，请编辑保存该智能体的配置信息。\\n");
            }
            JSONObject settingInfo = new JSONObject(configuration.getConfigInfo());
            JSONArray datasource;
            // VLLM数据源
            if (!settingInfo.has("datasource") || (datasource = settingInfo.getJSONArray("datasource")).isEmpty()) {
                return interruptExecutionReturn(eventSink, "请选择大模型并保存当前配置");
            }
            if (!datasource.getJSONObject(0).has("vllmDatasource")) {
                return interruptExecutionReturn(eventSink, "请选择大模型并保存当前配置");
            }
            String llmCode = datasource.getJSONObject(0).getString("vllmDatasource");
            DigitalSystem<?, ?> llmDigitalSystem = DigitalSystemManager.getInstance().getEntity(llmCode);
            if (llmDigitalSystem == null) {
                return interruptExecutionReturn(eventSink, String.format("数据源实例[id=%s]不存在，请检查数据源实例初始化逻辑", llmCode));
            }

            List<Message> requestLlmMessages = new ArrayList<>();
            requestLlmMessages.add(new Message().setRole("system").setContent(String.format(PLAN_PROMPT, list)));
            requestLlmMessages.add(new Message().setRole("user").setContent(taskDetails));

            LocalStoreInfo localStoreInfo = ThreadLocalUtil.getLocalStoreInfo();
            executorService.execute(() -> {
                try {
                    ThreadLocalUtil.setLocalStoreInfo(localStoreInfo);
                    String content = getContent(JSON.toJSONString(requestLlmMessages), llmDigitalSystem);
                    String[] split = content.split("</think>");
                    String result = split[1];
                    if (!result.contains("<result>") || !result.contains("</result>")) {
                        log.info("大模型未进行任务规划，返回数据为[{}]", content);
                        eventSink.tryEmitNext(content);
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

                    log.info("规划出来的结果为: [{}]", resultList);

                    StringBuilder planResult = new StringBuilder("我将按照下列计划进行工作：\\n");
                    eventSink.tryEmitNext("我将按照下列计划进行工作：");
                    StringBuilder requestBuilder = new StringBuilder("完整任务：").append(taskDetails).append("；分步任务：");
                    for (Map<String, Object> resultMap : resultList) {
                        String step = (String) resultMap.get("step");
                        requestBuilder.append(step).append("、");
                        eventSink.tryEmitNext(step);
                        planResult.append(step);
                    }
                    requestBuilder.deleteCharAt(requestBuilder.length() - 1).append("；");

                    planResult.append("在我的工作过程中，你可以随时打断我，告诉我新的信息或者调整计划。\\n");
                    eventSink.tryEmitNext("在我的工作过程中，你可以随时打断我，告诉我新的信息或者调整计划。");
                    qaSingle.addMessage(new Message().setRole("assistant").setContent(planResult.toString()));

                    // 调用子智能体的服务
                    StringBuilder stringBuilder = new StringBuilder();
                    List<Part<?>> textParts = new ArrayList<>();
                    textParts.add(new TextPart(requestBuilder.toString()));
                    io.a2a.spec.Message.Builder messageBuilder = new io.a2a.spec.Message.Builder()
                            .role(io.a2a.spec.Message.Role.USER)
                            .taskId(sendStreamingMessageRequest.getParams().message().getTaskId());
                    for (Map<String, Object> resultMap : resultList) {
                        String step = (String) resultMap.get("step");
                        stringBuilder.append("规划出来的子任务：").append(step).append("\n\r");

                        textParts.add(new TextPart(step));
//                        textParts.add(new FilePart(new FileWithUri("text/plain", "user_info_1.xlsx", "https://example.com/path/to/file.txt")));
                        eventSink.tryEmitNext(step);
                        qaSingle.addMessage(new Message().setRole("assistant").setContent(step));

                        Object agentEntityCode = resultMap.get("agentEntityCode");

                        try (DigitalEntityReserver ignore = new DigitalEntityReserver(LocalStoreInfo.builder()
                                .twinCode("A2AProtocolProxy")
                                .entityCode(agentEntityCode.toString())
                                .serviceCode("executeTask")
                                .build())) {
                            KVCollection kvCollection = new KVCollection();

                            SendStreamingMessageRequest request = new SendStreamingMessageRequest.Builder()
                                    .params(new MessageSendParams.Builder()
                                            .message(messageBuilder
                                                    .parts(Collections.unmodifiableList(textParts))
                                                    .build()).build()).build();

                            kvCollection.put("task", new BasicString(DigitalTwin.objectMapper.writeValueAsString(request)));
                            kvCollection.put("userId", new BasicString(userId));
                            kvCollection.put("sessionId", new BasicString(sessionId));

                            log.info("发送A2A镜像代理请求：[{}]", agentEntityCode);

                            Flux<String> subAgentFlux = (Flux<String>) a2AProtocolProxy.executeService("executeTask", kvCollection);

                            StringBuilder subResult = new StringBuilder();
                            StringBuilder textPartsResultBuilder = new StringBuilder("[" + step + "]结果：");
                            // 子智能体产物
                            subAgentFlux.doOnComplete(() -> log.info("子智能体[{}]处理完毕", agentEntityCode))
                                    // 此流发出的两个信号之间的超时时间
                                    .timeout(Duration.ofMinutes(5))
                                    .subscribe(s -> {
                                        try {
                                            SendStreamingMessageResponse sendStreamingMessageResponse = DigitalTwin.objectMapper.readValue(s, new TypeReference<>() {
                                            });
                                            StreamingEventKind streamingEventKind = sendStreamingMessageResponse.getResult();
                                            if (streamingEventKind instanceof TaskStatusUpdateEvent taskStatusUpdateEvent) {
                                                taskStatusUpdateEvent.getStatus().message().getParts().forEach(part -> {
                                                    if (part instanceof TextPart textPart) {
                                                        try {
                                                            Map<String, Object> a2AgentResult = DigitalTwin.objectMapper.readValue(textPart.getText(), new TypeReference<>() {
                                                            });

                                                            Object contentObj = a2AgentResult.get("content");
                                                            if (null != contentObj) {
                                                                textPartsResultBuilder.append(contentObj);
                                                            }
                                                        } catch (JsonProcessingException e) {
                                                            // 非子智能体调用大模型返回数据格式，不拼接结果
                                                        }
                                                    } else if (part instanceof FilePart filePart) {

                                                    } else if (part instanceof DataPart dataPart) {
                                                        Map<String, Object> data = dataPart.getData();
                                                        if (null != data) {
                                                            try {
                                                                // 提示信息添加到结果中
                                                                textPartsResultBuilder.append(DigitalTwin.objectMapper.writeValueAsString(data));
                                                            } catch (JsonProcessingException e) {
                                                                throw new RuntimeException(e);
                                                            }
                                                        }
                                                    }
                                                });
                                            } else if (streamingEventKind instanceof TaskArtifactUpdateEvent taskArtifactUpdateEvent) {
                                                taskArtifactUpdateEvent.getArtifact().parts().forEach(textPart -> {
                                                    TextPart text = (TextPart) textPart;
                                                    try {
                                                        Map<String, Object> a2AgentResult = DigitalTwin.objectMapper.readValue(text.getText(), new TypeReference<>() {
                                                        });

                                                        Object contentObj = a2AgentResult.get("content");
                                                        if (null != contentObj) {
                                                            textPartsResultBuilder.append(contentObj);
                                                        }
                                                    } catch (JsonProcessingException e) {
                                                        // 非子智能体调用大模型返回数据格式，不拼接结果
                                                    }
                                                });
                                            }
                                        } catch (JsonProcessingException e) {
                                            throw new RuntimeException(e);
                                        }

                                        eventSink.tryEmitNext(s);
                                        subResult.append(s);
                                    });

                            subAgentFlux.blockLast();

                            textParts.add(new TextPart(textPartsResultBuilder.toString()));
                            stringBuilder.append("子任务的执行结果：").append(subResult).append("\r");
                            qaSingle.addMessage(new Message().setRole("assistant").setContent(subResult.toString()));
                        }
                    }

                    // 做最后总结
                    List<Message> requestLlmMessages2 = new ArrayList<>();
                    requestLlmMessages2.add(new Message().setRole("system").setContent(SUMMARY_PROMPT));
                    String summeryPrompt = "完整任务：%s\n\r已规划子任务及子任务执行结果：%s";
                    requestLlmMessages2.add(new Message().setRole("user").setContent(String.format(summeryPrompt, taskDetails, stringBuilder)));
                    String summeryResult = getContent(JSON.toJSONString(requestLlmMessages2), llmDigitalSystem);
                    log.info("总结结果为: [{}]", summeryResult);
                    eventSink.tryEmitNext("协同规划智能体的工作已经完成，以下是我的总结：");
                    eventSink.tryEmitNext(summeryResult);

                    eventSink.tryEmitNext("协同规划智能体处理完毕。");
                    eventSink.tryEmitComplete();
                } catch (Exception e) {
                    log.error("协同规划智能体执行异常", e);
                    eventSink.tryEmitNext("协同规划智能体执行异常：" + e.getMessage());
                    eventSink.tryEmitComplete();
                } finally {
                    ThreadLocalUtil.clear();
                }
            });


            return eventSink.asFlux();
        } catch (Exception e) {
            return interruptExecutionReturn(eventSink, e.getMessage());
        }

        // 获取相关智能体的agentCard信息，将当前任务、相关智能体agentCard信息、相关智能体code发送给大模型，让大模型根据每个智能体的技能去拆分任务

        // 按照步骤分智能体去执行，【获取每步执行结果，将当前步骤任务及执行结果给大模型，让其判断是否执行成功，是否需要重新执行】

        // 分步骤执行及结果输出，最终结果返回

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
