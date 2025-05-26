package com.zb.kl.kldtskeleton.skeleton.agent;

import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.zb.kl.kldtcommons.common.Constant;
import com.zb.kl.kldtcommons.common.exceptions.StatusCode;
import com.zb.kl.kldtcommons.common.exceptions.StatusCodeException;
import com.zb.kl.kldtcommons.entity.DigitalTwinEntity;
import com.zb.kl.kldtcommons.entity.LLMConfiguration;
import com.zb.kl.kldtcommons.entity.MagicAgentUserTools;
import com.zb.kl.kldtcommons.entity.vo.MagicAgentUserToolsVo;
import com.zb.kl.kldtcommons.utils.SnowflakeIdWorker;
import com.zb.kl.kldtmetadata.a2a.domain.entity.AgentCapabilities;
import com.zb.kl.kldtmetadata.a2a.domain.entity.AgentCard;
import com.zb.kl.kldtmetadata.a2a.domain.entity.AgentSkill;
import com.zb.kl.kldtmetadata.metadata.annotations.KLDigitalTwin;
import com.zb.kl.kldtmetadata.metadata.annotations.KLServiceDefinition;
import com.zb.kl.kldtmetadata.metadata.annotations.KLServiceParameter;
import com.zb.kl.kldtmetadata.metadata.annotations.KLServiceResult;
import com.zb.kl.kldtmetadata.types.DataSet;
import com.zb.kl.kldtmetadata.types.basictypes.APIResponse;
import com.zb.kl.kldtmetadata.types.basictypes.BasicBoolean;
import com.zb.kl.kldtmetadata.types.basictypes.BasicString;
import com.zb.kl.kldtmetadata.types.collections.KVCollection;
import com.zb.kl.kldtmetadata.utils.DataSchemaDefinitionFactory;
import com.zb.kl.kldtmetadata.utils.DataSetInstanceFactory;
import com.zb.kl.kldtskeleton.aitools.utils.MagicAgentToolUtils;
import com.zb.kl.kldtskeleton.common.PageInfo;
import com.zb.kl.kldtskeleton.entity.LocalStoreInfo;
import com.zb.kl.kldtskeleton.managers.DigitalTwinManager;
import com.zb.kl.kldtskeleton.mapper.DigitalTwinEntityMapper;
import com.zb.kl.kldtskeleton.mapper.MagicAgentUserToolsMapper;
import com.zb.kl.kldtskeleton.skeleton.DigitalTwin;
import com.zb.kl.kldtskeleton.skeleton.agent.toolservice.IMagicAgentUserToolsService;
import com.zb.kl.kldtskeleton.utils.DigitalEntityReserver;
import com.zb.kl.kldtskeleton.utils.SpringContextUtil;
import com.zb.kl.kldtskeleton.utils.ThreadLocalUtil;
import io.modelcontextprotocol.spec.McpSchema;
import lombok.AccessLevel;
import lombok.experimental.Accessors;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.json.JSONObject;
import java.util.*;

/**
 * MagicAgent智能体提供的服务
 * 接口说明见：https://docs.qq.com/sheet/DWFZCdE94T1FOQktQ?electronTabTitle=%E6%99%BA%E8%83%BD%E4%BD%93%E5%B9%B3%E5%8F%B0%E6%8E%A5%E5%8F%A3&isOfflineNewFileFlag=true&tab=y77dy9
 * 获取该实例方法：MagicAgent magicAgent = (MagicAgent) DigitalTwinManager.getInstance().getEntity("MagicAgent");
 */
/*@Lazy
@Component*/
@Slf4j
@Accessors(chain = true)
@FieldDefaults(level = AccessLevel.PRIVATE)
@KLDigitalTwin(code = "MagicAgent", name = "MagicAgent", description = "MagicAgent")
public class MagicAgent extends ToolAgent {

    private static final String STATUS = "status";
    private static final String MESSAGE = "message";
    // 雪花算法
    private final SnowflakeIdWorker idWorker = new SnowflakeIdWorker(1, 3);
    private static final IMagicAgentUserToolsService magicAgentUserToolsService = SpringContextUtil.getBean(IMagicAgentUserToolsService.class);
    private static final DigitalTwinEntityMapper digitalTwinEntityMapper = SpringContextUtil.getBean(DigitalTwinEntityMapper.class);
    private final ObjectMapper objectMapper = new ObjectMapper();

    static final String NAME = "MagicAgent";
    static final String DESCRIPTION = """
                  将本地电脑上录制的鼠标和键盘的操作进行回放执行,可传递参数,将录制的点击事件、输入内容修改后作为参数传入,通过计算机视觉将修改的参数执行,
                  如录制时输入的内容为aaa,参数传递的是bbb，则回放执行时会输入bbb
             """;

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
     * 获取智能体卡片信息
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
     * magic agent执行
     * @param parms
     * @return
     * @throws Exception
     */
    @KLServiceDefinition(code = "execute", name = "执行智能体", description = "执行智能体")
    @KLServiceResult(code = "result", name = "执行结果:true or false", description = "true", dataType = "BOOLEAN")
    public Boolean execute(
            @KLServiceParameter(code = "parms", name = "执行参数", description = "如:{\"toolId\":\"12\",\"par\":\"click\",\"val\":\"kl-dt-models\",\"dsc\":\"点击事件\"}", dataType = "JSON", extraInfos = {"isRequired: true"}) JSONObject parms
    ) throws Exception {
        return MagicAgentToolUtils.invokeMagicAgentToolEnhanced(parms);
    }

    @KLServiceDefinition(code = "checkToolExistsByEntityCodeAndToolName", name = "校验工具是否存在", description = "通过实体code和工具名称校验工具是否存在")
    @KLServiceResult(code = "result", name = "", description = "true", dataType = "APIResponse")
    public APIResponse<Boolean> checkToolExistsByEntityCodeAndToolName(
            @KLServiceParameter(code = "entityCode", name = "entityCode", dataType = "STRING", extraInfos = {"isRequired: true"}) String entityCode,
            @KLServiceParameter(code = "toolName", name = "toolName", dataType = "STRING", extraInfos = {"isRequired: true"}) String toolName
    ) throws Exception {
        log.info("checkToolExistsByEntityCodeAndToolName入参为:entityCode={},toolName={}", entityCode, toolName);
        return APIResponse.success(magicAgentUserToolsService.checkToolExistsByEntityCodeAndToolName(entityCode, toolName));
    }

    /**
     *
     * {"code":0,"data":{"filename":"logs/events4.log","name":"测试_0516","description":"测试_0516","id":4,"category":"组合场景","params":"[{\"par\": \"input\", \"val\": \"SELECT * from m_dict\", \"name\": \"输入SQL\", \"action\": \"key\", \"dsc\": \"输入要执行的SQL\"}]"},"message":"请求成功！"}
     */
    @KLServiceDefinition(code = "saveMagicAgentUserTool", name = "保存用户制作的工具集", description = "保存用户制作的工具集")
    @KLServiceResult(code = "result", name = "", description = "true", dataType = "APIResponse")
    public APIResponse<String> saveMagicAgentUserTool(
            @KLServiceParameter(code = "userId", name = "userId", dataType = "STRING") String userId,
            @KLServiceParameter(code = "entityCode", name = "entityCode", dataType = "STRING") String entityCode,
            @KLServiceParameter(code = "toolId", name = "toolId", dataType = "STRING") String toolId,
            @KLServiceParameter(code = "toolName", name = "toolName", dataType = "STRING") String toolName,
            @KLServiceParameter(code = "toolDesc", name = "toolDesc", dataType = "STRING") String toolDesc,
            @KLServiceParameter(code = "toolType", name = "toolType", dataType = "STRING") String toolType,
            @KLServiceParameter(code = "serviceType", name = "serviceType", dataType = "STRING") String serviceType,
            @KLServiceParameter(code = "toolCategory", name = "toolCategory", dataType = "STRING") String toolCategory,
            @KLServiceParameter(code = "toolParms", name = "toolParms", dataType = "STRING") String toolParms
    ) {
        MagicAgentUserToolsVo vo = MagicAgentUserToolsVo.builder()
                .userId(userId)
                .entityCode(entityCode)
                .toolId(toolId)
                .toolName(toolName)
                .toolDesc(toolDesc)
                .toolType(toolType)
                .serviceType(serviceType)
                .toolCategory(toolCategory)
                .toolParms(toolParms)
                .build();

        log.info("MagicAgent.saveMagicAgentUserTool:保存MagicAgentUserTools的请求参数为:{}", JSON.toJSON(vo));
        return magicAgentUserToolsService.saveMagicAgentUserTool(vo);
    }

    @KLServiceDefinition(code = "findToolsPageByEntiyCodeAndUserId", name = "通过实体code和用户id查询工具列表，分页", description = "通过实体code和用户id查询工具列表，分页")
    @KLServiceResult(code = "result", name = "", description = "true", dataType = "APIResponse")
    public APIResponse<PageInfo<MagicAgentUserToolsVo>> findToolsPageByEntiyCodeAndUserId(
            @KLServiceParameter(code = "entityCode", name = "entityCode", dataType = "STRING", extraInfos = {"isRequired: true"}) String entityCode,
            @KLServiceParameter(code = "userId", name = "userId", dataType = "STRING", extraInfos = {"isRequired: true"}) String userId,
            @KLServiceParameter(code = "pageNo", name = "pageNo", dataType = "LONG", extraInfos = {"isRequired: true"}) Long pageNo,
            @KLServiceParameter(code = "pageSize", name = "pageSize", dataType = "LONG", extraInfos = {"isRequired: true"}) Long pageSize
    ) throws Exception {
        log.info("MagicAgent.findToolsPageByEntiyCodeAndUserId入参为:entityCode={},userId={},pageNo={},pageSize={}", entityCode, userId, pageNo, pageSize);
        return APIResponse.success(magicAgentUserToolsService.findToolsPageByEntiyCodeAndUserId(entityCode, userId, pageNo, pageSize));
    }

    @KLServiceDefinition(code = "updateMagicAgentUserToolByToolCode", name = "通过工具集code更新工具", description = "通过工具集code更新工具")
    @KLServiceResult(code = "result", name = "", description = "true", dataType = "APIResponse")
    public APIResponse<String> updateMagicAgentUserToolByToolCode(
          @KLServiceParameter(code = "toolCode", name = "toolCode", dataType = "STRING", extraInfos = {"isRequired: false"}) String toolCode,
          @KLServiceParameter(code = "toolName", name = "toolName", dataType = "STRING", extraInfos = {"isRequired: false"}) String toolName,
          @KLServiceParameter(code = "toolDesc", name = "toolDesc", dataType = "STRING", extraInfos = {"isRequired: false"}) String toolDesc
    ) {
        MagicAgentUserToolsVo vo = MagicAgentUserToolsVo.builder()
                .toolCode(toolCode)
                .toolName(toolName)
                .toolDesc(toolDesc)
                .build();
        log.info("MagicAgent.updateMagicAgentUserToolByToolCode的请求参数为:{]", JSON.toJSON(vo));
        return magicAgentUserToolsService.updateMagicAgentUserToolByToolCode(vo);
    }

    @KLServiceDefinition(code = "deleteMagicAgentUserToolsByToolCodes", name = "通过多个工具code批量删除工具", description = "通过多个工具code批量删除工具")
    @KLServiceResult(code = "result", name = "", description = "true", dataType = "APIResponse")
    public APIResponse<String> deleteMagicAgentUserToolsByToolCodes(
            @KLServiceParameter(code = "toolCodes", name = "工具code集合", dataType = "STRING_ARRAY", extraInfos = {"isRequired: false"},
            description = "[\"magicAgentTool_dca95a9b-9076-4fc2-9288-c4fba203f564\",\"magicAgentTool_dca95a9b-9076-4fc2-9288-144748774874\"]")
            List<String> request) {
        List<String> vo = this.objectMapper.convertValue(request, new TypeReference<>() {});
        log.info("MagicAgent.deleteMagicAgentUserToolsByToolCodes的请求参数为:{]", request);
        return magicAgentUserToolsService.deleteMagicAgentUserToolsByToolCodes(vo);
    }

    /**
     * 调用MagicAgent服务的入口方法,包含:开始录制、暂停录制、设置参数、恢复录制、停止录制
     * @param method
     * @param jsonParam
     * @return
     */
    @KLServiceDefinition(code = "invokeMagicDesk", name = "调用MagicDesk服务的入口方法", description = "调用MagicDesk服务的入口方法,包含:开始录制、暂停录制、设置参数、恢复录制、停止录制")
    @KLServiceResult(code = "result", name = "", description = "true", dataType = "APIResponse")
    public APIResponse<JSONObject> invokeMagicDesk(
            @KLServiceParameter(code = "method", name = "method", dataType = "STRING", extraInfos = {"isRequired: true"}) String method,
            @KLServiceParameter(code = "jsonParam", name = "jsonParam", dataType = "JSON", extraInfos = {"isRequired:false"},
            description = "{\"action\":\"key\",\"name\":\"输入SQL\",\"par\":\"input\",\"val\":\"SELECT * from m_dict\",\"dsc\":\"输入要执行的SQL\",\"timestamp\":\"2025-03-29T02:11:05.407Z\"}")
            JSONObject jsonParam) {
        log.info("MagicAgent.invokeMagicDesk的请求参数为:method={},jsonParam={}", method, jsonParam);
        APIResponse<JSONObject> jsonObjectAPIResponse = magicAgentUserToolsService.invokeMagicDesk(method, jsonParam);
        return jsonObjectAPIResponse;
    }

    /**
     * @return
     * {"code":0,"success":true,"failed":false,"msg":"请求成功！","data":{"tools":[{"name":"修改word样式和格式","description":"修改word样式和格式","inputSchema":{"type":"object","properties":{},"required":[],"additionalProperties":true}},{"name":"新建word3","description":"桌面上新建word文档","inputSchema":{"type":"object","properties":{},"required":[],"additionalProperties":true}},{"name":"25.5.14工具","description":"这是工具描述","inputSchema":{"type":"object","properties":{},"required":[],"additionalProperties":true}},{"name":"写日报","description":"打开word，写日报","inputSchema":{"type":"object","properties":{"in2":{"description":"本周日均流量","type":"string"},"in1":{"description":"每日最大流量值","type":"string"}},"required":[],"additionalProperties":true}},{"name":"564","description":"6","inputSchema":{"type":"object","properties":{},"required":[],"additionalProperties":true}},{"name":"烟灰缸","description":"刚刚","inputSchema":{"type":"object","properties":{},"required":[],"additionalProperties":true}},{"name":"2211","description":"2221","inputSchema":{"type":"object","properties":{},"required":[],"additionalProperties":true}},{"name":"发送工时报告","description":"发送工时报告","inputSchema":{"type":"object","properties":{},"required":[],"additionalProperties":true}}]}}
     */
    @KLServiceDefinition(code = "listTools", name = "查询工具列表", description = "查询工具列表")
    @KLServiceResult(code = "result", name = "result", description = "true", dataType = "LIST_TOOLS_RESULT")
    @Override
    public McpSchema.ListToolsResult listTools(
            @KLServiceParameter(code = "entityCode", name = "entityCode", dataType = "STRING", extraInfos = {"isRequired: true"}) String entityCode,
            @KLServiceParameter(code = "userId", name = "userId", dataType = "STRING") String userId
    ) {

        List<McpSchema.Tool> allToolsList = new ArrayList<>();

        //查询上级的工具列表
        McpSchema.ListToolsResult superListTools = super.listTools(entityCode, null);
        if (superListTools != null){
            allToolsList.addAll(superListTools.tools());
        }

        //根据实体code和用户id查询工具
        List<MagicAgentUserTools> magicAgentUserToolsList = SpringContextUtil.getBean(MagicAgentUserToolsMapper.class).selectByEntityCodeAndUserId(entityCode, userId);

        List<McpSchema.Tool> magicAgentTools = new ArrayList<>();
        for (MagicAgentUserTools magicAgentUserTools : magicAgentUserToolsList) {
            String toolCode = magicAgentUserTools.getToolCode();
            String toolId = magicAgentUserTools.getToolId();
            //工具name
            String toolName = magicAgentUserTools.getToolName();
            //工具description
            String toolDescription = magicAgentUserTools.getToolDesc();
            /**
             * 工具参数:[{\"par\":\"click\",\"val\":\"kl-dt-models\",\"dsc\":\"点击事件\"},{\"par\":\"input\",\"val\":\"select * from m_dict\",\"dsc\":\"输入SQL\"}]
             * 其中par是properties中的key,type都是string,dsc是properties中的description
             */
            String toolParms = magicAgentUserTools.getToolParms();

            // 添加 toolParms 非空判断
            List<Map<String, String>> parameters = null;
            if (toolParms != null && !toolParms.isEmpty()) {
                parameters = JSON.parseObject(toolParms, List.class);
            } else {
                parameters = new ArrayList<>();
            }

            // 构建 inputSchema
            McpSchema.JsonSchema inputSchema = buildInputSchema(parameters);

            // 创建 MCP Tool 对象并加入列表
            McpSchema.Tool tool = new McpSchema.Tool(toolId, toolDescription, inputSchema);
            magicAgentTools.add(tool);
        }

        allToolsList.addAll(magicAgentTools);

        // 将 ListToolsResult 转换为 JSON 格式
        return new McpSchema.ListToolsResult(allToolsList, null);
    }

    private McpSchema.JsonSchema buildInputSchema(List<Map<String, String>> parameters) {
        Map<String, Object> properties = new HashMap<>();

        for (Map<String, String> param : parameters) {
            String paramName = param.get("par");
            //String paramValue = param.get("val");
            String paramDescription = param.get("dsc");

            // McpSchema.JsonSchema
            Map<String, Object> propertySchema = new HashMap<>();
            propertySchema.put("type", "string");
            propertySchema.put("description", paramDescription);
            //propertySchema.put("default", paramValue); // 设置默认值

            properties.put(paramName, propertySchema);
        }

        return new McpSchema.JsonSchema("object", properties, Collections.emptyList(), true);
    }



    /**
     *
     * @param toolCode
     * @param params
     * @return
     */
    @KLServiceDefinition(code = "executeTool", name = "查询工具列表", description = "查询工具列表")
    @KLServiceResult(code = "result", name = "工具执行结果", description = "工具执行结果", dataType = "CALL_TOOL_RESULT")
    @Override
    public McpSchema.CallToolResult executeTool(
            @KLServiceParameter(code = "entityCode", name = "entityCode", dataType = "STRING", extraInfos = {"isRequired: true"}) String entityCode,
            @KLServiceParameter(code = "toolCode", name = "toolCode", dataType = "STRING", extraInfos = {"isRequired: true"}) String toolCode,
            @KLServiceParameter(code = "params", name = "params", dataType = "MAP") Map<String, Object> params
    ) throws Exception {
        McpSchema.CallToolResult result;
        try {
            //先查询上级是否有该工具，有的话调用父类的executeTool
            McpSchema.ListToolsResult superListToolsResult = super.listTools(entityCode, null);
            if (null != superListToolsResult) {
                boolean superMatch = superListToolsResult.tools().stream().anyMatch(tool -> tool.name().equalsIgnoreCase(toolCode));
                if (superMatch) {
                    return super.executeTool(entityCode, toolCode, params);
                }
            }

            //@KLServiceParameter(code = "parms", name = "执行参数", description = "如:{\"toolId\":\"12\",\"par\":\"click\",\"val\":\"kl-dt-models\",\"dsc\":\"点击事件\"}", dataType = "JSON", extraInfos = {"isRequired: true"}) JSONObject parms
            JSONObject jsonObject = new JSONObject();
            // 先放入 toolId
            jsonObject.put("toolId", toolCode);

            // 遍历 params，平铺到顶层
            if (params != null){
                for (Map.Entry<String, Object> entry : params.entrySet()) {
                    String key = entry.getKey();
                    Object value = entry.getValue();
                    jsonObject.put(key, value);
                }
            }
            if (this.execute(jsonObject)){
                return new McpSchema.CallToolResult("执行成功", false);
            }
        } catch (Exception e) {
            log.error("MagicAgent.executeTool执行异常,e={}", e);
            throw new RuntimeException(e);
        }
        return new McpSchema.CallToolResult("执行失败", true);
    }

    public DigitalTwin verificationData(String entityName, String entityCode, String twinCode) {
        if (StringUtils.isEmpty(entityName)) {
            throw new RuntimeException("addOrganizationEntity entityName 参数不能为null");
        }
        if (StringUtils.isEmpty(entityCode)) {
            throw new RuntimeException("addOrganizationEntity entityCode 参数不能为null");
        }
        if (StringUtils.isEmpty(twinCode)) {
            throw new RuntimeException("addOrganizationEntity twinCode 参数不能为null");
        }
//        if (StringUtils.isEmpty(abilityCode)) {
//            throw new RuntimeException("addOrganizationEntity abilityCode 参数不能为null");
//        }
        DigitalTwin digitalTwin = DigitalTwinManager.getInstance().getEntity(twinCode);
        if (null == digitalTwin) {
            log.error("没有当前孪生体 {}", twinCode);
            throw new RuntimeException("没有当前孪生体 " + twinCode);
        }
        return digitalTwin;
    }

    private KVCollection buildResult(final boolean status, final String msg) {
        final KVCollection result = new KVCollection();
        result.put(STATUS, new BasicBoolean(status));
        result.put(MESSAGE, new BasicString(msg));
        return result;
    }

    /**
     * 设置实体与组织双向关系
     * @param parentOrgEntityList
     * @param digitalTwin
     * @param abilityCode
     * @param twinCode
     * @param entityCode
     * @throws Exception
     */
    public static void setEntityRelation(List<DigitalTwinEntity> parentOrgEntityList, DigitalTwin digitalTwin, String abilityCode, String twinCode, String entityCode) throws Exception {
        if (!parentOrgEntityList.isEmpty()) {
            DigitalTwin orgDigitalTwin;
            if (StringUtils.equals(Constant.ORGANIZATION, digitalTwin.getCode())) {
                orgDigitalTwin = digitalTwin;
            } else {
                orgDigitalTwin = DigitalTwinManager.getInstance().getEntity(Constant.ORGANIZATION);
            }
            for(DigitalTwinEntity parentOrgEntity : parentOrgEntityList){
                if(parentOrgEntity.getEntityType() != 1){
                    continue;
                }
                // 绑定实体与组织实体的属于关系
                log.info("REF_entity_belong_org  digitalTwin={}, param={}", digitalTwin.getCode(), Constant.ORGANIZATION+", "+parentOrgEntity.getEntityCode());
                digitalTwin.setRelationEntityCode(Constant.REF_entity_belong_org, Constant.ORGANIZATION, parentOrgEntity.getEntityCode());

                //设置上级组织与新建实体的包含关系
                LocalStoreInfo newStoreInfo = LocalStoreInfo.builder()
                        .abilityCode(abilityCode)
                        .twinCode(Constant.ORGANIZATION)
                        .entityCode(parentOrgEntity.getEntityCode())
                        .entityDataId(parentOrgEntity.getEntityCode())
                        .build();
                try (DigitalEntityReserver ignored = new DigitalEntityReserver(newStoreInfo)) {
                    // 设置当前孪生体实体关联孪生体实体code
                    log.info("REF_org_include_entity  digitalTwin={}, param={}", orgDigitalTwin.getCode(), twinCode+", "+entityCode);
                    orgDigitalTwin.setRelationEntityCode(Constant.REF_org_include_entity, twinCode, entityCode);
                }
            }
        }
    }

}
