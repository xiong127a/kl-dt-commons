package com.zb.kl.kldtskeleton.service;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Sets;
import com.zb.kl.kldtcommons.common.exceptions.StatusCode;
import com.zb.kl.kldtcommons.common.exceptions.StatusCodeException;
import com.zb.kl.kldtcommons.entity.MagicAgentUserTools;
import com.zb.kl.kldtcommons.entity.dto.aitools.ToolResult;
import com.zb.kl.kldtcommons.enums.ToolTypeEnum;
import com.zb.kl.kldtmetadata.types.DataSet;
import com.zb.kl.kldtmetadata.types.collections.KVCollection;
import com.zb.kl.kldtmetadata.utils.JSONUtilities;
import com.zb.kl.kldtskeleton.entity.AgentState;
import com.zb.kl.kldtskeleton.entity.ReActEntity;
import com.zb.kl.kldtskeleton.llm.Message;
import com.zb.kl.kldtskeleton.llm.tool.Function;
import com.zb.kl.kldtskeleton.llm.tool.QASingle;
import com.zb.kl.kldtskeleton.managers.AiToolsManager;
import com.zb.kl.kldtskeleton.managers.DigitalSystemManager;
import com.zb.kl.kldtskeleton.mapper.MagicAgentUserToolsMapper;
import com.zb.kl.kldtskeleton.skeleton.agent.AIAgent;
import com.zb.kl.kldtskeleton.skeleton.agent.ToolAgent;
import com.zb.kl.kldtskeleton.utils.SpringContextUtil;
import com.zb.kl.kldtskeleton.utils.ThreadLocalUtil;
import io.modelcontextprotocol.spec.McpSchema;
import org.json.JSONArray;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import reactor.core.publisher.Sinks;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @date 2025/4/28 17:15
 * @author chenghuikang
 * @version 1.0
 * @description
 **/
public interface IReActAbleAgent extends ICallToolAbleAgent {
    Logger log = LoggerFactory.getLogger(IReActAbleAgent.class);
    String THINK_END = "\n</think>\n\n";

    default boolean think(ReActEntity reActEntity) {
        String task = reActEntity.getTask();
        JSONObject settingInfo = reActEntity.getSettingInfo();
        Integer historicalQuantity = reActEntity.getHistoricalQuantity();
        List<QASingle> historyMemory = reActEntity.getHistoryMemory();
        QASingle qaSingle = reActEntity.getQaSingle();
        Message nextStepPrompt = reActEntity.getUserPromptMessage();
        AIAgent aiAgent = reActEntity.getAiAgent();
        String userId = reActEntity.getUserId();
        String sessionId = reActEntity.getSessionId();
        Sinks.Many<String> eventSink = reActEntity.getEventSink();

        List<Message> requestLlmMessages = new ArrayList<>();

        if (settingInfo.has("prompt") && settingInfo.getJSONArray("prompt").getJSONObject(0).has("systemPrompt")) {
            Message sysMessage = new Message().setRole("system").setContent(settingInfo.getJSONArray("prompt").getJSONObject(0).getString("systemPrompt"));
            requestLlmMessages.add(BeanUtil.copyProperties(sysMessage, Message.class));
        }

        // 需要携带历史记录
        if (!historyMemory.isEmpty() && null != historicalQuantity && historicalQuantity > 0) {
            // 从history列表中获取最后historicalQuantity个元素组成的子列表，并添加到requestLlmMessages列表中
            historyMemory.subList(Math.max(historyMemory.size() - historicalQuantity, 0), historyMemory.size())
                    .forEach(qa -> requestLlmMessages.addAll(BeanUtil.copyToList(qa.getMessages(), Message.class)));
        }

        requestLlmMessages.addAll(qaSingle.getMessages());
        // 非首次think时，添加prompt
        if (qaSingle.getMessages().size() != 1) {
            requestLlmMessages.add(BeanUtil.copyProperties(qaSingle.getMessages().get(0), Message.class));
        }
        if (null != nextStepPrompt) {
            requestLlmMessages.add(BeanUtil.copyProperties(nextStepPrompt, Message.class));
        }
        DataSet dataSet;
        try {
            KVCollection params = new KVCollection();
            params.setStringValue("content", JSON.toJSONString(requestLlmMessages));
            /*
             * 生成大模型function call的tools定义
             *
             * toolCodesMap:工具code,结构为：
             * {
             * 	"internalTools":["123", "6456"],//内置工具code集合
             * 	"customTools":["gfdsgger5435", "5435435435bfggsg"]//自定义工具code集合
             *    }
             */
            if (aiAgent instanceof ToolAgent) {
                List<Map<String, Object>> toolsList;
                try {
                    toolsList = generateFunctionCallTools(task, settingInfo, userId, aiAgent, sessionId);
                } catch (Exception e) {
                    log.error("生成大模型function call的tools定义错误", e);
                    throw StatusCodeException.error(StatusCode.E_INTERNAL_ERROR, "生成大模型function call的tools定义错误", e);
                }
                if (toolsList != null && !toolsList.isEmpty()) {
                    params.setStringValue("tools", objectMapper.writeValueAsString(toolsList));
                }
            }

            String llmCode = settingInfo.getJSONArray("datasource").getJSONObject(0).getString("vllmDatasource");
            dataSet = (DataSet) DigitalSystemManager.getInstance().getEntity(llmCode).executeService("chatNoStreamOrigin", params);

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
            String aiThink = content.substring(0, content.indexOf(THINK_END) + THINK_END.length())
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
                if (!(o instanceof JSONObject functionJson)) { // 增加类型检查
                    log.warn("非法的工具调用格式: {}", o);
                    continue;
                }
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
                String outName = name;
                if (name.contains("#")) {
                    outName = name.substring(name.indexOf("#") + 1);
                }

                if (null != eventSink) eventSink.tryEmitNext("* `" + outName + "`\\n");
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

    default boolean act(QASingle qaSingle, Sinks.Many<String> eventSink, AIAgent aiAgent, String sessionId) throws Exception {
        // 根据记忆判断规划迭代是否生成了工具调用信息
        if ("stop".equals(ThreadLocalUtil.getExtraInfo("finish_reason"))) {
            log.info("大模型建议停止，取前一步think的内容作为结果返回");
            return false;
        }

        Function functionCall = qaSingle.getLastMessage().getFunctionCall();
        if (null == functionCall) {
            log.warn("返回function为空，取前一步think的内容作为结果返回");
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

            String outName;
            if (functionName.contains("#")) {
                String[] split = functionName.split("#");
                outName = split[split.length - 1];
                ToolTypeEnum[] typeEnums = ToolTypeEnum.values();
                Arrays.stream(typeEnums).filter(typeEnum -> split[0].equals(typeEnum.name())).findFirst().ifPresent(typeEnum -> {
                    if (null != eventSink) {
                        String out = String.format("* 激活%s工具 `%s`\\n", typeEnum.getType(), outName);
                        eventSink.tryEmitNext(out);
                    }
                });
            } else {
                outName = functionName;
                if (null != eventSink) {
                    String out = String.format("* 激活工具 `%s`\\n", outName);
                    eventSink.tryEmitNext(out);
                }
            }

            if (aiAgent.getCurrentThreadCancelState()) {
                log.info("任务已取消");
                qaSingle.addMessage(new Message().setRole("tool")
                        .setName(functionName)
                        .setContent("任务已取消。"));
                return true;
            }

            ToolResult<?> toolResult = executeTool(functionName, function.getArguments(), outName, eventSink);

            String formatResult = toolResult.getOutput() != null ? toolResult.formatResult() : "tool invoke complete";
            if (null != eventSink) {
                eventSink.tryEmitNext("* `" + outName + "执行完成`" + formatResult);
            }

            qaSingle.addMessage(new Message().setRole("tool")
                    .setName(functionName)
                    .setContent(formatResult));
            log.warn("执行结果{}", formatResult);
            if ("terminate".equals(outName)) {
                return false;
            }
        }
        return true;
    }

    // 依次调用 think() 和 act()
    default void step(ReActEntity reActEntity) throws Exception {
        if (!think(reActEntity)) {
            return;
        }

        AIAgent aiAgent = reActEntity.getAiAgent();
        if (aiAgent.getCurrentThreadCancelState()) {
            log.info("任务已取消");
            return;
        }

        QASingle qaSingle = reActEntity.getQaSingle();
        if (!act(qaSingle, reActEntity.getEventSink(), aiAgent, reActEntity.getSessionId())) {
            aiAgent.setSessionState(reActEntity.getSessionId(), AgentState.FINISHED);
            aiAgent.buildAndReturn(qaSingle);
        }
    }

    default boolean isStuck(QASingle qaSingle) {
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
    } //判断是否答不上来

    /*
     *
        {
            "prompt": [
                {
                    "systemPrompt": "你是一个全能的人工智能助手，旨在解决用户提出的任何任务和问题。你可以使用各种工具来高效地完成复杂的请求。"
                }
            ],
            "datasource": [
                {
                    "vllmDatasource": 125
                }
            ],
            "mcp": [
                {
                    "code": "gaode",
                    "name": "高德",
                    "url": "https://mcp.amap.com?key=8b76c70c33ddb1196a486b5919589c36",
                    "description": "高德mcp配置"
                }
            ],
            "reAct": [
                {
                    "maxSteps": "1",
                    "userPrompt": "根据用户需求，主动选择最合适的工具或工具组合。对于复杂的任务，您可以分解问题并使用不同的工具逐步解决。使用每个工具后，请尝试基于工具结果总结分析，如果可以回答，就不要继续调用工具；如果仍然不能回答，清楚地解释执行结果并建议下一步。"
                }
            ],
            "toolList": [
                {
                    "toolCodeArray": {
                        "customTools": [
                            "magicAgentTool_08a3b1e3-f399-4386-826c-7d324186c556"
                        ],
                        "internalTools": [
                            "terminate",
                            "browserUse",
                            "baiduSearch"
                        ],
                        "gaode": [
                            "maps_direction_driving",
                            "maps_direction_transit_integrated"
                        ]
                    }
                }
            ]
        }
     */
    default List<Map<String, Object>> generateFunctionCallTools(String task, JSONObject settingInfo, String userId, AIAgent aiAgent, String sessionId) throws Exception {
        //所有工具定义,包括自定义和内置的
        List<Map<String, Object>> toolsList = new ArrayList<>();
        Map<String, Map<String, Object>> internalToolsDefineMap = AiToolsManager.aiToolDefinitions;

        //一个工具也没选时加上terminate终止任务工具
        if (!settingInfo.has("toolList") || settingInfo.getJSONArray("toolList").isEmpty()) {
            Map<String, Object> copyTerminateMap = BeanUtil.copyProperties(internalToolsDefineMap.get("terminate"), Map.class);
            Map<String, Object> terFun = (Map<String, Object>) copyTerminateMap.get("function");
            terFun.put("name", ToolTypeEnum.INTERNAL + "#terminate");

            toolsList.add(copyTerminateMap);
            return toolsList;
        }

        //一个工具也没选时加上terminate终止任务工具
        if (!settingInfo.getJSONArray("toolList").getJSONObject(0).has("toolCodeArray")) {
            Map<String, Object> copyTerminateMap = BeanUtil.copyProperties(internalToolsDefineMap.get("terminate"), Map.class);
            Map<String, Object> terFun = (Map<String, Object>) copyTerminateMap.get("function");
            terFun.put("name", ToolTypeEnum.INTERNAL + "#terminate");

            toolsList.add(copyTerminateMap);
            return toolsList;
        }

        JSONObject toolCodeArrayValue = settingInfo.getJSONArray("toolList").getJSONObject(0).getJSONObject("toolCodeArray");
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

        Set<String> copySet = Sets.newHashSet(toolCodeArrayValue.keySet());
        copySet.removeAll(Set.of("internalTools", "customTools", "jsTools"));

        //===================1.组装内置工具的tools定义==========================
        boolean terminalFlag = false;

        if (CollUtil.isNotEmpty(toolCodesMap) && toolCodesMap.containsKey("internalTools")) {
            List<String> internalToolsCodes = toolCodesMap.get("internalTools");
            for (String toolCode : internalToolsCodes) {
                if (internalToolsDefineMap.containsKey(toolCode)) {
                    if (internalToolsCodes.contains("terminate")) {
                        terminalFlag = true;
                    }

                    Map<String, Object> copyMap = BeanUtil.copyProperties(internalToolsDefineMap.get(toolCode), Map.class);
                    Map<String, Object> func = (Map<String, Object>) copyMap.get("function");
                    func.put("name", ToolTypeEnum.INTERNAL + "#" + toolCode);
                    toolsList.add(copyMap);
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
                        function.put("name", ToolTypeEnum.MAGIC_AGENT + "#magicAgentToolEnhanced");
                    } else {
                        function.put("name", ToolTypeEnum.MAGIC_AGENT + "#magicAgentTool");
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

        // 查询孪生体自定义服务
        McpSchema.ListToolsResult listToolsResult = aiAgent.listUserDefTools(ThreadLocalUtil.getEntityCode(), null);
        List<Object> jsTools;
        if (toolCodeArrayValue.has("jsTools") && !(jsTools = toolCodeArrayValue.getJSONArray("jsTools").toList()).isEmpty()) {
            // 添加本体js服务
            long ignore = listToolsResult.tools().stream().filter(o -> o.name().startsWith("SERV_") && jsTools.contains(o.name())).peek(o -> {
                Map<String, Object> map = new HashMap<>();

                Map<String, Object> copyMap = BeanUtil.copyProperties(o, Map.class);
                copyMap.put("name", ToolTypeEnum.DT + "#" + o.name());
                copyMap.put("parameters", o.inputSchema());
                map.put("function", copyMap);
                map.put("type", "function");
                map.put("description", o.description());
                toolsList.add(map);
            }).count();
        }

        // 添加mcp工具
        if (!copySet.isEmpty()) {
            JSONArray mcpConfig = aiAgent.getMcpConfig(ThreadLocalUtil.getEntityCode());
            if (!mcpConfig.isEmpty()) {
                for (Map.Entry<String, Object> entry : toolCodeArrayValue.toMap().entrySet()) {
                    // gaode
                    String key = entry.getKey();
                    if (!copySet.contains(key)) {
                        continue;
                    }
                    // ["maps_direction_driving","maps_direction_transit_integrated"]
                    List<String> toolCodes = (List<String>) entry.getValue();

                    long ignored = listToolsResult.tools().stream().filter(o -> {
                                // o.name 格式为 gaode#maps_direction_transit_integrated
                                if (!o.name().contains("#")) {
                                    return false;
                                }

                                String mcpCode = o.name().split("#")[0];
                                String toolCode = o.name().split("#")[1];
                                return mcpCode.equals(key) && toolCodes.contains(toolCode);
                            })
                            .peek(o -> {
                                Map<String, Object> map = new HashMap<>();

                                Map<String, Object> fun = new HashMap<>();
                                fun.put("name", ToolTypeEnum.MCP + "#" + o.name());
                                fun.put("description", o.description());
                                fun.put("parameters", o.inputSchema());
                                map.put("function", fun);
                                map.put("type", "function");
                                toolsList.add(map);
                            }).count();
                }
            }

            //terminate终止任务工具所有场景下都要加上
            if (!terminalFlag) {
                Map<String, Object> copyTerminateMap = BeanUtil.copyProperties(internalToolsDefineMap.get("terminate"), Map.class);
                Map<String, Object> terFun = (Map<String, Object>) copyTerminateMap.get("function");
                terFun.put("name", ToolTypeEnum.INTERNAL + "#terminate");

                toolsList.add(copyTerminateMap);
            }
        }
        return toolsList;
    }
}
