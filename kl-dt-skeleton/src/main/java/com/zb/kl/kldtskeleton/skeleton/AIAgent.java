package com.zb.kl.kldtskeleton.skeleton;

import com.alibaba.fastjson.JSON;
import com.zb.kl.kldtcommons.common.exceptions.StatusCode;
import com.zb.kl.kldtcommons.common.exceptions.StatusCodeException;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.StrUtil;
import com.zb.kl.kldtcommons.common.Constant;
import com.zb.kl.kldtcommons.entity.*;
import com.zb.kl.kldtmetadata.metadata.annotations.*;
import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUtil;
import com.zb.kl.kldtcommons.utils.SnowflakeIdWorker;
import com.zb.kl.kldtmetadata.metadata.annotations.KLServiceDefinition;
import com.zb.kl.kldtmetadata.metadata.annotations.KLServiceParameter;
import com.zb.kl.kldtmetadata.metadata.annotations.KLServiceResult;
import com.zb.kl.kldtmetadata.types.DataSet;
import com.zb.kl.kldtmetadata.types.basictypes.BasicBoolean;
import com.zb.kl.kldtmetadata.types.basictypes.BasicString;
import com.zb.kl.kldtmetadata.types.basictypes.IBasicType;
import com.zb.kl.kldtmetadata.types.collections.KVCollection;
import com.zb.kl.kldtmetadata.utils.DataSchemaDefinitionFactory;
import com.zb.kl.kldtmetadata.utils.DataSetInstanceFactory;
import com.zb.kl.kldtppp.entity.dto.TSDBLlmSaveDto;
import com.zb.kl.kldtppp.tsdb.TSDBPersistence;
import com.zb.kl.kldtskeleton.digital_system.definition.DigitalSystem;
import com.zb.kl.kldtskeleton.entity.AgentState;
import com.zb.kl.kldtskeleton.entity.LocalStoreInfo;
import com.zb.kl.kldtskeleton.llm.Message;
import com.zb.kl.kldtskeleton.llm.tool.Memory;
import com.zb.kl.kldtskeleton.llm.tool.QASingle;
import com.zb.kl.kldtskeleton.managers.AiToolsManager;
import com.zb.kl.kldtskeleton.managers.DigitalTwinManager;
import com.zb.kl.kldtskeleton.mapper.*;
import com.zb.kl.kldtskeleton.utils.DigitalEntityReserver;
import com.zb.kl.kldtskeleton.managers.DigitalSystemManager;
import com.zb.kl.kldtskeleton.mapper.LLMChatMapper;
import com.zb.kl.kldtskeleton.utils.SpringContextUtil;
import com.zb.kl.kldtskeleton.utils.ThreadLocalUtil;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.json.JSONObject;
import reactor.core.publisher.Flux;

import java.util.*;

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
@KLDigitalTwin(code = "AIAgent", name = "通用智能体", description = "通用智能体")
public class AIAgent extends DigitalTwin {

    String systemPrompt;
    String nextStepPrompt;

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

    private boolean think(String sessionId, Memory memory) {
        String entityCode = ThreadLocalUtil.getEntityCode();
        // 调用实体数据接口
        String entityData = "";
        String llmCode = "";
        DigitalSystem<?> llmDigitalSystem = DigitalSystemManager.getInstance().getEntity(llmCode);
        if (llmDigitalSystem == null) {
            return false;
        }
        List<QASingle> qaSingles = memory.getQASingles(sessionId);
        String content = JSON.toJSONString(qaSingles);
        Object llmResponse = null;
        try {
            KVCollection params = new KVCollection();
            params.setStringValue("content", content);
            llmResponse = llmDigitalSystem.executeService("chatNoStream", params);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        QASingle qaSingle = new QASingle();
        qaSingle.addMessage(new Message().setRole("assistant").setContent(llmResponse.toString()));
        memory.addQA(sessionId, qaSingle);
        return true;
    }

    private String act() {
        // 根据记忆判断规划迭代是否生成了工具调用信息


        return null;
    }

    private boolean isStuck() {
        return false;
    }

    @KLServiceDefinition(code = "executeTask", name = "回复用户提问", description = "回复用户提问")
    @KLServiceResult(code = "result", name = "任务执行结果", description = "任务执行结果", dataType = "STREAM")
    public Flux<String> executeTask(
            @KLServiceParameter(code = "task", name = "用户问题", description = "用户问题", dataType = "STRING", extraInfos = {"isRequired:true"}) String task,
            @KLServiceParameter(code = "userId", name = "用户id", description = "用户id", dataType = "STRING", extraInfos = {"isRequired:true"}) String userId,
            @KLServiceParameter(code = "sessionId", name = "会话id", description = "会话id", dataType = "STRING", extraInfos = {"isRequired:true"}) String sessionId) {
        log.info("执行任务:{}", task);

        try {
//            if (AgentState.IDLE.getCode().equals(getStatus())){
//                return Flux.just("智能体状态非空闲，请稍后再试");
//            }
            LocalStoreInfo storeInfo = ThreadLocalUtil.getLocalStoreInfo();
            if(storeInfo == null){
                throw new StatusCodeException(StatusCode.E_BAD_REQUEST, "executeTask LocalStoreInfo is null");
            }

            LLMConfiguration llmConfiguration = llmConfigurationMapper.getConfigurationByEntityCode(storeInfo.getEntityCode());
            if(llmConfiguration == null ||  StringUtils.isBlank(llmConfiguration.getSettingInfo())){
                throw new StatusCodeException(StatusCode.E_BAD_REQUEST, "executeTask llmConfiguration is null");
            }
            DataSet settingInfo = DataSet.fromJSON(new JSONObject(llmConfiguration.getSettingInfo()));
            // 系统提示词
            IBasicType systemPrompt = settingInfo.getData().getRowValue("systemPrompt");
            // 用户提示词
            IBasicType userPrompt = settingInfo.getData().getRowValue("userPrompt");
            // VLLM数据源
            IBasicType vllmDatasource = settingInfo.getData().getRowValue("vllmDatasource");
            // 工具编码集合
            IBasicType toolCodeArray = settingInfo.getData().getRowValue("toolCodeArray");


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
             * 	}
             */
            Map<String, List<String>> toolCodesMap = new HashMap<>();
            List<Map<String, Object>> toolsList = generateFunctionCallTools(toolCodesMap, userId);

            // 将用户提问保存至记忆（user）
            String metric = "AIAgent_"+userId+"_"+sessionId;
            Memory memory = memoryMap.computeIfAbsent(userId, k -> new Memory());
            // 获取缓存中的记忆
            List<QASingle> memoryList = memory.getQASingles(sessionId, metric, tsdbPersistence);
            // 组建提问
            QASingle qaSingle = new QASingle();
            qaSingle.addMessage(new Message().setRole("user").setContent(task));

            String message = qaSingle.toJson();
            // 请求LLM提问
            String response = "";
            // 提取LLM的回复 qaSingle.addMessage(new Message().setRole("assistant").setFunctionCall(response));
            message = qaSingle.toJson();
            // 继续提问LLM
            response = "";
            // 封装回复 qaSingle.addMessage(new Message().setRole("function").setName("get_current_weather").setContent(response));
            message = qaSingle.toJson();

            Integer currentStep = 0;

            AgentState currentState = AgentState.RUNNING;
            while (currentStep < 20 && currentState != AgentState.FINISHED){

                currentStep++;

                if (think(sessionId, memory)){
                    act();
                }

            }

            // 一直提问，直到结束
            memoryList.add(qaSingle);
            // openTSDB 存储
            TSDBLlmSaveDto t = new TSDBLlmSaveDto();
            t.setSessionId(metric);
            t.setContent(message);
            tsdbPersistence.saveLlmChatHistory(t);

            // 会话列表
            LLMChat llmChat = llmChatMapper.getLLMChatByUserAndSessionId(userId, sessionId);
            if(llmChat == null){
                llmChat = new LLMChat();
                DateTime dateTime = DateUtil.date();
                llmChat.setId(idWorker.nextId()+"").setUserId(userId).setSessionId(sessionId)
                        .setChatName(task.substring(0, Math.min(task.length(), 50))).setChatContent(qaSingle.generateSummary())
                        .setCreateTime(dateTime).setUpdateTime(dateTime);
                llmChatMapper.insert(llmChat);
            }

        } catch (Exception e) {
            log.error("执行任务失败:{}", e.getMessage());
        }


        return null;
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
        if (CollUtil.isNotEmpty(toolCodesMap) && toolCodesMap.containsKey("internalTools")){
            List<String> internalToolsCodes = toolCodesMap.get("internalTools");
            for (String toolCode : internalToolsCodes) {
                if (internalToolsDefineMap.containsKey(toolCode)) {
                    toolsList.add(internalToolsDefineMap.get(toolCode));
                }
            }
        }

        //=========================2.组装自定义工具的tools定义===========================
        if (CollUtil.isNotEmpty(toolCodesMap)  && toolCodesMap.containsKey("customTools")){
            List<String> customToolsCode = toolCodesMap.get("customTools");
            //查询工具信息,组装大模型tools中内容
            List<MagicAgentUserTools> magicAgentUserToolsList = magicAgentUserToolsMapper.selectByToolCodesAndUserId(customToolsCode, userId);
            for (MagicAgentUserTools magicAgentUserTools : magicAgentUserToolsList) {
                String toolCode = magicAgentUserTools.getToolCode();
                String toolName = magicAgentUserTools.getToolName();
                String toolDescription = magicAgentUserTools.getToolDesc();

                Map<String, Object> toolDefinition = new HashMap<>();
                Map<String, Object> function = new HashMap<>();
                Map<String, Object> parameters = new HashMap<>();
                Map<String, Object> properties = new HashMap<>();

                properties.put("toolId", Map.of("type", "string", "description", "工具id"));
                parameters.put("properties", properties);
                parameters.put("required", List.of("toolId"));

                function.put("name", toolName);
                function.put("description", toolDescription);
                function.put("parameters", parameters);

                toolDefinition.put("type", "function");
                toolDefinition.put("function", function);

                toolsList.add(toolDefinition);
            }
        }

        //terminate终止任务工具所有场景下都要加上
        toolsList.add(internalToolsDefineMap.get("terminate"));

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
            @KLServiceParameter(code = "settingInfo", name = "LLM设置信息", description = "LLM设置信息", dataType = "DataSet") DataSet settingInfo) throws Exception {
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

        String id = idWorker.nextId()+"";
        try {
            // 初始化实体属性值，并持久化实体对象
            this.addTwinEntity(entityCode, description, null, entityName, organizationId, abilityCode, entityType, relationCode, relationName, id, twinName, 2,
                    primaryEntityCode, secondaryEntityCode);

            if(settingInfo != null && settingInfo.getLength() > 0){
                DateTime dateTime = DateUtil.date();
                LLMConfiguration llmConfiguration = new LLMConfiguration().setId(idWorker.nextId()+"").setEntityId(id).setEntityCode(entityCode).setSettingInfo(settingInfo.toString()).setCreateTime(dateTime).setUpdateTime(dateTime);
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

        if(settingInfo != null && settingInfo.getLength() > 0){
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

}
