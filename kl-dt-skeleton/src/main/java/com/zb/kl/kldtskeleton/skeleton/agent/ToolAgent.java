package com.zb.kl.kldtskeleton.skeleton.agent;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.zb.kl.kldtcommons.common.exceptions.StatusCode;
import com.zb.kl.kldtcommons.common.exceptions.StatusCodeException;
import com.zb.kl.kldtcommons.entity.LLMConfiguration;
import com.zb.kl.kldtcommons.entity.MagicAgentUserTools;
import com.zb.kl.kldtcommons.entity.dto.aitools.ToolResult;
import com.zb.kl.kldtmetadata.metadata.FieldDefinition;
import com.zb.kl.kldtmetadata.metadata.ServiceDefinition;
import com.zb.kl.kldtmetadata.metadata.annotations.*;
import com.zb.kl.kldtmetadata.types.DataSet;
import com.zb.kl.kldtmetadata.types.DataType;
import com.zb.kl.kldtmetadata.types.basictypes.BasicJSON;
import com.zb.kl.kldtmetadata.types.basictypes.IBasicType;
import com.zb.kl.kldtmetadata.types.collections.KVCollection;
import com.zb.kl.kldtmetadata.utils.JSONUtilities;
import com.zb.kl.kldtskeleton.digital_system.definition.DigitalSystem;
import com.zb.kl.kldtskeleton.entity.AgentState;
import com.zb.kl.kldtskeleton.entity.LocalStoreInfo;
import com.zb.kl.kldtskeleton.llm.Message;
import com.zb.kl.kldtskeleton.llm.tool.Function;
import com.zb.kl.kldtskeleton.llm.tool.Memory;
import com.zb.kl.kldtskeleton.llm.tool.QASingle;
import com.zb.kl.kldtskeleton.llm.tool.ToolCall;
import com.zb.kl.kldtskeleton.managers.AiToolsManager;
import com.zb.kl.kldtskeleton.managers.DigitalSystemManager;
import com.zb.kl.kldtskeleton.mapper.MagicAgentUserToolsMapper;
import com.zb.kl.kldtskeleton.service.IReActAbleAgent;
import com.zb.kl.kldtskeleton.skeleton.AiToolsModel;
import com.zb.kl.kldtskeleton.utils.SpringContextUtil;
import com.zb.kl.kldtskeleton.utils.ThreadLocalUtil;
import lombok.AccessLevel;
import lombok.experimental.Accessors;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.json.JSONArray;
import org.json.JSONObject;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Sinks;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 工具智能体
 */
@Slf4j
@Accessors(chain = true)
@FieldDefaults(level = AccessLevel.PRIVATE)
@KLConfigurationTables(definitions = {
        @KLConfigurationTable(code = "prompt", name = "提示词", description = "提示词", hidden = false, multiRow = false, order = 0, items = {
                @KLFieldDefinition(code = "systemPrompt", name = "系统提示词", dataType = "STRING", description = "系统提示词", ordinal = 1),
                @KLFieldDefinition(code = "userPrompt", name = "用户提示词", dataType = "STRING", description = "用户提示词", ordinal = 2)
        }),
        @KLConfigurationTable(code = "datasource", name = "大模型", description = "大模型", hidden = false, multiRow = false, order = 1, items = {
                @KLFieldDefinition(code = "vllmDatasource", name = "VLLM数据源", dataType = "STRING", description = "VLLM数据源", ordinal = 1)
        }),
        @KLConfigurationTable(code = "toolList", name = "工具集合", description = "当前智能体可用的工具集合", hidden = false, multiRow = false, order = 2, items = {
                @KLFieldDefinition(code = "toolCodeArray", name = "工具编码集合", dataType = "STRING_ARRAY", description = "当前智能体可用的工具编码集合", ordinal = 1)
        })
})
@KLDigitalTwin(code = "ToolAgent", name = "ToolAgent", description = "工具智能体")
public class ToolAgent extends AiAgent implements IReActAbleAgent {

    private String name = "toolcall";
    private String description = "an agent that can execute tool calls";
    private String system_prompt;
    //private ToolCollection available_tools; // 默认添加CreateChatCompletion和Terminate
    private String tool_choices = "auto"; // 可选值为：none、auto、required
    private List<String> special_tool_names; // 默认["Terminate"]
    private List<ToolCall> tool_calls;
    private int max_steps = 30; // 默认 30
    private int current_step; // 默认 0
    private static final int MAX_STEPS = 30;// 默认 30
    private static final String STEP_FORMAT = "执行步骤 %d/%d\\n";
    private static final String STUCK_PROMPT = "Observed duplicate responses. Consider new strategies and avoid repeating ineffective paths already attempted.\\n";
    private final AiToolsManager aiToolsManager = AiToolsManager.getInstance();

    @KLServiceDefinition(code = "cancelTask", name = "取消任务", description = "取消任务")
    @KLServiceResult(code = "result", name = "任务执行结果", description = "任务执行结果", dataType = "STREAM")
    public void cancelTask(
            @KLServiceParameter(code = "task", name = "用户问题", description = "用户问题", dataType = "STRING", extraInfos = {"isRequired:true"}) String task,
            @KLServiceParameter(code = "userId", name = "用户id", description = "用户id", dataType = "STRING", extraInfos = {"isRequired:true"}) String userId,
            @KLServiceParameter(code = "sessionId", name = "会话id", description = "会话id", dataType = "STRING", extraInfos = {"isRequired:true"}) String sessionId) {
        log.info("取消任务:{} {} {}", task, userId, sessionId);

        String treadId = super.sessioThreadMap.get(sessionId);
        if (null != treadId) {
            super.threadCancelMap.put(treadId, true);
        }
        super.setAgentState(AgentState.IDLE);
    }

    @KLServiceDefinition(code = "executeTask", name = "流式回复用户提问", description = "流式回复用户提问")
    @KLServiceResult(code = "result", name = "任务执行结果", description = "任务执行结果", dataType = "STREAM")
    public Flux<String> executeTask(
            @KLServiceParameter(code = "task", name = "用户问题", description = "用户问题", dataType = "STRING", extraInfos = {"isRequired:true"}) String task,
            @KLServiceParameter(code = "userId", name = "用户id", description = "用户id", dataType = "STRING", extraInfos = {"isRequired:true"}) String userId,
            @KLServiceParameter(code = "sessionId", name = "会话id", description = "会话id", dataType = "STRING", extraInfos = {"isRequired:true"}) String sessionId) {
        log.info("执行任务:{}", task);

        // 创建一个 Sink，用于发布实时数据流
        Sinks.Many<String> eventSink = Sinks.many().multicast().onBackpressureBuffer();
        try {
            if (null != getAgentState() && !AgentState.IDLE.equals(getAgentState())) {
                eventSink.tryEmitNext("智能体状态非空闲，请稍后再试\\n");
                eventSink.tryEmitComplete();
                return eventSink.asFlux();
            }

            LocalStoreInfo storeInfo = ThreadLocalUtil.getLocalStoreInfo();
            if (storeInfo == null) {
                interruptExecutionReturn(eventSink, "executeTask LocalStoreInfo is null\\n", sessionId);
                return eventSink.asFlux();
            }

            LLMConfiguration llmConfiguration = llmConfigurationMapper.getConfigurationByEntityCode(storeInfo.getEntityCode());
            if (llmConfiguration == null || StringUtils.isBlank(llmConfiguration.getSettingInfo())) {
                interruptExecutionReturn(eventSink, "executeTask llmConfiguration is null\\n", sessionId);
                return eventSink.asFlux();
            }
            DataSet settingInfo = DataSet.fromJSON(new JSONObject(llmConfiguration.getSettingInfo()));
            /*
             * 生成大模型function call的tools定义
             *
             * toolCodesMap:工具code,结构为：
             * {
             * 	"internalTools":["123", "6456"],//内置工具code集合
             * 	"customTools":["gfdsgger5435", "5435435435bfggsg"]//自定义工具code集合
             *    }
             */
            List<Map<String, Object>> toolsList = generateFunctionCallTools(settingInfo, userId);

            // 获取缓存中的记忆
            Memory memory = memoryMap.computeIfAbsent(userId, k -> new Memory());
            List<QASingle> finalMemoryList = memory.getQASingles(sessionId, tsdbPersistence);
            eventSink.tryEmitNext("开始处理您的任务...\\n");
            final LocalStoreInfo localStoreInfo = ThreadLocalUtil.getLocalStoreInfo();
            executorService.execute(() -> {
                this.sessioThreadMap.put(sessionId, String.valueOf(Thread.currentThread().getId()));
                List<QASingle> requestMemoryList = new ArrayList<>();
                try {
                    ThreadLocalUtil.setLocalStoreInfo(localStoreInfo);
                    reAct(task, settingInfo, requestMemoryList, toolsList, eventSink, sessionId);
                } catch (Exception e) {
                    log.error("reAct出错", e);
                    interruptExecutionReturn(eventSink, "reAct出错\\n", sessionId);
                }

                try {
                    finalMemoryList.addAll(requestMemoryList);
                    saveSession(task, userId, sessionId, finalMemoryList);
                } catch (Exception e) {
                    log.error("保存会话失败", e);
                }
            });

            return eventSink.asFlux();
        } catch (Exception e) {
            log.error("组装工具信息、记忆信息失败", e);
            interruptExecutionReturn(eventSink, "组装工具信息、记忆信息失败\\n", sessionId);
            return eventSink.asFlux();
        }
    }

    private void reAct(String task, DataSet settingInfo, List<QASingle> requestMemoryList,
                       List<Map<String, Object>> toolsList, Sinks.Many<String> eventSink, String sessionId) {
        int currentStep = 0;
        QASingle qaSingle;
        setAgentState(AgentState.RUNNING);
        Message nextStepPrompt = createMessage("user", settingInfo, "nextStepPrompt");
        try {
            while (currentStep < MAX_STEPS && !AgentState.FINISHED.equals(getAgentState()) && !super.threadCancelMap.getOrDefault(String.valueOf(Thread.currentThread().getId()), false)) {
                qaSingle = new QASingle();
                try {
                    handleStep(currentStep++, eventSink, qaSingle, task, toolsList, requestMemoryList, settingInfo, nextStepPrompt, sessionId);
                } catch (Exception e) {
                    log.error("Step execution failed", e);
                    if (null != eventSink) {
                        eventSink.tryEmitNext("步骤执行异常: " + e.getMessage());
                        break;
                    }
                    throw StatusCodeException.error(StatusCode.E_INTERNAL_ERROR, "Step execution failed");
                }

                if (shouldTerminate(qaSingle, requestMemoryList)) {
                    requestMemoryList.add(qaSingle);
                    break;
                }
                Message message = updateNextStepMessage(qaSingle, nextStepPrompt.getContent());
                if (message != null) {
                    nextStepPrompt = message;
                }
                requestMemoryList.add(qaSingle);
            }
        } finally {
            handleCompletion(eventSink, currentStep, sessionId);
        }
    }

    private void handleStep(int step, Sinks.Many<String> sink, QASingle qa, String task, List<Map<String, Object>> toolsList,
                            List<QASingle> requestMemoryList, DataSet settingInfo, Message nextStepPrompt, String sessionId) throws Exception {
        // 系统提示词
        Message systemMessage = createMessage("system", settingInfo, "systemPrompt");
        // VLLM数据源
        IBasicType vllmDatasource = settingInfo.getData().getRowValue("vllmDatasource");
        if (null != sink) sink.tryEmitNext(String.format(STEP_FORMAT, step + 1, MAX_STEPS));

        if (step == 0) {
            qa.addMessage(new Message().setRole("user").setContent(task));
        }
        qa.addMessage(nextStepPrompt);

        if (!think(requestMemoryList, vllmDatasource.getStringValue(), systemMessage, toolsList, qa, sink)) {
            log.warn("think返回false，模型未返回需要调用的工具");
            if (null != sink) sink.tryEmitNext("步骤执行结束-不需要执行任何工具。\\n");
            return;
        }

        if (!act(qa, sink)) {
            buildAndReturn(qa, sink);
            log.warn("act返回false {}", qa.getLastMessage().getContent());
        }
    }

    private Message updateNextStepMessage(QASingle qa, String nextStepPrompt) {
        if (isStuck(qa)) {
            return new Message().setRole("user").setContent(STUCK_PROMPT + nextStepPrompt);
        }
        return null;
    }

    private void handleCompletion(Sinks.Many<String> sink, int steps, String sessionId) {
        if (steps >= MAX_STEPS) {
            if (null != sink) sink.tryEmitNext("最多规划" + MAX_STEPS + "次\\n");
            log.warn("达到最大规划次数");
        }

        if (null != sink) {
            String threadId = String.valueOf(Thread.currentThread().getId());
            if (super.threadCancelMap.getOrDefault(threadId, false)) {
                sink.tryEmitNext("任务已取消。\\n");
                super.threadCancelMap.remove(threadId);
            } else {
                sink.tryEmitNext("任务处理结束。\\n");
            }
        }

        setAgentState(AgentState.IDLE);
        super.sessioThreadMap.remove(sessionId);
        if (null != sink) sink.tryEmitComplete();
    }

    private boolean shouldTerminate(QASingle qa, List<QASingle> requestMemoryList) {
        return requestMemoryList.contains(qa) || AgentState.FINISHED.equals(getAgentState());
    }

    @KLServiceDefinition(code = "executeTaskBlock", name = "阻塞回复用户提问", description = "阻塞回复用户提问")
    @KLServiceResult(code = "result", name = "任务执行结果", description = "任务执行结果", dataType = "STRING")
    public String executeTaskBlock(
            @KLServiceParameter(code = "task", name = "用户问题", description = "用户问题", dataType = "STRING", extraInfos = {"isRequired:true"}) String task,
            @KLServiceParameter(code = "userId", name = "用户id", description = "用户id", dataType = "STRING", extraInfos = {"isRequired:true"}) String userId,
            @KLServiceParameter(code = "sessionId", name = "会话id", description = "会话id", dataType = "STRING", extraInfos = {"isRequired:true"}) String sessionId)  {
        log.info("执行任务:{}", task);

        if (null != getAgentState() && !AgentState.IDLE.equals(getAgentState())) {
            log.error("智能体状态非空闲，请稍后再试");
            return null;
        }

        LocalStoreInfo storeInfo = ThreadLocalUtil.getLocalStoreInfo();
        if (storeInfo == null) {
            log.error("线程工具中未存储实体信息，请检查程序");
            return null;
        }

        LLMConfiguration llmConfiguration = llmConfigurationMapper.getConfigurationByEntityCode(storeInfo.getEntityCode());
        if (llmConfiguration == null || StringUtils.isBlank(llmConfiguration.getSettingInfo())) {
            log.error("实体[entityCode={}]配置表信息为空，请检查程序", ThreadLocalUtil.getEntityCode());
            return null;
        }

        // 获取缓存中的记忆
        Memory memory = memoryMap.computeIfAbsent(userId, k -> new Memory());
        List<QASingle> finalMemoryList = memory.getQASingles(sessionId, tsdbPersistence);
        List<QASingle> requestMemoryList = new ArrayList<>();
        try {
            DataSet settingInfo = DataSet.fromJSON(new JSONObject(llmConfiguration.getSettingInfo()));

            List<Map<String, Object>> toolsList = generateFunctionCallTools(settingInfo, userId);
            this.sessioThreadMap.put(sessionId, String.valueOf(Thread.currentThread().getId()));
            reAct(task, settingInfo, requestMemoryList, toolsList, null, sessionId);
        } catch (Exception e) {
            log.error("reAct出错", e);
            this.sessioThreadMap.remove(sessionId);
            return null;
        }

        try {
            finalMemoryList.addAll(requestMemoryList);
            saveSession(task, userId, sessionId, finalMemoryList);
        } catch (Exception e) {
            log.error("保存会话失败", e);
        }

        String result;
        if (null != ThreadLocalUtil.getExtraInfo("result")) {
            result = (String) ThreadLocalUtil.getExtraInfo("result");
        } else {
            result = "execute successful!";
        }

        log.info("任务执行结束[result={}]", result);
        this.sessioThreadMap.remove(sessionId);
        return result;
    }

    private List<Map<String, Object>> generateFunctionCallTools(DataSet settingInfo, String userId) {
        // 工具编码集合
        IBasicType toolCodeArray = settingInfo.getData().getRowValue("toolCodeArray");
        JSONObject toolCodeArrayValue = (JSONObject) toolCodeArray.getValue();
        Map<String, List<String>> toolCodesMap = new HashMap<>();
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

        //所有工具定义,包括自定义和内置的
        List<Map<String, Object>> toolsList = new ArrayList<>();

        Map<String, Map<String, Object>> internalToolsDefineMap = AiToolsManager.aiToolDefinitions;
        //===================1.组装内置工具的tools定义==========================
        boolean terminalFlag = false;

        if (CollUtil.isNotEmpty(toolCodesMap) && toolCodesMap.containsKey("internalTools")) {
            List<String> internalToolsCodes = toolCodesMap.get("internalTools");
            for (String toolCode : internalToolsCodes) {
                if (internalToolsDefineMap.containsKey(toolCode)) {
                    if (internalToolsCodes.contains("terminate")) {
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
                List<MagicAgentUserTools> magicAgentUserToolsList = SpringContextUtil.getBean(MagicAgentUserToolsMapper.class).selectByToolCodesAndUserId(customToolsCode, userId);
                for (MagicAgentUserTools magicAgentUserTools : magicAgentUserToolsList) {
                    String toolCode = magicAgentUserTools.getToolCode();
                    String toolId = magicAgentUserTools.getToolId();
                    String toolName = magicAgentUserTools.getToolName();
                    String toolDescription = magicAgentUserTools.getToolDesc();
                    //工具参数:
                    String toolParms = magicAgentUserTools.getToolParms();

                    Map<String, Object> toolDefinition = new HashMap<>();
                    Map<String, Object> function = new HashMap<>();
                    Map<String, Object> parameters = new HashMap<>();
                    Map<String, Object> properties = new HashMap<>();
                    //入参:toolId
                    properties.put("toolId", Map.of("type", "string", "description", "工具id", "default", toolId));
                    //必须的参数
                    parameters.put("required", List.of("toolId"));

                    //录制的参数:[{\"par\":\"click\",\"val\":\"kl-dt-models\",\"dsc\":\"点击事件\"},{\"par\":\"input\",\"val\":\"select * from m_dict\",\"dsc\":\"输入SQL\"}]
                    if (StrUtil.isNotEmpty(toolParms)) {
                        try {
                            List<Map<String, String>> toolParmsList = JSON.parseObject(toolParms, List.class);
                            for (Map<String, String> toolParmsMap : toolParmsList) {
                                properties.put(toolParmsMap.get("par"), Map.of("type", "string", "description", toolParmsMap.get("dsc")));
                            }
                        } catch (Exception e) {
                            log.error("generateFunctionCallTools解析自定义工具参数异常", e);
                        }
                        //有参数时使用带参数的工具
                        function.put("name", "magicAgentToolEnhanced");
                    } else {
                        function.put("name", "magicAgentTool");
                    }

                    parameters.put("properties", properties);

                    function.put("description", toolDescription);
                    function.put("parameters", parameters);

                    toolDefinition.put("type", "function");
                    toolDefinition.put("function", function);

                    toolsList.add(toolDefinition);
                }
            }
        }

        //terminate终止任务工具所有场景下都要加上
        if (!terminalFlag) {
            toolsList.add(internalToolsDefineMap.get("terminate"));
        }

        return toolsList;
    }

    /**
     * 规划
     * @return
     */
    @Override
    public boolean think(List<QASingle> copyQASingles, String llmCode, Message sysMessage, List<Map<String, Object>> funcList,
                          QASingle qaSingle, Sinks.Many<String> eventSink) {
        DigitalSystem<?> llmDigitalSystem = DigitalSystemManager.getInstance().getEntity(llmCode);
        if (llmDigitalSystem == null) {
            log.error("数据源实例[id={}]不存在", llmCode);
            throw StatusCodeException.error(StatusCode.E_NOT_FOUND, String.format("数据源实例[id=%s]不存在", llmCode));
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
        DataSet dataSet;
        try {
            KVCollection params = new KVCollection();
            params.setStringValue("content", JSON.toJSONString(allMessages));
            params.setStringValue("tools", JSON.toJSONString(funcList));

            if (super.threadCancelMap.getOrDefault(String.valueOf(Thread.currentThread().getId()), false)) {
                log.info("任务已取消");
                return true;
            }
            log.info("请求大模型的数据{}", JSON.toJSONString(params));
            dataSet = (DataSet) llmDigitalSystem.executeService("chatNoStreamOrigin", params);
            if (super.threadCancelMap.getOrDefault(String.valueOf(Thread.currentThread().getId()), false)) {
                log.info("任务已取消");
                return true;
            }

            if (dataSet == null) {
                throw new IllegalStateException("大模型返回数据集为空");
            }
        } catch (Exception e) {
            log.error("请求大模型错误", e);
            throw StatusCodeException.error(StatusCode.E_SERVICE_UNAVAILABLE, "请求大模型错误", e);
        }

        if (null == dataSet.getFirstRow() || dataSet.getFirstRow().isEmpty()) {
            log.error("AIAgent思考出错，大模型返回数据为空\\n");
            throw StatusCodeException.error(StatusCode.E_INTERNAL_ERROR, "AIAgent思考出错，大模型返回数据为空");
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
        ThreadLocalUtil.setExtraInfo("finish_reason", choice.optString("finish_reason"));
        JSONArray functionsJsonArray = messageJSONObject.optJSONArray("tool_calls");
        String content = messageJSONObject.optString("content");

        // 优化判断逻辑顺序
        boolean hasFunctions = functionsJsonArray != null && !functionsJsonArray.isEmpty();
        boolean hasContent = content != null && !content.isEmpty();

        if (!hasFunctions && !hasContent) {
            log.warn("大模型返回方法调用集合为空，并且内容为空，没有需要调用的工具");
            return false;
        }

        if (hasContent) {
            // think下去掉一个换行符
            String aiThink = content.replace("\n</think>\n\n", "\n</think>\n")
                    // 返回前端数据换行符转译
                    .replace("\n", "\\n");
            // 去掉```xml及其以后得内容
            if (aiThink.contains("```xml")) {
                aiThink = aiThink.substring(0, aiThink.indexOf("```xml"));
            }

            if (null != eventSink) eventSink.tryEmitNext("AIAgent 的思考:" + aiThink);
        }
        if (hasFunctions) {
            StringBuilder toolMsg = new StringBuilder("AIAgent选择了")
                    .append(functionsJsonArray.length())
                    .append("个工具，工具准备中：\\n");
            if (null != eventSink) eventSink.tryEmitNext(toolMsg.toString());

            for (Object o : functionsJsonArray) {
                if (!(o instanceof JSONObject)) { // 增加类型检查
                    log.warn("非法的工具调用格式: {}", o);
                    continue;
                }
                JSONObject functionJson = (JSONObject) o;
                JSONObject funcInfo = functionJson.optJSONObject("function");
                if (funcInfo == null) {
                    log.warn("缺失function节点: {}", functionJson);
                    continue;
                }

                String name = funcInfo.getString("name");
                String arguments = funcInfo.getString("arguments");
                qaSingle.addMessage(new Message().setRole("assistant")
                        .setContent(content)
                        .setFunctionCall(new Function().setName(name).setArguments(arguments)));

                if (null != eventSink) eventSink.tryEmitNext("* `" + name + "`\\n");
            }
            return true;
        }

        // 去掉```xml及其以后得内容
        String qaContent;
        if (!content.contains("```xml")) {
            qaContent = content;
        } else {
            qaContent = content.substring(0, content.indexOf("```xml"));
        }
        qaSingle.addMessage(new Message().setRole("assistant").setContent(qaContent));
        return true;
    }

    /**
     * 执行
     * @return
     */
    @Override
    public boolean act(QASingle qaSingle, Sinks.Many<String> eventSink) throws Exception {
        // 根据记忆判断规划迭代是否生成了工具调用信息
        if ("stop".equals(ThreadLocalUtil.getExtraInfo("finish_reason"))) {
            log.info("大模型建议停止，取记忆中最后一条数据作为结果返回");
            setAgentState(AgentState.FINISHED);
            buildAndReturn(qaSingle, eventSink);
            return true;
        }

        Function functionCall = qaSingle.getLastMessage().getFunctionCall();
        if (null == functionCall) {
            setAgentState(AgentState.FINISHED);
            log.warn("返回function为空，取记忆中最后一条数据作为结果返回");
            return false;
        }

        // 递归遍历规划结果包含的待执行工具集合
        List<Message> messages = qaSingle.getMessages();
        List<Message> copyMessages = BeanUtil.copyToList(messages, Message.class);
        String functionName;
        Function function;
        for (Message copyMessage : copyMessages) {
            if ("user".equals(copyMessage.getRole())) {
                continue;
            }
            function = copyMessage.getFunctionCall();
            if (function == null) {
                log.warn("消息中functionCall为空，跳过处理");
                continue;
            }
            functionName = function.getName();
            if (null != eventSink) eventSink.tryEmitNext("* 激活工具 `" + functionName + "`\\n");

            AiToolsModel aiToolEntity = AiToolsManager.getInstance().getEntity("aiTools");
            KVCollection kvCollection = new KVCollection();
            JSONObject params = JSONUtilities.readJSON(function.getArguments());
            ServiceDefinition serviceDefinition = aiToolEntity.getServiceDefinition(functionName);
            if (null == serviceDefinition) {
                log.error("* 工具" + functionName + "执行失败,未找到工具定义\\n");
                throw StatusCodeException.error(StatusCode.E_NOT_FOUND, "* 工具" + functionName + "执行失败,未找到工具定义");
            }
            if ("magicAgentToolEnhanced".equals(functionName)) {
                // magicAgentToolEnhanced特殊处理
                kvCollection.put("parms", new BasicJSON(params));
            } else {
                List<FieldDefinition> fieldDefinitions = serviceDefinition.getParameters();
                for (FieldDefinition fieldDefinition : fieldDefinitions) {
                    String param = fieldDefinition.getCode();
                    Object value = null;
                    if (params.has(param)) {
                        value = params.get(param);
                    }
                    if (null == value) {
                        value = fieldDefinition.getDefaultValue();
                    }

                    if (null == value && fieldDefinition.isRequired()) {
                        log.error("*工具{}执行失败，大模型未解析出必填参数值{}，参数：{}", functionName, fieldDefinition.getCode(), function.getArguments());
                        throw StatusCodeException.error(StatusCode.E_NOT_FOUND,
                                String.format("*工具%s执行失败，大模型未解析出必填参数值%s，参数：%s", functionName, fieldDefinition.getCode(), function.getArguments()));
                    }
                    kvCollection.setValue(param, value, DataType.lookup(fieldDefinition.getDataType()));
                }
            }

            if (super.threadCancelMap.getOrDefault(String.valueOf(Thread.currentThread().getId()), false)) {
                log.info("任务已取消");
                return true;
            }

            ToolResult<?> toolResult = (ToolResult) aiToolEntity.executeService(functionName, kvCollection);
            String formatResult = toolResult.formatResult();
            if (null != eventSink) eventSink.tryEmitNext("* `" + functionName + "执行完成`" + formatResult);
            if ("terminate".equals(functionName)) {
                setAgentState(AgentState.FINISHED);
                buildAndReturn(qaSingle, eventSink);
            }
            qaSingle.addMessage(new Message().setRole("tool")
                    .setName(functionName)
                    .setContent(formatResult));
            log.warn("执行结果{}", formatResult);
        }
        return true;
    }

    private void buildAndReturn(QASingle qaSingle, Sinks.Many<String> eventSink) {
        String content = Optional.ofNullable(qaSingle.getLastMessage())
                .map(Message::getContent)
                .orElse("");
        if (!content.isEmpty()) {
            if (null != eventSink)
                eventSink.tryEmitNext(content.replace("\n</think>\n\n", "\n</think>\n").replace("\n", "\\n") + "\\n");
            buildResult(content);
        }
    }

    private static void buildResult(String content) {
        String[] split = content.split("\n</think>\n\n");
        log.warn("构建任务处理最后结果{}", content);
        if (split.length > 1) {
            String replaced = split[1].replace("\n", "\\n");
            ThreadLocalUtil.setExtraInfo("result", replaced);
        }
    }

    @Override
    public boolean isStuck(QASingle qaSingle) {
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

    /**
     * 执行工具命令
     * @param command
     * @return
     */
    public String execute_tool(ToolCall command) {
        return null;
    }

    /**
     * 根据工具定义生成工具
     * @param definition
     * @return
     */
    /*public BaseTool generateTool(ToolDefinition definition) {
        return null;
    }*/

    /**
     * 处理特殊工具
     * @param name
     * @param result
     * @param otherArgs
     */
    private void _handle_special_tool(String name, Object result, Map<String, Object> otherArgs) {
    }

    /**
     * 判断是否为特殊工具
     * @param name
     * @return
     */
    private boolean _is_special_tool(String name) {
        return false;
    }

    /**
     * 判断是否应该结束执行
     * @param args
     * @return
     */
    private static boolean _should_finish_execution(Map<String, Object> args) {
        return false;
    }
}