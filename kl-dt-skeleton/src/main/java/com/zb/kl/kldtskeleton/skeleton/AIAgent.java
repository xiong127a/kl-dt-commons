package com.zb.kl.kldtskeleton.skeleton;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.zb.kl.kldtcommons.common.Constant;
import com.zb.kl.kldtcommons.common.exceptions.StatusCode;
import com.zb.kl.kldtcommons.common.exceptions.StatusCodeException;
import com.zb.kl.kldtcommons.entity.*;
import com.zb.kl.kldtcommons.utils.SnowflakeIdWorker;
import com.zb.kl.kldtcommons.utils.response.Response;
import com.zb.kl.kldtmetadata.metadata.FieldDefinition;
import com.zb.kl.kldtmetadata.metadata.ServiceDefinition;
import com.zb.kl.kldtmetadata.metadata.annotations.*;
import com.zb.kl.kldtmetadata.types.DataSet;
import com.zb.kl.kldtmetadata.types.DataType;
import com.zb.kl.kldtmetadata.types.basictypes.BasicBoolean;
import com.zb.kl.kldtmetadata.types.basictypes.BasicString;
import com.zb.kl.kldtmetadata.types.basictypes.IBasicType;
import com.zb.kl.kldtmetadata.types.collections.KVCollection;
import com.zb.kl.kldtmetadata.utils.DataSchemaDefinitionFactory;
import com.zb.kl.kldtmetadata.utils.DataSetInstanceFactory;
import com.zb.kl.kldtmetadata.utils.JSONUtilities;
import com.zb.kl.kldtppp.entity.dto.TSDBLlmSaveDto;
import com.zb.kl.kldtppp.tsdb.TSDBPersistence;
import com.zb.kl.kldtskeleton.digital_system.definition.DigitalSystem;
import com.zb.kl.kldtskeleton.entity.AgentState;
import com.zb.kl.kldtskeleton.entity.LocalStoreInfo;
import com.zb.kl.kldtskeleton.llm.Message;
import com.zb.kl.kldtskeleton.llm.tool.Function;
import com.zb.kl.kldtskeleton.llm.tool.Memory;
import com.zb.kl.kldtskeleton.llm.tool.QASingle;
import com.zb.kl.kldtskeleton.managers.AiToolsManager;
import com.zb.kl.kldtskeleton.managers.DigitalSystemManager;
import com.zb.kl.kldtskeleton.managers.DigitalTwinManager;
import com.zb.kl.kldtskeleton.mapper.*;
import com.zb.kl.kldtskeleton.utils.DigitalEntityReserver;
import com.zb.kl.kldtskeleton.utils.SpringContextUtil;
import com.zb.kl.kldtskeleton.utils.ThreadLocalUtil;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.json.JSONArray;
import org.json.JSONObject;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Sinks;

import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.stream.Collectors;

/**
 * @date 2025/3/18 10:35
 * @author chenghuikang
 * @version 1.0
 * @description
 **/

@Slf4j
@Getter
@Setter
@Accessors(chain = true)
@FieldDefaults(level = AccessLevel.PRIVATE)
@KLConfigurationTables(definitions = {
        @KLConfigurationTable(code = "prompt", name = "提示词", description = "提示词", hidden = false, multiRow = false, order = 0, items = {
                @KLFieldDefinition(code = "systemPrompt", name = "系统提示词", dataType = "STRING", description = "系统提示词", ordinal = 1),
                @KLFieldDefinition(code = "userPrompt", name = "用户提示词", dataType = "STRING", description = "用户提示词", ordinal = 2)
        }),
        @KLConfigurationTable(code = "datasource", name = "数据源", description = "数据源", hidden = false, multiRow = false, order = 1, items = {
                @KLFieldDefinition(code = "vllmDatasource", name = "VLLM数据源", dataType = "STRING", description = "VLLM数据源", ordinal = 1)
        }),
        @KLConfigurationTable(code = "toolList", name = "工具集合", description = "当前智能体可用的工具集合", hidden = false, multiRow = false, order = 2, items = {
                @KLFieldDefinition(code = "toolCodeArray", name = "工具编码集合", dataType = "STRING_ARRAY", description = "当前智能体可用的工具编码集合", ordinal = 1)
        })
})
@KLDigitalTwin(code = "AIAgent", name = "AIAgent", description = "通用智能体")
public class AIAgent extends DigitalTwin {
    // key: userId value: 对话记忆
    HashMap<String, Memory> memoryMap = new HashMap<>();
    // 雪花算法
    private final SnowflakeIdWorker idWorker = new SnowflakeIdWorker(1, 3);
    // openTSDB
    private static final TSDBPersistence tsdbPersistence = SpringContextUtil.getBean(TSDBPersistence.class);
    // 会话
    private static final LLMChatMapper llmChatMapper = SpringContextUtil.getBean(LLMChatMapper.class);
    // 实体
    private static final DigitalTwinEntityMapper digitalTwinEntityMapper = SpringContextUtil.getBean(DigitalTwinEntityMapper.class);
    // 实体关系表
    private static final DigitalTwinEntityRelationMapper entityRelationMapper = SpringContextUtil.getBean(DigitalTwinEntityRelationMapper.class);
    // 实体别名
    private static final DigitalTwinEntityAliasMapper aliasMapper = SpringContextUtil.getBean(DigitalTwinEntityAliasMapper.class);
    // llm配置信息
    private static final LLMConfigurationMapper llmConfigurationMapper = SpringContextUtil.getBean(LLMConfigurationMapper.class);
    // ll工具
    private static final MagicAgentUserToolsMapper magicAgentUserToolsMapper = SpringContextUtil.getBean(MagicAgentUserToolsMapper.class);
    private final AiToolsManager aiToolsManager = AiToolsManager.getInstance();
    private final ObjectMapper objectMapper = new ObjectMapper();
    private ExecutorService executorService = Executors.newSingleThreadExecutor();

    private boolean think(List<QASingle> copyQASingles, String llmCode, Message sysMessage,
                          List<Map<String, Object>> funcList, QASingle qaSingle, Sinks.Many<String> eventSink) {
        DigitalSystem<?> llmDigitalSystem = DigitalSystemManager.getInstance().getEntity(llmCode);
        if (llmDigitalSystem == null) {
            return false;
        }

        List<Message> allMessages = new ArrayList<>();
        allMessages.add(sysMessage);
        for (QASingle qa : copyQASingles) {
            List<Message> messages = qa.getMessages();
            if (messages != null && !messages.isEmpty()) {
                allMessages.addAll(BeanUtil.copyToList(messages, Message.class));
            }
        }
        allMessages.addAll(BeanUtil.copyToList(qaSingle.getMessages(), Message.class));

        LLMReq llmReq = new LLMReq();
        llmReq.setMessages(allMessages);
        llmReq.setTools(funcList);
        DataSet dataSet;
        try {
            KVCollection params = new KVCollection();
            params.setStringValue("content", JSON.toJSONString(llmReq));

            log.warn("请求大模型的数据{}", JSON.toJSONString(llmReq));
            dataSet = (DataSet) llmDigitalSystem.executeService("chatNoStreamOrigin", params);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        if (null == dataSet.getFirstRow() || dataSet.getFirstRow().isEmpty()) {
            throw StatusCodeException.error(StatusCode.E_INTERNAL_ERROR, "AIAgent思考出错");
        }
        Object value = dataSet.getFirstRow().getValue("result");
        JSONObject llmResponseJSON = JSONUtilities.readJSON(value.toString());
        log.warn("大模型返回数据{}", llmResponseJSON.toString());

        JSONObject choice = llmResponseJSON.optJSONArray("choices")
                .optJSONObject(0);
        JSONObject messageJSONObject = choice.optJSONObject("message");
        ThreadLocalUtil.setExtraInfo("finish_reason", choice.optString("finish_reason"));
        JSONArray functionsJsonArray = messageJSONObject.optJSONArray("tool_calls");
        String content = messageJSONObject.optString("content");
        if ((null == functionsJsonArray || functionsJsonArray.isEmpty()) && (null == content || content.isEmpty())) {
            log.warn("大模型返回方法调用集合为空，并且内容为空");
            return false;
        }
        eventSink.tryEmitNext("AIAgent的思考:" + content.replace("\n", "\\n"));
        if (null != functionsJsonArray && !functionsJsonArray.isEmpty()) {
            eventSink.tryEmitNext("AIAgent选择了" + functionsJsonArray.length() + "个工具，工具准备中：");

            for (Object o : functionsJsonArray) {
                JSONObject functionJson = (JSONObject) o;
                String name = functionJson.getJSONObject("function").getString("name");
                String arguments = functionJson.getJSONObject("function").getString("arguments");
                qaSingle.addMessage(new Message().setRole("assistant")
                        .setContent(content)
                        .setFunctionCall(new Function().setName(name).setArguments(arguments)));

                eventSink.tryEmitNext("*" + name);
            }
            return true;
        }
        qaSingle.addMessage(new Message().setRole("assistant").setContent(content));

        return true;
    }


    private boolean isStuck(QASingle qaSingle) {
        List<Message> messages = qaSingle.getMessages();
        List<Message> copyMessages = BeanUtil.copyToList(messages, Message.class);
        Collections.reverse(copyMessages);

        // 记忆中消息长度<2
        if (qaSingle.getMessages().size() < 2) {
            return false;
        }

        //  记忆中最后一条消息为空
        String content = qaSingle.getLastMessage().getContent();
        if (null == content || content.isEmpty()) {
            return false;
        }

        // 将消息倒排序，统计assistant类型的消息，与最后一条消息内容重复的次数
        long count = copyMessages.stream().filter(message -> "assistant".equals(message.getRole()) && content.equals(message.getContent())).count();

        return count >= 2;
    }

    @KLServiceDefinition(code = "executeTask", name = "回复用户提问", description = "回复用户提问")
    @KLServiceResult(code = "result", name = "任务执行结果", description = "任务执行结果", dataType = "STREAM")
    public Flux<String> executeTask(
            @KLServiceParameter(code = "task", name = "用户问题", description = "用户问题", dataType = "STRING", extraInfos = {"isRequired:true"}) String task,
            @KLServiceParameter(code = "userId", name = "用户id", description = "用户id", dataType = "STRING", extraInfos = {"isRequired:true"}) String userId,
            @KLServiceParameter(code = "sessionId", name = "会话id", description = "会话id", dataType = "STRING", extraInfos = {"isRequired:true"}) String sessionId) {
        log.info("执行任务:{}", task);

        // 创建一个 Sink，用于发布实时数据流
//        Sinks.Many<String> eventSink = Sinks.many().unicast().onBackpressureBuffer();
        Sinks.Many<String> eventSink = Sinks.many().multicast().onBackpressureBuffer();
        eventSink.tryEmitNext("开始处理您的任务...");

        List<QASingle> memoryList;
        List<QASingle> requestMemoryList = new ArrayList<>();
        // openTSDB 存储
        TSDBLlmSaveDto t = new TSDBLlmSaveDto();

        try {
            if (AgentState.IDLE.getCode().equals(getStatus())) {
                eventSink.tryEmitError(StatusCodeException.error(StatusCode.E_SERVICE_UNAVAILABLE, "智能体状态非空闲，请稍后再试"));
                eventSink.tryEmitComplete();
                return eventSink.asFlux();
            }

            LocalStoreInfo storeInfo = ThreadLocalUtil.getLocalStoreInfo();
            if (storeInfo == null) {
                eventSink.tryEmitError(new StatusCodeException(StatusCode.E_BAD_REQUEST, "executeTask LocalStoreInfo is null"));
                eventSink.tryEmitComplete();
                return eventSink.asFlux();
            }

            LLMConfiguration llmConfiguration = llmConfigurationMapper.getConfigurationByEntityCode(storeInfo.getEntityCode());
            if (llmConfiguration == null || StringUtils.isBlank(llmConfiguration.getSettingInfo())) {
                eventSink.tryEmitError(new StatusCodeException(StatusCode.E_BAD_REQUEST, "executeTask llmConfiguration is null"));
                eventSink.tryEmitComplete();
                return eventSink.asFlux();
            }
            DataSet settingInfo = DataSet.fromJSON(new JSONObject(llmConfiguration.getSettingInfo()));
            // 系统提示词
            IBasicType systemPrompt = settingInfo.getData().getRowValue("systemPrompt");
            // 下一步提示词
            IBasicType nextStepPrompt = settingInfo.getData().getRowValue("nextStepPrompt");
            // VLLM数据源
            IBasicType vllmDatasource = settingInfo.getData().getRowValue("vllmDatasource");
            // 工具编码集合
            IBasicType toolCodeArray = settingInfo.getData().getRowValue("toolCodeArray");

            Map<String, List<String>> toolCodesMap = new HashMap<>();
            JSONObject toolCodeArrayValue = (JSONObject) toolCodeArray.getValue();
            if (toolCodeArrayValue.has("internalTools")) {
                List<String> list = toolCodeArrayValue.getJSONArray("internalTools").toList().stream()
                        .map(Object::toString)
                        .collect(Collectors.toList());
                toolCodesMap.put("internalTools", list);
            }
            if (toolCodeArrayValue.has("customTools")) {
                List<String> list = toolCodeArrayValue.getJSONArray("customTools").toList().stream()
                        .map(Object::toString)
                        .collect(Collectors.toList());
                toolCodesMap.put("customTools", list);
            }
            /**
             * 生成大模型function call的tools定义
             */
            //List<String> toolCodes = (List<String>) toolCodeArray.getValue();
            //TODO 测试，上面toolCodes要改成下面结构，改完后再改成动太取的，测试先new HashMap
            /**
             * toolCodesMap:工具code,结构为：
             * {
             * 	"internalTools":["123", "6456"],//内置工具code集合
             * 	"customTools":["gfdsgger5435", "5435435435bfggsg"]//自定义工具code集合
             *    }
             */
            List<Map<String, Object>> toolsList = generateFunctionCallTools(toolCodesMap, userId);

            // 将用户提问保存至记忆（user）
            t.setSessionId("llmChatHistory_" + sessionId.trim());
            t.setAbilityCode(ThreadLocalUtil.getAbilityCode());
            Memory memory = memoryMap.computeIfAbsent(userId, k -> new Memory());
            // 获取缓存中的记忆
            memoryList = memory.getQASingles(sessionId, tsdbPersistence);

            final LocalStoreInfo localStoreInfo = ThreadLocalUtil.getLocalStoreInfo();
            List<QASingle> finalMemoryList = memoryList;
            executorService.submit(() -> {
                try {
                    ThreadLocalUtil.setLocalStoreInfo(localStoreInfo);
                    reAct(task, systemPrompt, nextStepPrompt, requestMemoryList, vllmDatasource, toolsList, eventSink);
                } catch (Exception e) {
                    log.error("reAct执行失败", e);
                }

                try {
                    finalMemoryList.addAll(requestMemoryList);
                    // 会话列表
                    LLMChat llmChat = llmChatMapper.getLLMChatByUserAndSessionId(userId, sessionId);
                    if (llmChat == null) {
                        llmChat = new LLMChat();
                        DateTime dateTime = DateUtil.date();
                        llmChat.setId(idWorker.nextId() + "").setUserId(userId).setSessionId(sessionId)
                                .setChatName(task.substring(0, Math.min(task.length(), 50))).setChatContent(finalMemoryList.get(finalMemoryList.size() - 1).generateSummary())
                                .setEntityCode(ThreadLocalUtil.getEntityCode())
                                .setCreateTime(dateTime).setUpdateTime(dateTime);
                        llmChatMapper.insert(llmChat);
                        log.warn("记录会话{}", JSON.toJSONString(llmChat));
                    }

                    if (null != t.getSessionId()) {
                        t.setContent(objectMapper.writeValueAsString(finalMemoryList));
                        tsdbPersistence.saveLlmChatHistory(t);
                    }
                } catch (Exception e) {
                    log.error("保存会话失败:{}", e.getMessage());
                }
            });

            return eventSink.asFlux();
        } catch (Exception e) {
            log.error("执行任务失败:{}", e.getMessage());
            eventSink.tryEmitError(StatusCodeException.error(StatusCode.E_INTERNAL_ERROR, "任务执行失败"));
            eventSink.tryEmitComplete();
            return eventSink.asFlux();
        }
    }

    private void reAct(String task, IBasicType systemPrompt, IBasicType nextStepPrompt, List<QASingle> requestMemoryList, IBasicType vllmDatasource, List<Map<String, Object>> toolsList, Sinks.Many<String> eventSink) {
        try {
            int currentStep = 0;
            QASingle qaSingle;
            setStatus(AgentState.RUNNING.getCode());
            Message systemMessage = new Message().setRole("system").setContent(systemPrompt != null ? systemPrompt.getStringValue() : "");
            Message nextStepMessage = new Message().setRole("user").setContent(nextStepPrompt != null ? nextStepPrompt.getStringValue() : "");
            while (currentStep < 20 && !Objects.equals(getStatus(), AgentState.FINISHED.getCode())) {

                currentStep++;
                eventSink.tryEmitNext(String.format("执行步骤%d/20", currentStep));
                // 组建提问
                qaSingle = new QASingle();
                if (currentStep == 1) {
                    qaSingle.addMessage(new Message().setRole("user").setContent(task));
                }

                qaSingle.addMessage(nextStepMessage);
                if (!think(requestMemoryList, vllmDatasource.getStringValue(), systemMessage, toolsList,
                        qaSingle, eventSink)) {
                    requestMemoryList.add(qaSingle);
                    eventSink.tryEmitNext("步骤执行结束-不需要执行任何工具。");
                    log.warn("think返回false");
                    break;
                }

                if (!act(qaSingle, eventSink)) {
                    requestMemoryList.add(qaSingle);
                    // 根据记忆判断规划迭代是否生成了工具调用信息
                    String content = qaSingle.getLastMessage().getContent();
                    if (content != null && !content.isEmpty()) {
                        content = content.replace("\n", "\\n");
                        eventSink.tryEmitNext(content);

                        // 构建结果
                        buildResult(content);
                    }
                    log.warn("act返回false {}", content);
                    break;
                }

                if (isStuck(qaSingle)) {
                    String stuckPrompt = "Observed duplicate responses. Consider new strategies and avoid repeating ineffective paths already attempted.\\n";
                    nextStepMessage = new Message().setRole("user").setContent(nextStepPrompt != null ? stuckPrompt + nextStepPrompt.getStringValue() : "");
                }

                if (currentStep >= 20) {
                    requestMemoryList.add(qaSingle);
                    setStatus(AgentState.IDLE.getCode());
                    currentStep = 0;
                    eventSink.tryEmitNext("最多规划20次");
                    log.warn("最多规划20次");
                    break;
                }
                // 一直提问，直到结束
                requestMemoryList.add(qaSingle);
            }
        } catch (Exception e) {
            log.error("reAct执行失败", e);
            eventSink.tryEmitError(e);
        }

        eventSink.tryEmitNext("任务处理结束。");
        Object result = ThreadLocalUtil.getExtraInfo("result");
        if (null != result) {
            eventSink.tryEmitNext(result.toString());
        }
        eventSink.tryEmitComplete();
        log.warn("任务处理结束。");
    }

    private boolean act(QASingle qaSingle, Sinks.Many<String> eventSink) throws Exception {
        // 根据记忆判断规划迭代是否生成了工具调用信息
        Function functionCall = qaSingle.getLastMessage().getFunctionCall();
        if (null == functionCall) {
            log.warn("返回function为空，返回大模型总结内容");
            return false;
        }

        // 递归遍历规划结果包含的待执行工具集合
        List<Message> messages = qaSingle.getMessages();
        List<Message> copyMessages = BeanUtil.copyToList(messages, Message.class);
        for (Message copyMessage : copyMessages) {
            if ("user".equals(copyMessage.getRole())) {
                continue;
            }

            Function function = copyMessage.getFunctionCall();
            String functionName = function.getName();
            if ("terminate".equals(functionName)) {
                log.warn("执行terminate");
                setStatus(AgentState.FINISHED.getCode());
                String content = qaSingle.getLastMessage().getContent();
                if (content != null && !content.isEmpty()) {
                    eventSink.tryEmitNext(content.replace("\n", "\\n"));
                    // 构建结果
                    buildResult(content);
                }
                String executeResult = "The interaction has been completed with status:success";
                // 工具执行结果保存到记忆中
                qaSingle.addMessage(new Message().setRole("tool")
                        .setName(functionName)
                        .setContent(executeResult));
                eventSink.tryEmitNext("*" + functionName + "执行结果：" + executeResult);
                log.warn("执行结果{}", executeResult);
                return true;
            }
            if ("stop".equals(ThreadLocalUtil.getExtraInfo("finish_reason"))) {
                log.warn("大模型建议停止，返回总结结果");
                String content = qaSingle.getLastMessage().getContent();
                if (content != null && !content.isEmpty()) {
                    eventSink.tryEmitNext(content.replace("\n", "\\n"));
                    // 构建结果
                    buildResult(content);
                }
                return true;
            }

            eventSink.tryEmitNext("*激活工具" + functionName);
            AiToolsModel aiToolEntity = aiToolsManager.getEntity("aiTools");
            ServiceDefinition serviceDefinition = aiToolEntity.getServiceDefinition(functionName);
            if (null == serviceDefinition) {
                throw StatusCodeException.error(StatusCode.E_NOT_FOUND, "*工具" + functionName + "执行失败,未找到工具定义");
            }

            Map<String, Object> params = objectMapper.readValue(function.getArguments(), new TypeReference<>() {
            });

            List<FieldDefinition> fieldDefinitions = serviceDefinition.getParameters();
            KVCollection kvCollection = new KVCollection();
            for (FieldDefinition fieldDefinition : fieldDefinitions) {
                String param = fieldDefinition.getCode();
                Object value = params.get(param);
                if (null == value) {
                    value = fieldDefinition.getDefaultValue();
                }

                if (null == value && fieldDefinition.isRequired()) {
                    throw StatusCodeException.error(StatusCode.E_NOT_FOUND, String.format("*工具%s执行失败，因为必填参数%s未填", functionName, fieldDefinition.getCode()));
                }
                kvCollection.setValue(param, value, DataType.lookup(fieldDefinition.getDataType()));
            }

            Object objectResult = aiToolEntity.executeService(functionName, kvCollection);
            if (objectResult instanceof Flux<?> flux) {
                List<String> block = Flux.from(flux).map(Object::toString).collectList().block();
                if (null == block) {
                    log.warn("返回没有值");
                    return true;
                }
                qaSingle.addMessage(new Message().setRole("tool").setName(functionName).setContent(block.toString()));
                eventSink.tryEmitNext(block.toString());
                return true;
            }
            DataSet dataSet = (DataSet) objectResult;
            KVCollection firstRow = dataSet.getFirstRow();
            if (null == firstRow || firstRow.isEmpty()) {
                log.warn("返回没有值{}", firstRow);
                return true;
            }
            String resultStr = firstRow.getStringValue(serviceDefinition.getResult().getCode());
            JSONObject jsonObject = null;
            try {
                jsonObject = JSONUtilities.readJSON(resultStr);
            } catch (Exception ignore) {
            }

            String outResult;
            if (null != jsonObject) {
                int code = jsonObject.optInt("code");
                if (code == Response.COMMON_SUCCESS) {
                    outResult = jsonObject.optString("data");
                } else {
                    outResult = jsonObject.optString("message");
                }
            } else {
                outResult = resultStr;
            }

            qaSingle.addMessage(new Message().setRole("tool").setName(functionName).setContent(resultStr));
            eventSink.tryEmitNext("*" + functionName + "执行结果：" + outResult.replace("\n", "\\n"));
            log.warn("执行结果{}", resultStr);
        }
        return true;
    }

    private static void buildResult(String content) {
        String[] split = content.split("</think>");
        log.warn("构建最后结果{}", content);
        if (split.length > 1) {
            String replaced = split[1].replace("\n", "\\n");
            String result = new StringBuilder()
                    .append("<result>")
                    .append(replaced)
                    .append("</result>")
                    .toString();
            ThreadLocalUtil.setExtraInfo("result", result);
        }
    }

    /**
     * 生成大模型function call的tools定义
     * @param userId
     * @return
     */
    private List<Map<String, Object>> generateFunctionCallTools(Map<String, List<String>> toolCodesMap, String userId) {
        //所有工具定义,包括自定义和内置的
        List<Map<String, Object>> toolsList = new ArrayList<>();

        Map<String, Map<String, Object>> internalToolsDefineMap = AiToolsManager.aiToolDefinitions;
        //===================1.组装内置工具的tools定义==========================
        boolean terminalFlag = false;

        if (CollUtil.isNotEmpty(toolCodesMap) && toolCodesMap.containsKey("internalTools")) {
            List<String> internalToolsCodes = toolCodesMap.get("internalTools");
            for (String toolCode : internalToolsCodes) {
                if (internalToolsDefineMap.containsKey(toolCode)) {
                    if (internalToolsCodes.contains("terminate")){
                        terminalFlag = true;
                    }
                    toolsList.add(internalToolsDefineMap.get(toolCode));
                }
            }
        }

        //=========================2.组装自定义工具的tools定义===========================
        if (CollUtil.isNotEmpty(toolCodesMap) && toolCodesMap.containsKey("customTools")) {
            List<String> customToolsCode = toolCodesMap.get("customTools");
            if (CollUtil.isNotEmpty(customToolsCode)) {
                //查询工具信息,组装大模型tools中内容
                List<MagicAgentUserTools> magicAgentUserToolsList = magicAgentUserToolsMapper.selectByToolCodesAndUserId(customToolsCode, userId);
                for (MagicAgentUserTools magicAgentUserTools : magicAgentUserToolsList) {
                    String toolCode = magicAgentUserTools.getToolCode();
                    String toolId = magicAgentUserTools.getToolId();
                    String toolName = magicAgentUserTools.getToolName();
                    String toolDescription = magicAgentUserTools.getToolDesc();

                    Map<String, Object> toolDefinition = new HashMap<>();
                    Map<String, Object> function = new HashMap<>();
                    Map<String, Object> parameters = new HashMap<>();
                    Map<String, Object> properties = new HashMap<>();
                    //toolId给默认值
                    properties.put("toolId", Map.of("type", "string", "description", "工具id", "default", toolId));
                    parameters.put("properties", properties);
                    parameters.put("required", List.of("toolId"));

                    function.put("name", "magicAgentTool");
                    //function.put("toolId", toolId);
                    function.put("description", toolDescription);
                    function.put("parameters", parameters);

                    toolDefinition.put("type", "function");
                    toolDefinition.put("function", function);

                    toolsList.add(toolDefinition);
                }
            }
        }

        //terminate终止任务工具所有场景下都要加上
        if (!terminalFlag){
            toolsList.add(internalToolsDefineMap.get("terminate"));
        }

        return toolsList;
    }

    private KVCollection buildResult(final boolean status, final String msg) {
        final KVCollection result = new KVCollection();
        result.put("status", new BasicBoolean(status));
        result.put("message", new BasicString(msg));
        return result;
    }


    @KLServiceDefinition(code = "addOrganizationEntity", name = "添加组织实体", description = "添加组织实体")
    @KLServiceResult(code = "result", name = "添加组织实体操作结果", description = "添加组织实体操作结果", dataType = "DataSet")
    public DataSet addOrganizationEntity(
            @KLServiceParameter(code = "entityName", name = "实体名称", description = "实体名称", dataType = "STRING") String entityName,
            @KLServiceParameter(code = "entityCode", name = "实体编码", description = "实体编码", dataType = "STRING") String entityCode,
            @KLServiceParameter(code = "twinCode", name = "孪生体code", description = "孪生体code", dataType = "STRING") String twinCode,
            @KLServiceParameter(code = "twinName", name = "孪生体名称", description = "孪生体名称", dataType = "STRING") String twinName,
            @KLServiceParameter(code = "organizationId", name = "上级组织id", description = "上级组织id", dataType = "STRING") String organizationId,
            @KLServiceParameter(code = "description", name = "描述", description = "描述", dataType = "STRING") String description,
            @KLServiceParameter(code = "abilityCode", name = "能力code", description = "能力code", dataType = "STRING") String abilityCode,
            @KLServiceParameter(code = "entityType", name = "实体类型 1-组织实体;2-孪生体实体", description = "实体类型 1-组织实体;2-元素实体;3-管理中心实体;4-融合实体;", dataType = "INT") Integer entityType,
            @KLServiceParameter(code = "relationCode", name = "关系code", description = "关系code", dataType = "STRING") String relationCode,
            @KLServiceParameter(code = "relationName", name = "关系名称", description = "关系名称", dataType = "STRING") String relationName,
            @KLServiceParameter(code = "primaryEntityCode", name = "主实体code", description = "主实体code", dataType = "STRING", extraInfos = {"isRequired:false"}) String primaryEntityCode,
            @KLServiceParameter(code = "secondaryEntityCode", name = "副实体code", description = "副实体code", dataType = "STRING", extraInfos = {"isRequired:false"}) String secondaryEntityCode,
            @KLServiceParameter(code = "settingInfo", name = "LLM设置信息", description = "LLM设置信息", dataType = "DataSet") DataSet settingInfo,
            @KLServiceParameter(code = "userId", name = "用户id", description = "用户id", dataType = "STRING") String userId,
            @KLServiceParameter(code = "userName", name = "用户名称", description = "用户名称", dataType = "STRING") String userName) throws Exception {
        if (StringUtils.isEmpty(entityName)) {
            throw new RuntimeException("addOrganizationEntity entityName 参数不能为null");
        }
        if (StringUtils.isEmpty(entityCode)) {
            throw new RuntimeException("addOrganizationEntity entityCode 参数不能为null");
        }
        if (StringUtils.isEmpty(twinCode)) {
            throw new RuntimeException("addOrganizationEntity twinCode 参数不能为null");
        }
        final DataSet dataSet = DataSetInstanceFactory.createDataSetFromDataSchema(DataSchemaDefinitionFactory.CHECK_SCRIPT_RESULT);
        if (digitalTwinEntityMapper.countByCode(entityCode) > 0) {
            dataSet.addRow(buildResult(false, "entityCode = " + entityCode + " 已存在"));
            return dataSet;
        }

        String id = idWorker.nextId() + "";
        try {
            if (StrUtil.isNotEmpty(organizationId)) {
                DigitalTwinEntity organizationEntity = digitalTwinEntityMapper.getById(organizationId);
                if (organizationEntity == null) {
                    organizationEntity = digitalTwinEntityMapper.queryEntityByCode(organizationId);
                    if (organizationEntity != null) {
                        organizationId = organizationEntity.getId();
                    }
                }
            }

            // 初始化实体属性值，并持久化实体对象
            this.addTwinEntity(entityCode, description, null, entityName, organizationId, abilityCode, entityType, relationCode, relationName, id, twinName, 2,
                    primaryEntityCode, secondaryEntityCode, userId, userName);

            if (settingInfo != null && settingInfo.getLength() > 0) {
                DateTime dateTime = DateUtil.date();
                LLMConfiguration llmConfiguration = new LLMConfiguration().setId(idWorker.nextId() + "").setEntityId(id).setEntityCode(entityCode).setSettingInfo(settingInfo.toString()).setCreateTime(dateTime).setUpdateTime(dateTime);
                llmConfigurationMapper.insert(llmConfiguration);
            }

            if ((entityType == 2 || entityType == 4) && StrUtil.isNotEmpty(relationCode)) {
                // 元素实体 需要设置与组织孪生体关系
                DigitalTwin organizedDigitalTwin = DigitalTwinManager.getInstance().getEntity(Constant.ORGANIZATION);
                DigitalTwinEntity organizedEntity = digitalTwinEntityMapper.getById(organizationId);
                if (organizedDigitalTwin != null && organizedEntity != null) {
                    LocalStoreInfo newStoreInfo = LocalStoreInfo.builder()
                            .abilityCode(abilityCode)
                            .twinCode(Constant.ORGANIZATION)
                            .entityCode(organizedEntity.getEntityCode())
                            .entityDataId(organizedEntity.getEntityCode())
                            .build();
                    try (DigitalEntityReserver ignored = new DigitalEntityReserver(newStoreInfo)) {
                        // 设置当前孪生体实体关联孪生体实体code
                        organizedDigitalTwin.setRelationEntityCode(relationCode, twinCode, entityCode);
                    }
                }
            }
        } catch (Exception e) {
            log.error("addOrganizationEntity 添加组织孪生体程序异常", e);
            throw new RuntimeException("addOrganizationEntity 添加组织孪生体程序异常", e);
        }
        dataSet.addRow(buildResult(true, id));
        return dataSet;
    }

    /**
     *
     * @param id 实体id
     * @param list 实体关系列表
     * @param idList 某一节点下的所有子节点id
     */
    public void buildChileTreeByRelation(String id, List<DigitalTwinEntityRelation> list, Set<String> idList) {
        for (DigitalTwinEntityRelation entity : list) {
            if (CharSequenceUtil.isEmpty(entity.getOrganizationId())) {
                continue;
            }
            if (entity.getOrganizationId().equals(id)) {
                idList.add(entity.getEntityId());
                buildChileTreeByRelation(entity.getEntityId(), list, idList);
            }
        }
    }

    @KLServiceDefinition(code = "updateOrganizationEntity", name = "编辑组织实体", description = "添加组织实体")
    @KLServiceResult(code = "result", name = "编辑组织实体操作结果", description = "编辑组织实体操作结果", dataType = "DataSet")
    public DataSet updateOrganizationEntity(
            @KLServiceParameter(code = "entityId", name = "实体id", description = "实体id", dataType = "STRING") String entityId,
            @KLServiceParameter(code = "entityName", name = "实体名称", description = "实体名称", dataType = "STRING") String entityName,
            @KLServiceParameter(code = "entityCode", name = "实体编码", description = "实体编码", dataType = "STRING") String entityCode,
            @KLServiceParameter(code = "organizationId", name = "上级组织", description = "上级组织", dataType = "STRING") String organizationId,
            @KLServiceParameter(code = "description", name = "描述", description = "描述", dataType = "STRING") String description,
            @KLServiceParameter(code = "relationCode", name = "关系code", description = "关系code", dataType = "STRING") String relationCode,
            @KLServiceParameter(code = "relationName", name = "关系名称", description = "关系名称", dataType = "STRING") String relationName,
            @KLServiceParameter(code = "settingInfo", name = "LLM设置信息", description = "LLM设置信息", dataType = "DataSet") DataSet settingInfo) throws Exception {

        final DataSet dataSet = DataSetInstanceFactory.createDataSetFromDataSchema(DataSchemaDefinitionFactory.CHECK_SCRIPT_RESULT);

        if (StringUtils.isEmpty(entityId)) {
            throw new RuntimeException("addOrganizationEntity entityId 参数不能为null");
        }
        DigitalTwinEntity entity = digitalTwinEntityMapper.getById(entityId);

        if (!entity.getEntityCode().equals(entityCode)) {
            if (digitalTwinEntityMapper.countByCode(entityCode) > 0) {
                dataSet.addRow(buildResult(false, "entityCode = " + entityCode + " 已存在"));
                return dataSet;
            }
        }
        // 如果是组织实体，并且修改了上级组织，则判断是否是当前组织的子节点
        if (entity.getEntityType() == 1 && !entity.getOrganizationId().equals(organizationId)) {
            List<DigitalTwinEntityRelation> list = entityRelationMapper.getTwinEntityByEntityType(entity.getAbilityCode(), 1, null);
            // 获取organizationId节点下所有子节点
            Set<String> idSet = new HashSet<>();
            buildChileTreeByRelation(entity.getOrganizationId(), list, idSet);
            if (idSet.contains(organizationId)) {
                dataSet.addRow(buildResult(false, "不能选择当前组织的下级组织"));
                return dataSet;
            }
        }

        String preAbilityCode = entity.getAbilityCode();
        String preEntityCode = entity.getEntityCode();

        entity.setEntityCode(entityCode);
        entity.setEntityName(entityName);
        entity.setUpdateTime(DateUtil.date());
        entity.setDescription(description);
        entity.setOrganizationId(organizationId);
        entity.setRelationCode(relationCode);
        entity.setRelationName(relationName);
        digitalTwinEntityMapper.update(entity);

        if (settingInfo != null && settingInfo.getLength() > 0) {
            DateTime dateTime = DateUtil.date();
            LLMConfiguration llmConfiguration = llmConfigurationMapper.getConfigurationByEntityId(entityId);
            llmConfiguration.setSettingInfo(settingInfo.toString());
            llmConfiguration.setUpdateTime(dateTime);
            llmConfigurationMapper.updateById(llmConfiguration);
        }

        // 更新关联表中的数据
        long entityCodeCount = entityRelationMapper.countByEntityCode(entityCode);
        if (entityCodeCount > 0) {
            if (StrUtil.isEmpty(organizationId)) {
                DigitalTwinEntityRelation entityRelation = new DigitalTwinEntityRelation();
                entityRelation.setEntityId(entity.getId()).setEntityCode(entityCode).setEntityName(entityName).setEntityCodeWhere(preEntityCode);
                entityRelationMapper.updateByCode(entityRelation);
            } else if (entity.getEntityType() != 3) {
                // 删除原有关联数据
                DateTime dateTime = DateUtil.date();
                entityRelationMapper.deleteByEntityAbilityCode(preEntityCode, preAbilityCode);
                String[] organizationIds = organizationId.split(",");
                for (String id : organizationIds) {
                    DigitalTwinEntityRelation entityRelation = new DigitalTwinEntityRelation();
                    entityRelation.setId(idWorker.nextId() + "")
                            .setEntityId(entityId)
                            .setEntityCode(entityCode)
                            .setEntityName(entityName)
                            .setEntityType(entity.getEntityType())
                            .setTwinCode(entity.getTwinCode())
                            .setTwinId(entity.getTwinId())
                            .setTwinName(entity.getTwinName())
                            .setManageCenterFlag(0)
                            .setAbilityCode(preAbilityCode)
                            .setRelationCode(relationCode)
                            .setRelationName(relationName)
                            .setOrganizationId(id)
                            .setCreateTime(dateTime)
                            .setUpdateTime(dateTime);
                    entityRelationMapper.save(entityRelation);
                }
            }
        }

        List<DigitalTwinEntityAlias> aliasList = aliasMapper.getEntityAliasList(entityId);
        if (CollUtil.isNotEmpty(aliasList)) {
            aliasMapper.updateEntityName(entityName, entityId);
        }
        dataSet.addRow(buildResult(true, "修改成功！！"));
        return dataSet;
    }

    @Setter
    @Getter
    static class LLMReq {
        private String model = "QwQ-32B";
        private List<Message> messages = new ArrayList<>();
        private List<Map<String, Object>> tools = new ArrayList<>();
    }
}
