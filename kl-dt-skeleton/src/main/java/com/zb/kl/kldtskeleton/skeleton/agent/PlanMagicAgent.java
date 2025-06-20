package com.zb.kl.kldtskeleton.skeleton.agent;

import cn.hutool.core.bean.BeanUtil;
import com.zb.kl.kldtcommons.entity.DigitalTwinEntityConfig;
import com.zb.kl.kldtcommons.entity.dto.aitools.ToolResult;
import com.zb.kl.kldtmetadata.metadata.annotations.*;
import com.zb.kl.kldtskeleton.entity.AgentState;
import com.zb.kl.kldtskeleton.entity.LocalStoreInfo;
import com.zb.kl.kldtskeleton.entity.PlanExecuteFunction;
import com.zb.kl.kldtskeleton.managers.DigitalTwinManager;
import com.zb.kl.kldtskeleton.skeleton.DigitalTwin;
import com.zb.kl.kldtskeleton.utils.DigitalEntityReserver;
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

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @date 2025/6/14 11:52
 * @author chenghuikang
 * @version 1.0
 * @description
 **/

@Slf4j
@Accessors(chain = true)
@FieldDefaults(level = AccessLevel.PRIVATE)
@KLConfigurationTables(definitions = {
        @KLConfigurationTable(code = "prompt", name = "提示词", description = "提示词", order = 0, items = {
                @KLFieldDefinition(code = "systemPrompt", name = "系统提示词", dataType = "STRING", description = "系统提示词", ordinal = 1),
                @KLFieldDefinition(code = "userPrompt", name = "步骤提示词", dataType = "STRING", description = "用户提示词", ordinal = 2)
        }),
        @KLConfigurationTable(code = "datasource", name = "大模型", description = "大模型", order = 1, items = {
                @KLFieldDefinition(code = "vllmDatasource", name = "VLLM数据源", dataType = "STRING", description = "VLLM数据源", ordinal = 1)
        })
})
@KLDigitalTwin(code = "PlanMagicAgent", name = "带规划能力的MagicAgent", description = "带规划能力的MagicAgent")
public class PlanMagicAgent extends ToolAgent {
    @Override
    public Flux<String> executeTask(
            @KLServiceParameter(code = "task", name = "用户问题", description = "用户问题", dataType = "STRING", extraInfos = {"isRequired:true"}) String task,
            @KLServiceParameter(code = "userId", name = "用户id", description = "用户id", dataType = "STRING", extraInfos = {"isRequired:true"}) String userId,
            @KLServiceParameter(code = "sessionId", name = "会话id", description = "会话id", dataType = "STRING", extraInfos = {"isRequired:true"}) String sessionId,
            @KLServiceParameter(code = "withPlan", name = "是否使用规划功能", description = "是否使用规划功能：是-true，否-false", dataType = "BOOLEAN", extraInfos = {"isRequired:false"}) Boolean withPlan
    ) {
        log.info("执行任务:task={} userId={} sessionId={} withPlan={}", task, userId, sessionId, withPlan);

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
                return interruptExecutionReturn(eventSink, "executeTask LocalStoreInfo is null\\n", sessionId);
            }

            DigitalTwinEntityConfig configuration = entityConfigMapper.getByEntityCode(storeInfo.getEntityCode());
            if (configuration == null || StringUtils.isBlank(configuration.getConfigInfo())) {
                return interruptExecutionReturn(eventSink, "executeTask llmConfiguration is null\\n", sessionId);
            }
            JSONObject settingInfo = new JSONObject(configuration.getConfigInfo());

            eventSink.tryEmitNext("开始处理您的任务...\\n");
            final LocalStoreInfo localStoreInfo = ThreadLocalUtil.getLocalStoreInfo();
            executorService.execute(() -> {

                this.sessioThreadMap.put(sessionId, String.valueOf(Thread.currentThread().getId()));
                ThreadLocalUtil.setLocalStoreInfo(localStoreInfo);

                reActAndSaveSession(task, userId, sessionId, settingInfo, eventSink, false);
            });

            return eventSink.asFlux();
        } catch (Exception e) {
            log.error("组装工具信息、记忆信息失败", e);
            return interruptExecutionReturn(eventSink, "组装工具信息、记忆信息失败\\n", sessionId);
        }
    }

    @Override
    public ToolResult<?> executeTool(String toolCode, String toolParam, String outName) {

        return super.executeTool(toolCode, toolParam, outName);
    }

    @Override
    public List<Map<String, Object>> generateFunctionCallTools(String task, JSONObject settingInfo, String userId, ToolAgent toolAgent) throws Exception {
        return getFunctionInfo(task, null, null);
    }

    public List<Map<String, Object>> getFunctionInfo(String input, String knowledgeBase, String userId) throws Exception {
        List<Map<String, Object>> result = new ArrayList<>();
        // 根据用户问题向量召回叶子节点数据
//        JSONArray leafNodes = recallData(input, knowledgeBase, userId);
        JSONObject jsonObject = new JSONObject("{\"functionId\":\"102\"}");
        JSONArray leafNodes = new JSONArray();
        leafNodes.put(jsonObject);
        if (leafNodes.isEmpty()) {
            log.warn("根据用户输入未检索到适合的叶子节点信息");
            return result;
        }

        // 根据叶子节点查询前序节点信息
        DigitalTwin software = DigitalTwinManager.getInstance().getEntity("Software");
        if (software == null) {
            log.error("Software实例不存在");
            return result;
        }

        LocalStoreInfo localStoreInfo = LocalStoreInfo.builder()
                .abilityCode(ThreadLocalUtil.getAbilityCode())
                .twinCode("Software")
                .entityCode("ENTITY_Test_Function").build();

        JSONArray jsonArray;
        try (DigitalEntityReserver ignore = new DigitalEntityReserver(localStoreInfo)) {
            jsonArray = software.dataQueryList(1, 1000, null, null);
        }

        JSONArray funTreeJsonArray = new JSONArray();
        JSONArray funParamJsonArray = new JSONArray();
        for (Object o : jsonArray) {
            JSONObject json = (JSONObject) o;
            if ("PROP_functionTree".equals(json.getString("digitalTwinPropertyName"))) {
                funTreeJsonArray = json.getJSONArray("result");
            }
            if ("PROP_functionParam".equals(json.getString("digitalTwinPropertyName"))) {
                funParamJsonArray = json.getJSONArray("result");
            }
        }

        // 递归查询：根据功能点id查询父节点id
        for (Object leafNode : leafNodes) {
            JSONObject leafNodeJson = (JSONObject) leafNode;
            String functionId = leafNodeJson.getString("functionId");

            PlanExecuteFunction currentFun = getCurrentFun(functionId, funTreeJsonArray, funParamJsonArray);

            PlanExecuteFunction fullPathNode = buildFullPathNode(functionId, currentFun, funTreeJsonArray, funParamJsonArray);
            result.add(BeanUtil.beanToMap(fullPathNode));
        }

        return result;
    }

    /**
     * 递归查询：根据功能点id查询父节点id，并组织全路径节点参数及描述信息为JSONObject
     *
     * @param functionId
     * @param currentFun
     * @param funTreeJsonArray
     * @param funParamJsonArray
     * @return
     */
    private PlanExecuteFunction buildFullPathNode(String functionId, PlanExecuteFunction currentFun, JSONArray funTreeJsonArray, JSONArray funParamJsonArray) {
        List<String> pids = new ArrayList<>();
        String pid = getPid(functionId, funTreeJsonArray);
        while (pid != null && !"-1".equals(pid)) {
            pids.add(pid);
            pid = getPid(pid, funTreeJsonArray);
        }

        if (pids.isEmpty()) {
            return currentFun;
        }

        PlanExecuteFunction.FunctionDTO function = currentFun.getFunction();
        PlanExecuteFunction.FunctionDTO.ParametersDTO parameters = function.getParameters();

        Map<String, Object> properties;
        List<String> required;
        if (null == parameters) {
            properties = new HashMap<>();
            required = new ArrayList<>();
            parameters = new PlanExecuteFunction.FunctionDTO.ParametersDTO(properties, required);
            function.setParameters(parameters);
        }

        required = parameters.getRequired();
        properties = parameters.getProperties();
        Map<String, Object> paramInfo;
        for (String p : pids) {
            for (Object o : funParamJsonArray) {
                JSONObject jsonObject = (JSONObject) o;
                if (!jsonObject.getString("ATTR_FUNCTIONID").equals(p)) {
                    continue;
                }
                paramInfo = new HashMap<>();
                paramInfo.put("type", "string");
                paramInfo.put("description", jsonObject.getString("ATTR_DESCRIPTION"));
                properties.put(p + "#" + jsonObject.getString("ATTR_PARAMNAME"), paramInfo);

                required.add(p + "#" + jsonObject.getString("ATTR_PARAMNAME"));
            }
        }
        return currentFun;
    }

    private String getPid(String functionId, JSONArray funTreeJsonArray) {
        String pid = null;
        for (Object o : funTreeJsonArray) {
            JSONObject jsonObject = (JSONObject) o;
            if (jsonObject.getString("ATTR_FUNCTIONID").equals(functionId)) {
                pid = jsonObject.getString("ATTR_PID");
                break;
            }
        }
        return pid;
    }


    private PlanExecuteFunction getCurrentFun(String functionId, JSONArray funTreeJsonArray, JSONArray funParamJsonArray) {
        /*
         * """
         * {
         * 	"function_id + terminate": {
         * 		"type": "function",
         * 		"function": {
         * 			"name": "terminate工具",
         * 			"description": "Need clarification before proceeding further.",
         * 			"parameters": {
         * 				"properties": {
         * 					"function_id + status": {
         * 						"type": "string",
         * 						"description": "状态：成功-success"
         * 					                    },
         * 					"function_id + id": {
         * 						"type": "string",
         * 						"description": "状态：成功-success"
         *                    }},
         * 				"required": [
         * 					"function_id + status",
         * 					"function_id + id"
         * 				]
         *            }
         *        }
         *    }
         * }
         * """
         */
        Map<String, Object> properties = new HashMap<>();
        List<String> required = new ArrayList<>();
        Map<String, Object> paramInfo;
        PlanExecuteFunction.FunctionDTO.ParametersDTO parametersDTO = new PlanExecuteFunction.FunctionDTO.ParametersDTO();

        for (Object o : funParamJsonArray) {
            JSONObject jsonObject = (JSONObject) o;

            if (functionId.equals(jsonObject.getString("ATTR_FUNCTIONID"))) {
                paramInfo = new HashMap<>();
                paramInfo.put("type", "string");
                paramInfo.put("description", jsonObject.getString("ATTR_DESCRIPTION"));
                properties.put(functionId + "#" + jsonObject.getString("ATTR_PARAMNAME"), paramInfo);

                required.add(jsonObject.getString("ATTR_PARAMNAME"));
            }
        }
        parametersDTO.setProperties(properties);
        parametersDTO.setRequired(required);

        PlanExecuteFunction.FunctionDTO functionDTO = new PlanExecuteFunction.FunctionDTO();
        functionDTO.setParameters(parametersDTO);
        PlanExecuteFunction toolCodeDTO = new PlanExecuteFunction();
        toolCodeDTO.setFunction(functionDTO);
        for (Object o : funTreeJsonArray) {
            JSONObject jsonObject = (JSONObject) o;
            if (functionId.equals(jsonObject.getString("ATTR_FUNCTIONID"))) {
                functionDTO.setName(functionId + "#" + jsonObject.getString("ATTR_NAME"));
                functionDTO.setDescription(jsonObject.getString("ATTR_DESCRIPTION"));

                toolCodeDTO.setFunction(functionDTO);
                toolCodeDTO.setType("function");

                break;
            }
        }

        return toolCodeDTO;
    }
}
