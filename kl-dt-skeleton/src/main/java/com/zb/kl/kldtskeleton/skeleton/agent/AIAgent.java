package com.zb.kl.kldtskeleton.skeleton.agent;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.zb.kl.kldtcommons.common.Constant;
import com.zb.kl.kldtcommons.common.exceptions.StatusCode;
import com.zb.kl.kldtcommons.common.exceptions.StatusCodeException;
import com.zb.kl.kldtcommons.entity.*;
import com.zb.kl.kldtcommons.utils.SnowflakeIdWorker;
import com.zb.kl.kldtmetadata.a2a.domain.entity.*;
import com.zb.kl.kldtmetadata.metadata.annotations.*;
import com.zb.kl.kldtmetadata.types.DataSet;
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
import com.zb.kl.kldtskeleton.llm.tool.Memory;
import com.zb.kl.kldtskeleton.llm.tool.QASingle;
import com.zb.kl.kldtskeleton.managers.DigitalSystemManager;
import com.zb.kl.kldtskeleton.managers.DigitalTwinManager;
import com.zb.kl.kldtskeleton.mapper.*;
import com.zb.kl.kldtskeleton.service.IA2AServiceProvider;
import com.zb.kl.kldtskeleton.skeleton.DigitalTwin;
import com.zb.kl.kldtskeleton.utils.DigitalEntityReserver;
import com.zb.kl.kldtskeleton.utils.SpringContextUtil;
import com.zb.kl.kldtskeleton.utils.ThreadLocalUtil;
import io.modelcontextprotocol.client.McpClient;
import io.modelcontextprotocol.client.transport.WebFluxSseClientTransport;
import io.modelcontextprotocol.spec.McpSchema;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.publisher.Sinks;

import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicReference;

/**
 * @date 2025/4/28 16:26
 * @author chenghuikang
 * @version 1.0
 * @description
 **/

@Slf4j
@Accessors(chain = true)
@FieldDefaults(level = AccessLevel.PRIVATE)
@KLConfigurationTables(definitions = {
        @KLConfigurationTable(code = "prompt", name = "提示词", description = "提示词", hidden = false, multiRow = false, order = 0, items = {
                @KLFieldDefinition(code = "systemPrompt", name = "系统提示词", dataType = "STRING", description = "系统提示词", ordinal = 1)
        }),
        @KLConfigurationTable(code = "datasource", name = "大模型", description = "大模型", hidden = false, multiRow = false, order = 1, items = {
                @KLFieldDefinition(code = "vllmDatasource", name = "VLLM数据源", dataType = "STRING", description = "VLLM数据源", ordinal = 1)
        }),
        @KLConfigurationTable(code = "mcp", name = "MCP服务配置", description = "MCP服务配置", hidden = false, multiRow = true, order = 2, items = {
                @KLFieldDefinition(code = "code", name = "MCP服务编码", dataType = "STRING", description = "MCP服务编码", ordinal = 1),
                @KLFieldDefinition(code = "url", name = "MCP服务路径配置", dataType = "STRING", description = "MCP服务路径配置", ordinal = 2),
                @KLFieldDefinition(code = "name", name = "MCP服务名称", dataType = "STRING", description = "MCP服务名称", ordinal = 3),
                @KLFieldDefinition(code = "description", name = "MCP服务描述", dataType = "STRING", description = "MCP服务描述", ordinal = 4)
        }),
})
@KLDigitalTwin(code = "AIAgent", name = "智能体", description = "智能体")
public class AIAgent extends DigitalTwin implements IA2AServiceProvider {
    String system_prompt;
    DigitalSystem<?> digitalSystem;
    // key: userId value: 对话记忆
    protected Map<String, Memory> memoryMap = new HashMap<>();
    private final ObjectMapper objectMapper = new ObjectMapper();
    @Setter
    @Getter
    AgentState agentState = AgentState.IDLE; // 默认IDLE
    // 会话id -> 线程id
    protected final Map<String, String> sessioThreadMap = new ConcurrentHashMap<>();
    // 线程id -> 任务取消状态
    protected final Map<String, Boolean> threadCancelMap = new ConcurrentHashMap<>();
    protected final ExecutorService executorService = Executors.newFixedThreadPool(10);
    // 雪花算法
    private final SnowflakeIdWorker idWorker = new SnowflakeIdWorker(1, 3);
    // llm配置信息
    protected static final LLMConfigurationMapper llmConfigurationMapper = SpringContextUtil.getBean(LLMConfigurationMapper.class);
    // 会话
    private static final LLMChatMapper llmChatMapper = SpringContextUtil.getBean(LLMChatMapper.class);
    // openTSDB
    protected static final TSDBPersistence tsdbPersistence = SpringContextUtil.getBean(TSDBPersistence.class);
    private final ExecutorService fixedThreadPool = Executors.newFixedThreadPool(1);
    // 实体关系表
    private static final DigitalTwinEntityRelationMapper entityRelationMapper = SpringContextUtil.getBean(DigitalTwinEntityRelationMapper.class);
    // 实体
    private static final DigitalTwinEntityMapper digitalTwinEntityMapper = SpringContextUtil.getBean(DigitalTwinEntityMapper.class);
    // 实体别名
    private static final DigitalTwinEntityAliasMapper aliasMapper = SpringContextUtil.getBean(DigitalTwinEntityAliasMapper.class);
    static final String NAME = "AIAgent";
    static final String DESCRIPTION = """
            AIAgent
               """;

    // 初始化LLM和Memory
    void initializeAgent() {

    }

    void updateMemory(String role, String content, Map<String, Object> otherArgs) {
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
//        if (digitalTwinEntityMapper.countByName(entityName) > 0) {
//            dataSet.addRow(buildResult(false, "entityName = " + entityName + " 已存在"));
//            return dataSet;
//        }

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
        if (!entity.getEntityName().equals(entityName)) {
            if (digitalTwinEntityMapper.countByNameUserId(entityName, entity.getUserId()) > 0) {
                dataSet.addRow(buildResult(false, "entityName = " + entityName + " 已存在"));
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

    @KLServiceDefinition(code = "getMcpConfig", name = "获取mcp配置信息", description = "获取mcp配置信息")
    @KLServiceResult(code = "result", name = "mcp配置信息", description = "mcp配置信息", dataType = "JSON_ARRAY")
    public JSONArray getMcpConfig(@KLServiceParameter(code = "entityCode", name = "实体编码", description = "实体编码", dataType = "STRING") String entityCode) {
        if (StringUtils.isEmpty(entityCode)) {
            log.error("实体code不能为空");
            throw StatusCodeException.error(StatusCode.E_INVALID_PARAM, "实体code不能为空");
        }

        LLMConfiguration configuration = llmConfigurationMapper.getConfigurationByEntityCode(entityCode);
        if (null == configuration) {
            log.warn("实体[{}]配置为空", entityCode);
            return new JSONArray();
        }

        String settingInfo = configuration.getSettingInfo();
        if (StrUtil.isEmpty(settingInfo)) {
            return new JSONArray();
        }

        try {
            DataSet dataSet = DataSet.fromJSON(new JSONObject(settingInfo));
            if (!dataSet.getFirstRow().has("mcp")){
                return null;
            }
            IBasicType<?, ?> iBasicType = dataSet.getFirstRow().get("mcp");
            return new JSONArray(iBasicType.getStringValue());
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @KLServiceDefinition(code = "cancelTask", name = "取消任务", description = "取消任务")
    @KLServiceResult(code = "result", name = "任务执行结果", description = "任务执行结果", dataType = "BOOLEAN")
    @Override
    public boolean cancelTask(
            @KLServiceParameter(code = "taskId", name = "任务id", description = "任务id", dataType = "STRING", extraInfos = {"isRequired:false"}) String taskId,
            @KLServiceParameter(code = "sessionId", name = "会话id", description = "会话id", dataType = "STRING", extraInfos = {"isRequired:true"}) String sessionId) {
        log.info("取消任务:{} {}", taskId, sessionId);

        String treadId = this.sessioThreadMap.get(sessionId);
        if (null != treadId) {
            this.threadCancelMap.put(treadId, true);
        }
        setAgentState(AgentState.IDLE);
        return true;
    }

    @KLServiceDefinition(code = "executeTaskBlock", name = "阻塞回复用户提问", description = "阻塞回复用户提问")
    @KLServiceResult(code = "result", name = "任务执行结果", description = "任务执行结果", dataType = "MONO")
    public Mono<String> executeTaskBlock(
            @KLServiceParameter(code = "task", name = "用户问题", description = "用户问题", dataType = "STRING", extraInfos = {"isRequired:true"}) String task,
            @KLServiceParameter(code = "userId", name = "用户id", description = "用户id", dataType = "STRING", extraInfos = {"isRequired:true"}) String userId,
            @KLServiceParameter(code = "sessionId", name = "会话id", description = "会话id", dataType = "STRING", extraInfos = {"isRequired:true"}) String sessionId) {
        log.info("执行任务:{}", task);

        if (!AgentState.IDLE.equals(getAgentState())) {
            log.error("AiAgent状态非空闲，请稍后再试");
            return Mono.just("AiAgent状态非空闲，请稍后再试");
        }

        LocalStoreInfo storeInfo = ThreadLocalUtil.getLocalStoreInfo();
        if (storeInfo == null) {
            log.error("线程工具中未存储实体信息，请检查程序");
            return Mono.just("线程工具中未存储实体信息，请检查程序");
        }

        LLMConfiguration llmConfiguration = llmConfigurationMapper.getConfigurationByEntityCode(storeInfo.getEntityCode());
        if (llmConfiguration == null || StringUtils.isBlank(llmConfiguration.getSettingInfo())) {
            log.error("实体[entityCode={}]配置表信息为空，请检查程序", ThreadLocalUtil.getEntityCode());
            return Mono.just(String.format("实体[entityCode=%s]配置表信息为空，请检查程序", ThreadLocalUtil.getEntityCode()));
        }

        // 获取缓存中的记忆
        Memory memory = memoryMap.computeIfAbsent(userId, k -> new Memory());
        List<QASingle> finalMemoryList = memory.getQASingles(sessionId, tsdbPersistence);
        QASingle qaSingle = new QASingle();
        qaSingle.addMessage(new Message().setContent(task).setRole("user"));
        try {
            DataSet settingInfo = DataSet.fromJSON(new JSONObject(llmConfiguration.getSettingInfo()));

            this.sessioThreadMap.put(sessionId, String.valueOf(Thread.currentThread().getId()));
            Object result = run(settingInfo, qaSingle);

            setAgentState(AgentState.IDLE);
            finalMemoryList.add(qaSingle);
            saveSession(task, userId, sessionId, finalMemoryList);
            if (result instanceof Boolean) {
                log.info("任务已取消 {}", task);
                return Mono.just("任务已取消");
            } else if (null != result) {
                return Mono.just(result.toString());
            }
            throw new RuntimeException("任务执行失败");
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

    }

    protected void saveSession(String task, String userId, String sessionId, List<QASingle> finalMemoryList) {
        try {
            // openTSDB 存储
            TSDBLlmSaveDto t = new TSDBLlmSaveDto();
            // 将用户提问保存至记忆（user）
            t.setSessionId("llmChatHistory_" + sessionId.trim());
            t.setAbilityCode(ThreadLocalUtil.getAbilityCode());

            // 会话列表
            LLMChat llmChat = llmChatMapper.getLLMChatByUserAndSessionId(userId, sessionId);
            if (llmChat == null && !finalMemoryList.isEmpty()) {
                llmChat = new LLMChat();
                DateTime dateTime = DateUtil.date();
                llmChat.setId(idWorker.nextId() + "").setUserId(userId).setSessionId(sessionId)
                        .setChatName(task.substring(0, Math.min(task.length(), 50)))
                        .setChatContent(finalMemoryList.get(finalMemoryList.size() - 1).generateSummary())
                        .setEntityCode(ThreadLocalUtil.getEntityCode())
                        .setCreateTime(dateTime).setUpdateTime(dateTime);
                llmChatMapper.insert(llmChat);
                log.warn("记录会话{}", JSON.toJSONString(llmChat));
            }

            t.setContent(objectMapper.writeValueAsString(finalMemoryList));
            tsdbPersistence.saveLlmChatHistory(t);
        } catch (Exception e) {
            log.error("保存会话失败,e={}", e);
        }
    }

    @KLServiceDefinition(code = "listAllTools", name = "查询工具列表(含内置工具)", description = "查询工具列表(含内置工具)")
    @KLServiceResult(code = "result", name = "result", description = "true", dataType = "JSON")
    public JSONObject listAllTools(
            @KLServiceParameter(code = "entityCode", name = "entityCode", dataType = "STRING", extraInfos = {"isRequired: true"}) String entityCode
    ) {
        JSONObject jsonObject = super.listAllTools(entityCode);
        Map<String, List<McpSchema.Tool>> toolsMap = this.thirdPartyTools(entityCode);
        for (String key : toolsMap.keySet()) {
            List<McpSchema.Tool> tools = toolsMap.get(key);
            jsonObject.put(key, tools);
        }
        return jsonObject;
    }

    @KLServiceDefinition(code = "listTools", name = "查询工具列表", description = "查询工具列表")
    @KLServiceResult(code = "result", name = "result", description = "true", dataType = "LIST_TOOLS_RESULT")
    @Override
    public McpSchema.ListToolsResult listTools(
            @KLServiceParameter(code = "entityCode", name = "entityCode", dataType = "STRING", extraInfos = {"isRequired: true"}) String entityCode,
            @KLServiceParameter(code = "userId", name = "userId", dataType = "STRING") String userId) {
        McpSchema.ListToolsResult listToolsResult = super.listTools(entityCode, userId);
        Map<String, List<McpSchema.Tool>> toolsMap = thirdPartyTools(entityCode);
        if (!toolsMap.isEmpty()) {
            toolsMap.values().forEach(list -> listToolsResult.tools().addAll(list));
        }
        return listToolsResult;
    }

    private Map<String, List<McpSchema.Tool>> thirdPartyTools(String entityCode) {
        Map<String, List<McpSchema.Tool>> toolsMap = new HashMap<>();
        JSONArray mcps = getMcpConfig(entityCode);
        if (mcps == null) {
            return toolsMap;
        }

        CountDownLatch count = new CountDownLatch(1);
        fixedThreadPool.execute(() -> {
            for (Object mcp : mcps) {

                JSONObject jsonObject = (JSONObject) mcp;
                String code = jsonObject.getString("code");
                var transport = new WebFluxSseClientTransport(WebClient.builder().baseUrl(jsonObject.getString("url")));
                try (var client = McpClient.sync(transport).build()) {
                    client.initialize();

                    // List and demonstrate tools
                    client.ping();

                    McpSchema.ListToolsResult toolsList = client.listTools();
                    List<McpSchema.Tool> tools = new ArrayList<>();
                    toolsList.tools().forEach(tool -> {
                        tools.add(new McpSchema.Tool(code + "#" + tool.name(), tool.description(), tool.inputSchema()));
                    });
                    toolsMap.put(code, tools);
                    client.closeGracefully();
                } catch (Exception e) {
                    log.error("Error", e);
                }
            }
            count.countDown();
        });

        try {
            boolean ignore = count.await(15, TimeUnit.SECONDS);

            return toolsMap; // Return the future
        } catch (InterruptedException e) {
            log.error("Error", e);
            return toolsMap;
        }
    }

//    @Nullable
//    private JSONArray getMcps(String entityCode) {
//        LLMConfiguration configuration = llmConfigurationMapper.getConfigurationByEntityCode(entityCode);
//        if (null == configuration || null == configuration.getSettingInfo()) {
//            log.error("实体[entityCode={}]配置表信息为空，请检查程序", entityCode);
//            return null;
//        }
//
//        try {
//            DataSet settingInfo = DataSet.fromJSON(new JSONObject(configuration.getSettingInfo()));
//            return (JSONArray) settingInfo.getFirstRow().getValue("mcp");
//        } catch (Exception e) {
//            throw new RuntimeException(e);
//        }
//    }

    @KLServiceDefinition(code = "executeTool", name = "执行工具", description = "执行工具")
    @KLServiceResult(code = "result", name = "工具执行结果", description = "工具执行结果", dataType = "CALL_TOOL_RESULT")
    @Override
    public McpSchema.CallToolResult executeTool(
            @KLServiceParameter(code = "entityCode", name = "entityCode", dataType = "STRING", extraInfos = {"isRequired: true"}) String entityCode,
            @KLServiceParameter(code = "toolCode", name = "toolCode", dataType = "STRING", extraInfos = {"isRequired: true"}) String toolCode,
            @KLServiceParameter(code = "params", name = "params", dataType = "MAP") Map<String, Object> params
//            , @KLServiceParameter(code = "mcpCode", name = "mcpCode", dataType = "STRING", extraInfos = {"isRequired: true"}) String mcpCode
    ) throws Exception {
        McpSchema.ListToolsResult superListToolsResult = super.listTools(ThreadLocalUtil.getEntityCode(), null);
        if (null != superListToolsResult) {
            boolean superMatch = superListToolsResult.tools().stream().anyMatch(tool -> tool.name().equalsIgnoreCase(toolCode));
            if (superMatch) {
                return super.executeTool(entityCode, toolCode, params);
            }
        }

        CountDownLatch count = new CountDownLatch(1);
        AtomicReference<McpSchema.CallToolResult> result = new AtomicReference<>();
        JSONArray mcps = getMcpConfig(entityCode);
        if (null == mcps){
            return new McpSchema.CallToolResult("没有该mcp服务", true);
        }
        fixedThreadPool.execute(() -> {
            for (Object obj : mcps) {
                JSONObject jsonObject = (JSONObject) obj;
                var transport = new WebFluxSseClientTransport(WebClient.builder().baseUrl(jsonObject.getString("url")));
                try (var client = McpClient.sync(transport).build()) {
                    client.initialize();

                    // List and demonstrate tools
                    client.ping();

                    McpSchema.ListToolsResult toolsList = client.listTools();
                    if (toolsList.tools().stream().anyMatch(tool -> tool.name().equalsIgnoreCase(toolCode))) {
                        McpSchema.CallToolResult callToolResult = client.callTool(new McpSchema.CallToolRequest(toolCode,
                                params));

                        result.set(callToolResult);
                        break;
                    }
                } catch (Exception e) {
                    log.error("Error", e);
                }
            }
        });

        try {
            var ignore = count.await(15, TimeUnit.SECONDS);
            return result.get(); // Return the future
        } catch (InterruptedException e) {
            log.error("Error", e);
            return new McpSchema.CallToolResult("", true);
        }
        /*McpSchema.ListToolsResult superListToolsResult = super.listTools(ThreadLocalUtil.getEntityCode(), null);
        if (null != superListToolsResult) {
            boolean superMatch = superListToolsResult.tools().stream().anyMatch(tool -> tool.name().equalsIgnoreCase(toolCode));
            if (superMatch) {
                return super.executeTool(entityCode, toolCode, params, mcpCode);
            }
        }

        CountDownLatch count = new CountDownLatch(1);
        AtomicReference<McpSchema.CallToolResult> result = new AtomicReference<>();
        JSONArray mcps = getMcpConfig(entityCode);
        if (mcps.isEmpty()) {
            return McpSchema.CallToolResult.builder().isError(true).build();
        }
        JSONObject currentMcp = null;
        for (Object mcp : mcps) {
            JSONObject jsonObject = (JSONObject) mcp;
            if (mcpCode.equals(jsonObject.getString("code"))) {
                currentMcp = jsonObject;
                break;
            }
        }

        if (null == currentMcp) {
            return McpSchema.CallToolResult.builder().isError(true).build();
        }
        JSONObject finalCurrentMcp = currentMcp;
        fixedThreadPool.execute(() -> {
            var transport = new WebFluxSseClientTransport(WebClient.builder().baseUrl(finalCurrentMcp.getString("url")));
            try (var client = McpClient.sync(transport).build()) {
                client.initialize();

                // List and demonstrate tools
                client.ping();

                McpSchema.CallToolResult callToolResult = client.callTool(new McpSchema.CallToolRequest(toolCode,
                        params));

                result.set(callToolResult);
            } catch (Exception e) {
                log.error("Error", e);
            }
        });

        try {
            var ignore = count.await(15, TimeUnit.SECONDS);
            return result.get(); // Return the future
        } catch (InterruptedException e) {
            log.error("Error", e);
            return new McpSchema.CallToolResult("", true);
        }*/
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
            if (!AgentState.IDLE.equals(getAgentState())) {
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

            // 获取缓存中的记忆
            Memory memory = memoryMap.computeIfAbsent(userId, k -> new Memory());
            List<QASingle> finalMemoryList = memory.getQASingles(sessionId, tsdbPersistence);
            QASingle qaSingle = new QASingle();
            qaSingle.addMessage(new Message().setContent(task).setRole("user"));
            eventSink.tryEmitNext("开始处理您的任务...\\n");
            final LocalStoreInfo localStoreInfo = ThreadLocalUtil.getLocalStoreInfo();

            executorService.execute(() -> {
                this.sessioThreadMap.put(sessionId, String.valueOf(Thread.currentThread().getId()));
                try {
                    ThreadLocalUtil.setLocalStoreInfo(localStoreInfo);
                    DataSet settingInfo = DataSet.fromJSON(new JSONObject(llmConfiguration.getSettingInfo()));
                    Object result = run(settingInfo, qaSingle);
                    if (result instanceof Boolean) {
                        log.info("任务已取消 {}", task);
                    } else if (result != null) {
                        eventSink.tryEmitNext(result.toString().replace("\n", "\\n"));
                        eventSink.tryEmitComplete();
                    }
                } catch (Exception e) {
                    log.error("reAct出错", e);
                    interruptExecutionReturn(eventSink, "reAct出错\\n", sessionId);
                }

                setAgentState(AgentState.IDLE);

                try {
                    finalMemoryList.add(qaSingle);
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

    public void interruptExecutionReturn(Sinks.Many<String> sink, String msg, String sessionId) {
        setAgentState(AgentState.IDLE);
        String threadId = this.sessioThreadMap.remove(sessionId);
        if (null != threadId) {
            this.threadCancelMap.remove(threadId);
        }
        if (null != sink) {
            sink.tryEmitNext(msg);
            sink.tryEmitComplete();
        }
        log.warn("任务处理中断结束，智能体置为空闲状态。");
    }

    Object run(DataSet settingInfo, QASingle qaSingle) {
        setAgentState(AgentState.RUNNING);
        // 系统提示词
        Message systemMessage = createMessage("system", settingInfo, "systemPrompt");
        // VLLM数据源
        IBasicType<?, ?> vllmDatasource = settingInfo.getData().getRowValue("vllmDatasource");
        if (null == vllmDatasource) {
            log.error("实体[entityCode={}]配置表未配置数据源", ThreadLocalUtil.getEntityCode());
            throw StatusCodeException.error(StatusCode.E_NOT_FOUND, String.format("实体[entityCode=%s}]配置表未配置数据源", ThreadLocalUtil.getEntityCode()));
        }

        String llmCode = vllmDatasource.getStringValue();
        DigitalSystem<?> llmDigitalSystem = DigitalSystemManager.getInstance().getEntity(llmCode);
        if (llmDigitalSystem == null) {
            log.error("数据源实例[id={}]不存在", llmCode);
            throw StatusCodeException.error(StatusCode.E_NOT_FOUND, String.format("数据源实例[id=%s]不存在", llmCode));
        }

        List<Message> allMessages = new ArrayList<>();
        allMessages.add(systemMessage);
        allMessages.add(qaSingle.getLastMessage());
        DataSet dataSet;
        try {
            KVCollection params = new KVCollection();
            params.setStringValue("content", JSON.toJSONString(allMessages));

            if (this.threadCancelMap.getOrDefault(String.valueOf(Thread.currentThread().getId()), false)) {
                log.info("任务已取消");
                return true;
            }

            dataSet = (DataSet) llmDigitalSystem.executeService("chatNoStreamOrigin", params);

            if (this.threadCancelMap.getOrDefault(String.valueOf(Thread.currentThread().getId()), false)) {
                log.info("任务已取消");
                return true;
            }

            if (dataSet == null) {
                throw new IllegalStateException("大模型返回数据集为空");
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

            return choice.optJSONObject("message").optString("content");
        } catch (Exception e) {
            log.error("请求大模型错误", e);
            throw StatusCodeException.error(StatusCode.E_SERVICE_UNAVAILABLE, "请求大模型错误", e);
        }

    }

    protected Message createMessage(String role, DataSet settingInfo, String sign) {
        IBasicType<?, ?> prompt = settingInfo.getData().getRowValue(sign);
        return new Message().setRole(role).setContent(prompt != null ? prompt.getStringValue() : "");
    }

    /**
     * 发送订阅通知数据
     *
     * @param request
     * @param task
     * @param userId
     * @param sessionId
     */
    @Override
    public boolean sendPushNotification(PushNotificationConfig request, String task, String userId, String sessionId) {

        return true;
    }

    /**
     * 接收订阅通知数据
     *
     * @param taskId
     * @param task
     * @param userId
     * @param sessionId
     */
    @Override
    public void receivePushNotification(String taskId, String task, String userId, String sessionId) {

    }

    /**
     * 重新订阅任务
     *
     * @param task
     * @param userId
     * @param sessionId
     * @return
     */
    @Override
    public Flux<String> resubscribe(String task, String userId, String sessionId) {
        return null;
    }

    /**
     * 获取A2A信息
     *
     * @return
     */
    @KLServiceDefinition(code = "agentCard", name = "获取智能体信息", description = "获取智能体信息")
    @KLServiceResult(code = "result", name = "智能体描述信息", description = "智能体描述信息", dataType = "STRING")
    @Override
    public AgentCard getAgentCard() {
        AgentCapabilities capabilities = new AgentCapabilities();
        AgentSkill skill = AgentSkill.builder()
                .id(NAME)
                .name(NAME)
                .description(DESCRIPTION)
                .tags(List.of("操作回放", "将用户操作录制步骤回放"))
                .examples(Collections.singletonList("将文件a作为附件发送邮件"))
                .inputModes(Collections.singletonList("text"))
                .outputModes(Collections.singletonList("text"))
                .build();
        AgentCard agentCard = new AgentCard();
        agentCard.setName(NAME);
        agentCard.setDescription(DESCRIPTION);
        agentCard.setUrl("http://127.0.0.1:7667/kunlun/dt/api/entity/MagicAgent/Services/【方法名】");
        agentCard.setVersion("1.0.0");
        agentCard.setCapabilities(capabilities);
        agentCard.setSkills(Collections.singletonList(skill));
        return agentCard;
    }

    /**
     * 获取任务状态
     *
     * @param taskId
     * @param historyLength
     * @return
     */
    @Override
    public Task getTask(String taskId, Integer historyLength) {
        log.info("Getting task {}", taskId);

        return null;
    }

    private KVCollection buildResult(final boolean status, final String msg) {
        final KVCollection result = new KVCollection();
        result.put("status", new BasicBoolean(status));
        result.put("message", new BasicString(msg));
        return result;
    }

}
