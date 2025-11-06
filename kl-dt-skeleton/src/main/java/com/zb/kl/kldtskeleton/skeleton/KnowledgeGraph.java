package com.zb.kl.kldtskeleton.skeleton;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateTime;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.extra.pinyin.PinyinUtil;
import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.zb.kl.kldtcommons.common.Constant;
import com.zb.kl.kldtcommons.common.exceptions.StatusCode;
import com.zb.kl.kldtcommons.common.exceptions.StatusCodeException;
import com.zb.kl.kldtcommons.entity.DigitalTwinEntity;
import com.zb.kl.kldtcommons.entity.DigitalTwinEntityAlignment;
import com.zb.kl.kldtcommons.entity.DigitalTwinEntityRelation;
import com.zb.kl.kldtcommons.entity.KnowledgeGraphEntityRelation;
import com.zb.kl.kldtcommons.entity.dto.knowledgeGraph.*;
import com.zb.kl.kldtcommons.utils.response.Response;
import com.zb.kl.kldtmetadata.metadata.FieldDefinition;
import com.zb.kl.kldtmetadata.metadata.annotations.*;
import com.zb.kl.kldtmetadata.types.CategoryType;
import com.zb.kl.kldtmetadata.types.ConfType;
import com.zb.kl.kldtmetadata.types.DataSet;
import com.zb.kl.kldtmetadata.types.DataType;
import com.zb.kl.kldtmetadata.types.*;
import com.zb.kl.kldtmetadata.types.basictypes.APIResponse;
import com.zb.kl.kldtmetadata.types.basictypes.BasicBoolean;
import com.zb.kl.kldtmetadata.types.basictypes.BasicString;
import com.zb.kl.kldtmetadata.types.basictypes.IBasicType;
import com.zb.kl.kldtmetadata.types.collections.KVCollection;
import com.zb.kl.kldtmetadata.utils.DataSchemaDefinitionFactory;
import com.zb.kl.kldtmetadata.utils.DataSetInstanceFactory;
import com.zb.kl.kldtppp.entity.dto.NGQLQueryDto;
import com.zb.kl.kldtppp.entity.dto.nebula.KnowledgeGraphEdgeDataInsertDto;
import com.zb.kl.kldtppp.entity.dto.nebula.TwinEntityPropertyDto;
import com.zb.kl.kldtppp.graphdb.GraphDBOperations;
import com.zb.kl.kldtppp.manticoresearch.EmbeddingSearchService;
import com.zb.kl.kldtskeleton.entity.LocalStoreInfo;
import com.zb.kl.kldtskeleton.managers.DigitalTwinManager;
import com.zb.kl.kldtskeleton.mapper.DigitalTwinEntityAlignmentMapper;
import com.zb.kl.kldtskeleton.mapper.DigitalTwinEntityMapper;
import com.zb.kl.kldtskeleton.mapper.DigitalTwinEntityRelationMapper;
import com.zb.kl.kldtskeleton.mapper.KnowledgeGraphEntityRelationMapper;
import com.zb.kl.kldtskeleton.skeleton.service.KnowledgeGraphService;
import com.zb.kl.kldtskeleton.utils.DigitalEntityReserver;
import com.zb.kl.kldtskeleton.utils.IgniteCacheAble;
import com.zb.kl.kldtskeleton.utils.SpringContextUtil;
import com.zb.kl.kldtskeleton.utils.ThreadLocalUtil;
import lombok.AccessLevel;
import lombok.experimental.Accessors;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.json.JSONArray;
import org.json.JSONObject;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 知识图谱为组织下位
 */
@Slf4j
@Accessors(chain = true)
@FieldDefaults(level = AccessLevel.PRIVATE)
@KLConfigurationTables(definitions = {
    @KLConfigurationTable(code = "KGNebulaEdgeSchema", name = "知识图谱关系表字段定义", description = "知识图谱关系表字段定义,即Nebula中Edge Type定义", hidden = false, multiRow = true, order = -1002, type = ConfType.MCP, items = {
        @KLFieldDefinition(code = "propertyCode", name = "字段编码", dataType = "STRING", description = "字段编码", ordinal = 1, extraInfos = {"isRequired:true"}),
        @KLFieldDefinition(code = "propertyName", name = "字段名称", dataType = "STRING", description = "字段名", ordinal = 1, extraInfos = {"isRequired:true"}),
        @KLFieldDefinition(code = "dataType", name = "字段类型", dataType = "STRING", description = "字段类型", ordinal = 2, extraInfos = {"isRequired:true"}),
        @KLFieldDefinition(code = "allowNull", name = "是否可为空", dataType = "STRING", description = "是否可为空:NULL-可为空;NOT NULL-不可为空", ordinal = 3, extraInfos = {"isRequired:true"}),
        @KLFieldDefinition(code = "defautlValue", name = "默认值", dataType = "STRING", description = "默认值", ordinal = 4, extraInfos = {"isRequired:false"})
    })
})
@KLDigitalTwin(code = "KnowledgeGraph", name = "知识图谱", description = "知识图谱")
public class KnowledgeGraph extends OrganizationModel {

    private static final String vectorTableName = "digital_twin_entity_align";
    private static final EmbeddingSearchService searchService = SpringContextUtil.getBean(EmbeddingSearchService.class);
    private static final DigitalTwinEntityAlignmentMapper alignmentMapper = SpringContextUtil.getBean(DigitalTwinEntityAlignmentMapper.class);

    private static final KnowledgeGraphService knowledgeGraphService = SpringContextUtil.getBean(KnowledgeGraphService.class);
    private static final DigitalTwinEntityMapper digitalTwinEntityMapper = SpringContextUtil.getBean(DigitalTwinEntityMapper.class);
    private static final DigitalTwinEntityRelationMapper relationMapper = SpringContextUtil.getBean(DigitalTwinEntityRelationMapper.class);
    private static final GraphDBOperations graphDBOperations = SpringContextUtil.getBean(GraphDBOperations.class);
    private static final KnowledgeGraphEntityRelationMapper graphEntityRelationMapper = SpringContextUtil.getBean(KnowledgeGraphEntityRelationMapper.class);
    protected static final IgniteCacheAble igniteCacheAble = SpringContextUtil.getBean(IgniteCacheAble.class);

    private static final String STATUS = "status";
    private static final String MESSAGE = "message";
    private static final String PROPERTY_CODE = "PROP_generalPropertyCode";

    //{"entities":[{"entityName":"歼20","twinName":"歼击机"}],"entityRelas":[{"headEntityName":"歼20","relationName":"属于","tailEntityName":"歼击机",relationProperties:[{"relaPropCode":"code1","relaProValue":"关联1"},{"relaPropCode":"code2","relaProValue":"关联2"}]}]}
    @KLServiceDefinition(code = "createOrUpdateEntityAndRela", name = "批量创建实体和关系", description = "批量创建实体和关系", category = CategoryType.KNOWLEDGEGRAPH)
    @KLServiceResult(code = "result", name = "批量创建实体和关系", description = "批量创建实体和关系", dataType = "NOTHING")
    public APIResponse<String> createOrUpdateEntityAndRela(
            @KLServiceParameter(code = "abilityCode", name = "能力中心code", description = "能力中心code", dataType = "STRING") String abilityCode,
            @KLServiceParameter(code = "organizationId", name = "所属组织实体id", description = "所属组织实体id", dataType = "STRING") String organizationId,
            @KLServiceParameter(code = "userId", name = "用户id", description = "用户id", dataType = "STRING") String userId,
            @KLServiceParameter(code = "entities", name = "实体", dataType = "JSON_ARRAY", extraInfos = {"isRequired: true"}) List<KGAddEntityDto> entities,
            @KLServiceParameter(code = "entityRelations", name = "实体关系", dataType = "JSON_ARRAY", extraInfos = {"isRequired: false"}) List<KGEntityRelationDto> entityRelations
    ) throws Exception {
        if (CollUtil.isEmpty(entities)) {
            return APIResponse.failure(-1, "实体不能为空");
        }
        //固定
        String twinCode = "knowledgeGraph";
        //批量生成实体
        for (KGAddEntityDto entity : entities) {
            /*{
                "abilityCode": "12416551122720",
                    "entityName": "test1",
                    "entityCode": "ENTITY_test1",
                    "entityType": 2,
                    "description": "",
                    "twinCode": "Software",
                    "twinName": "软件",
                    "organizationId": "879028dd-bc98-43dc-b6ed-29690af4ce5b"
            }*/
            String entityName = entity.getEntityName();
            String twinName = entity.getTwinName();
            String description = entity.getDescription();
            //TODO 通过abilityCode、entityName查询有没有重复的实体,有了就不生成

            String entityCode = "";
            if (StrUtil.isNotEmpty(entityName)) {
                // 生成实体code：将中文转换为首字母_UUID
                entityCode = PinyinUtil.getFirstLetter(entityName, "") + "_" + IdUtil.simpleUUID();
            }

            //添加实体、关系
            this.addKnowledgeGraphEntity(entityName, entityCode, twinCode, twinName, organizationId,
                    description, abilityCode, 2, userId);
        }

        return APIResponse.success();
    }

    @KLServiceDefinition(code = "addKnowledgeGraphEntity", name = "添加知识图谱实体", description = "添加知识图谱实体")
    @KLServiceResult(code = "result", name = "添加知识图谱实体操作结果", description = "添加知识图谱实体操作结果", dataType = "DataSet")
    public DataSet addKnowledgeGraphEntity(
            @KLServiceParameter(code = "entityName", name = "实体名称", description = "实体名称", dataType = "STRING") String entityName,
            @KLServiceParameter(code = "entityCode", name = "实体编码", description = "实体编码", dataType = "STRING") String entityCode,
            @KLServiceParameter(code = "twinCode", name = "本体code", description = "本体code", dataType = "STRING") String twinCode,
            @KLServiceParameter(code = "twinName", name = "本体名称", description = "本体名称", dataType = "STRING") String twinName,
            @KLServiceParameter(code = "organizationId", name = "上级组织id", description = "上级组织id", dataType = "STRING") String organizationId,
            @KLServiceParameter(code = "description", name = "描述", description = "描述", dataType = "STRING") String description,
            @KLServiceParameter(code = "abilityCode", name = "能力code", description = "能力code", dataType = "STRING") String abilityCode,
            @KLServiceParameter(code = "entityType", name = "实体类型 1-组织实体;2-本体实体", description = "实体类型 1-组织实体;2-元素实体;3-管理中心实体;4-融合实体;", dataType = "INT") Integer entityType,
            @KLServiceParameter(code = "userId", name = "用户id", description = "用户id", dataType = "STRING", extraInfos = {"isRequired:false"}) String userId) throws Exception {

        final DataSet dataSet = DataSetInstanceFactory.createDataSetFromDataSchema(DataSchemaDefinitionFactory.CHECK_SCRIPT_RESULT);
        //判断实体是否存在
        if (digitalTwinEntityMapper.countByCode(entityCode) > 0) {
            dataSet.addRow(buildResult(false, "entityCode = " + entityCode + " 已存在"));
            return dataSet;
        }
        String id = UUID.randomUUID().toString();
        DigitalTwin digitalTwin = verificationData(entityName, entityCode, twinCode);

        //获取当前实体的上级组织
        List<DigitalTwinEntity> parentOrgEntityList = new ArrayList<>();
        if(StrUtil.isNotEmpty(organizationId)) {
            String[] orgIds = organizationId.split(",");
            for(String orgId : orgIds){
                if(StrUtil.isBlank(orgId)){
                    continue;
                }
                //判断组织实体是否存在
                DigitalTwinEntity parentOrgEntity = digitalTwinEntityMapper.selectById(orgId);
                if(parentOrgEntity == null){
                    throw new StatusCodeException(StatusCode.E_BAD_REQUEST, String.format("addOrganizationEntity[%s]组织实体不存在", orgId));
                }
                parentOrgEntityList.add(parentOrgEntity);
            }
        }

        try {
            // 初始化实体属性值，并持久化实体对象
            String primaryEntityCode = null;
            String secondaryEntityCode = null;
            String userName = null;
            //添加实体
            digitalTwin.addTwinEntity(entityCode, description, null, entityName, organizationId, abilityCode, entityType, null, null, id, twinName, 2,
                    primaryEntityCode, secondaryEntityCode, userId, userName);
            // 设置实体与组织双向关系
            setEntityRelation(parentOrgEntityList, digitalTwin, abilityCode, twinCode, entityCode);
        } catch (Exception e) {
            log.error("addKnowledgeGraphEntity 添加组织本体程序异常", e);
            throw new RuntimeException("addKnowledgeGraphEntity 添加组织本体程序异常", e);
        }
        dataSet.addRow(buildResult(true, id));
        return dataSet;
    }

    @KLServiceDefinition(code = "deleteEntity", name = "批量删除实体", description = "批量删除实体", category = CategoryType.KNOWLEDGEGRAPH)
    @KLServiceResult(code = "result", name = "批量删除实体结果", description = "批量删除实体结果", dataType = "APIResponse")
    public APIResponse<String> deleteEntity(
            @KLServiceParameter(code = "abilityCode", name = "能力中心code", description = "能力中心code", dataType = "STRING") String abilityCode,
            @KLServiceParameter(code = "userId", name = "用户id", description = "用户id", dataType = "STRING") String userId,
            @KLServiceParameter(code = "entities", name = "实体", dataType = "JSON_ARRAY", extraInfos = {"isRequired: true"}) List<KGDeleteEntityDto> entities
    ) throws Exception {
        //校验abilityCode、organizationId不能为空
        if (StrUtil.isEmpty(abilityCode)) {
            return APIResponse.failure(-1, "abilityCode不能为空");
        }

        for (KGDeleteEntityDto entity : entities) {
            String entityId = entity.getEntityId();
            String entityName = entity.getEntityName();
            String twinName = entity.getTwinName();
            //id有传时优先使用id删除
            if (StrUtil.isNotEmpty(entityId)){
                digitalTwinEntityMapper.deleteById(entityId);
            }

            //entityId为空时，使用abilityCode、entityName、twinName删除
            if (StrUtil.isEmpty(entityId) && StrUtil.isNotEmpty(entityName) && StrUtil.isNotEmpty(twinName)){
                digitalTwinEntityMapper.deleteByEntityNameAndTwinName(abilityCode, entityName, twinName);
            }
        }

        log.info("Twin entity deleteById completed.");
        return APIResponse.success();
    }

    /**
     * 实体创建后的动作
     * @param entity
     */
    public void afterCreateEntity(DigitalTwinEntity entity) {
        log.info("=================进入KnowledgeGraph afterCreateEntity");
    }

    /**
     * 实体创建前的动作
     * @param entity
     */
    public void beforeCreateEntity(DigitalTwinEntity entity) {
        log.info("=================进入KnowledgeGraph beforeCreateEntity");
    }


    @KLServiceDefinition(code = "executeNgql", name = "在Nebula图数据库中执行ngql", description = "在Nebula图数据库中执行ngql", category = CategoryType.KNOWLEDGEGRAPH)
    @KLServiceResult(code = "result", name = "执行结果", description = "执行结果", dataType = "APIResponse")
    public APIResponse<Object> executeNgql(
            @KLServiceParameter(code = "spaceName", name = "Nebula空间名称", description = "Nebula空间名称,不传时使用配置文件中的", dataType = "STRING", extraInfos = {"isRequired: false"}) String spaceName,
            @KLServiceParameter(code = "ngql", name = "ngql语句", description = "ngql语句", dataType = "STRING", extraInfos = {"isRequired: true"}) String ngql
    ) throws Exception {
        NGQLQueryDto request = NGQLQueryDto.builder()
                .spaceName(spaceName)
                .nGQL(ngql)
                .build();
        Response response = graphDBOperations.executeNGQL(request);
        if (response.getCode() != response.COMMON_SUCCESS){
            return APIResponse.failure(-1, response.getMessage());
        }else{
            return APIResponse.success(response.getData());
        }
    }

    @KLServiceDefinition(code = "queryKnowledgeGraph", name = "查询全量知识图谱", description = "查询全量知识图谱", category = CategoryType.KNOWLEDGEGRAPH)
    @KLServiceResult(code = "result", name = "执行结果", description = "执行结果", dataType = "APIResponse")
    public APIResponse<Object> queryKnowledgeGraph(
            @KLServiceParameter(code = "startTime", name = "开始时间", description = "开始时间,格式:2025-09-01 10:00:00", dataType = "STRING", extraInfos = {"isRequired: false"}) String startTime,
            @KLServiceParameter(code = "endTime", name = "结束时间", description = "结束时间,格式:2025-09-03 12:00:00", dataType = "STRING", extraInfos = {"isRequired: false"}) String endTime,
            @KLServiceParameter(code = "queryType", name = "查询方式", description = "查询方式:1-精确查询;2-模糊查询", dataType = "STRING", extraInfos = {"isRequired: false"}) String queryType,
            @KLServiceParameter(code = "queryContent", name = "查询内容,实体名或关系名", description = "查询内容,实体名或关系名", dataType = "STRING", extraInfos = {"isRequired: false"}) String queryContent,
            //@KLServiceParameter(code = "degreeControl", name = "度数查询控制", description = "度数查询控制", dataType = "JSON_ARRAY", extraInfos = {"isRequired: false"}) List<JSONObject> degreeControl,
            @KLServiceParameter(code = "twinCodeAndProperties", name = "本体属性过滤条件", description = "本体属性过滤条件", dataType = "JSON_ARRAY", extraInfos = {"isRequired:false"}) List<JSONObject> twinCodeAndProperties
    ) throws Exception {
        return knowledgeGraphService.queryKnowledgeGraph(startTime, endTime, queryType, queryContent,null, twinCodeAndProperties);
    }

    @KLServiceDefinition(code = "queryKnowledgeGraphV2", name = "查询全量知识图谱V2-查询增强版", description = "查询全量知识图谱V2-查询增强版", category = CategoryType.KNOWLEDGEGRAPH)
    @KLServiceResult(code = "result", name = "执行结果", description = "执行结果", dataType = "APIResponse")
    public APIResponse<Object> queryKnowledgeGraphV2(
            @KLServiceParameter(code = "graphCode", name = "图谱编码", description = "图谱编码", dataType = "STRING", extraInfos = {"isRequired:true"}) String graphCode,
            @KLServiceParameter(code = "queryType", name = "查询方式", description = "查询方式:1-精确查询;2-模糊查询", dataType = "STRING", extraInfos = {"isRequired: false"}) String queryType,
            @KLServiceParameter(code = "queryContent", name = "查询内容,实体名或关系名", description = "查询内容,实体名或关系名", dataType = "STRING", extraInfos = {"isRequired: false"}) String queryContent,
            @KLServiceParameter(code = "queryParams", name = "其它查询条件", description = "其它查询条件", dataType = "JSON", extraInfos = {"isRequired:false"}) JSONObject queryParams //KGQueryParamsDto
    ) throws Exception {
        return knowledgeGraphService.queryKnowledgeGraphV2(graphCode, queryType, queryContent, queryParams);
    }

    @KLServiceDefinition(code = "createSubKnowledgeGraph", name = "创建知识图谱子图-引用实体", description = "创建知识图谱子图-引用实体", category = CategoryType.KNOWLEDGEGRAPH)
    @KLServiceResult(code = "result", name = "执行结果", description = "执行结果", dataType = "APIResponse")
    public APIResponse<Object> createSubKnowledgeGraph(
            //todo 去掉
            @KLServiceParameter(code = "abilityCode", name = "能力中心code", description = "能力中心code", dataType = "STRING", extraInfos = {"isRequired:true"}) String abilityCode,
            //TODO 通过实体code查一下organizationId
            @KLServiceParameter(code = "organizationId", name = "全量图谱id", description = "全量图谱id", dataType = "STRING", extraInfos = {"isRequired:true"}) String organizationId,
            @KLServiceParameter(code = "sourceGraphCode", name = "来源图谱编码", description = "来源图谱编码,即从哪个图谱生成子图,不传时默认为Entity_KnowledgeGraph", dataType = "STRING", extraInfos = {"isRequired:false"}) String sourceGraphCode,
            @KLServiceParameter(code = "subGraphCode", name = "子图编码", description = "子图编码", dataType = "STRING", extraInfos = {"isRequired:true"}) String subGraphCode,
            @KLServiceParameter(code = "subGraphName", name = "子图名称", description = "子图名称", dataType = "STRING", extraInfos = {"isRequired:true"}) String subGraphName,
            @KLServiceParameter(code = "subGraphDesc", name = "子图描述", description = "子图描述", dataType = "STRING", extraInfos = {"isRequired:false"}) String subGraphDesc,
            @KLServiceParameter(code = "notifyURL", name = "抽取结果回调通知接口地址", description = "抽取结果是异步的,抽取完后通知到这个接口", dataType = "STRING", extraInfos = {"isRequired:false"}) String notifyURL,
            @KLServiceParameter(code = "queryParams", name = "查询条件", description = "查询条件,必填", dataType = "JSON", extraInfos = {"isRequired:true"}) JSONObject queryParams
    ) throws Exception {
        log.info("createSubKnowledgeGraph 入参abilityCode={},organizationId={}, subGraphCode={}, subGraphName={}, subGraphDesc={}, notifyURL={} queryParams={}", abilityCode, organizationId, subGraphCode, subGraphName, subGraphDesc, notifyURL, queryParams);
        return knowledgeGraphService.createSubKnowledgeGraph(abilityCode, organizationId, sourceGraphCode, subGraphCode, subGraphName, subGraphDesc, notifyURL, queryParams);
    }

    @KLServiceDefinition(code = "createSubKnowledgeGraphByCopyEntities", name = "创建知识图谱子图-复制实体(物化子图)", description = "创建知识图谱子图-复制实体", category = CategoryType.KNOWLEDGEGRAPH)
    @KLServiceResult(code = "result", name = "执行结果", description = "执行结果", dataType = "APIResponse")
    public APIResponse<Object> createSubKnowledgeGraphByCopyEntities(
            //@KLServiceParameter(code = "abilityCode", name = "能力中心code", description = "能力中心code", dataType = "STRING", extraInfos = {"isRequired:true"}) String abilityCode,
            //@KLServiceParameter(code = "organizationId", name = "全量图谱id", description = "全量图谱id", dataType = "STRING", extraInfos = {"isRequired:true"}) String organizationId,
            @KLServiceParameter(code = "sourceGraphCode", name = "来源图谱编码", description = "来源图谱编码,即从哪个图谱生成子图", dataType = "STRING", extraInfos = {"isRequired:true"}) String sourceGraphCode,
            @KLServiceParameter(code = "subGraphCode", name = "子图编码", description = "子图编码", dataType = "STRING", extraInfos = {"isRequired:true"}) String subGraphCode,
            @KLServiceParameter(code = "subGraphName", name = "子图名称", description = "子图名称", dataType = "STRING", extraInfos = {"isRequired:true"}) String subGraphName,
            @KLServiceParameter(code = "subGraphDesc", name = "子图描述", description = "子图描述", dataType = "STRING", extraInfos = {"isRequired:false"}) String subGraphDesc,
            @KLServiceParameter(code = "notifyURL", name = "抽取结果回调通知接口地址", description = "抽取结果是异步的,抽取完后通知到这个接口", dataType = "STRING", extraInfos = {"isRequired:false"}) String notifyURL,
            @KLServiceParameter(code = "queryParams", name = "从来源图谱的查询条件", description = "从来源图谱的查询条件,必填", dataType = "JSON", extraInfos = {"isRequired:true"}) JSONObject queryParams
    ) throws Exception {
        log.info("createSubKnowledgeGraph 入参 sourceGraphCode={}, subGraphCode={}, subGraphName={}, subGraphDesc={}, notifyURL={} queryParams={}", sourceGraphCode, subGraphCode, subGraphName, subGraphDesc, notifyURL, queryParams);
        return knowledgeGraphService.createSubKnowledgeGraphByCopyEntities(sourceGraphCode, subGraphCode, subGraphName, subGraphDesc, notifyURL, queryParams);
    }

    @KLServiceDefinition(code = "querySubKnowledgeGraph", name = "查询子图数据", description = "查询子图数据", category = CategoryType.KNOWLEDGEGRAPH)
    @KLServiceResult(code = "result", name = "执行结果", description = "执行结果", dataType = "APIResponse")
    public APIResponse<Object> querySubKnowledgeGraph(
            @KLServiceParameter(code = "graphCode", name = "子图编码", description = "子图编码", dataType = "STRING", extraInfos = {"isRequired: true"}) String graphCode,
            @KLServiceParameter(code = "queryContent", name = "查询内容", description = "查询内容,实体名或关系名", dataType = "STRING", extraInfos = {"isRequired: false"}) String queryContent,
            @KLServiceParameter(code = "twinCodeAndProperties", name = "查询条件", description = "查询条件,必填", dataType = "JSON_ARRAY", extraInfos = {"isRequired:true"}) List<JSONObject> twinCodeAndProperties
    ) throws Exception {
        log.info("querySubKnowledgeGraph 入参graphCode={}, queryContent={}, twinCodeAndProperties={}", graphCode, queryContent, twinCodeAndProperties);
        return knowledgeGraphService.querySubKnowledgeGraph(graphCode, queryContent, twinCodeAndProperties);
    }

    @KLServiceDefinition(code = "getKnowledgeGraphEdgeSchema", name = "查询图谱字段定义", description = "查询图谱字段定义,返回所有字段", category = CategoryType.KNOWLEDGEGRAPH)
    @KLServiceResult(code = "result", name = "执行结果", description = "执行结果", dataType = "APIResponse")
    public APIResponse<Object> getKnowledgeGraphEdgeSchema(
            @KLServiceParameter(code = "graphCode", name = "子图编码", description = "子图编码", dataType = "STRING", extraInfos = {"isRequired: true"}) String graphCode
    ) throws Exception {
        log.info("getKnowledgeGraphEdgeSchema 入参graphCode={}", graphCode);
        return knowledgeGraphService.getKnowledgeGraphEdgeSchema(graphCode);
    }

    /**
     * 从向量库查询相似实体并重排
     *
     * @param queryContent
     * @return
     * @throws Exception
     */
    @KLServiceDefinition(code = "getEntityFromVectorDBAndRerank", name = "从向量库查询相似实体并重排", description = "从向量库查询相似实体并重排", category = CategoryType.KNOWLEDGEGRAPH)
    @KLServiceResult(code = "result", name = "执行结果", description = "执行结果", dataType = "APIResponse")
    public APIResponse<Object> getEntityFromVectorDBAndRerank(
            @KLServiceParameter(code = "limit", name = "查询数量", description = "查询数量", dataType = "INT", extraInfos = {"isRequired: true"}) Integer limit,
            @KLServiceParameter(code = "queryContent", name = "实体名称或属性值", description = "实体名称或属性值", dataType = "STRING", extraInfos = {"isRequired: true"}) String queryContent,
            @KLServiceParameter(code = "minScore", name = "最低评分", description = "最低评分,过滤score>=该值的数据", dataType = "Double", extraInfos = {"isRequired: false"}) Double minScore,
            @KLServiceParameter(code = "filterCollection", name = "过滤条件", description = "过滤条件", dataType = "JSON", extraInfos = {"isRequired:false"}) JSONObject filterCollection
    ) throws Exception {
        log.info("getEntityFromVectorDBAndRerank入参limit={}, queryContent={}, minScore={}, filterCollection={}", limit, queryContent, minScore, filterCollection);
        return knowledgeGraphService.getEntityFromVectorDBAndRerank(limit, queryContent, minScore, filterCollection);
    }

    /************************************************通用查询接口-START*****************************************************/
    @KLServiceDefinition(code = "getEntityDetailByEntityCode", name = "通过实体code查实体详情", description = "通过实体code查实体详情", category = CategoryType.KNOWLEDGEGRAPH)
    @KLServiceResult(code = "result", name = "执行结果", description = "执行结果", dataType = "APIResponse")
    public APIResponse<Object> getEntityDetailByEntityCode(
            @KLServiceParameter(code = "kGEntityCode", name = "图谱实体code", description = "图谱实体code", dataType = "STRING", extraInfos = {"isRequired: true"}) String kGEntityCode
    ) throws Exception {
        log.info("getEntityDetailByEntityCode入参kGEntityCode={}", kGEntityCode);
        return knowledgeGraphService.getEntityDetailByEntityCode(kGEntityCode);
    }

    @KLServiceDefinition(code = "getRelaEntitiesByEntityCodeAndRelation", name = "通过实体code、关系属性值查关联实体详情", description = "通过实体code查实体详情", category = CategoryType.KNOWLEDGEGRAPH)
    @KLServiceResult(code = "result", name = "执行结果", description = "执行结果", dataType = "APIResponse")
    public APIResponse<Object> getRelaEntitiesByEntityCodeAndRelation(
            @KLServiceParameter(code = "graphCode", name = "图谱编码", description = "图谱编码", dataType = "STRING", extraInfos = {"isRequired: true"}) String graphCode,
            @KLServiceParameter(code = "kGEntityCode", name = "实体code", description = "实体code", dataType = "STRING", extraInfos = {"isRequired: true"}) String kGEntityCode,
            @KLServiceParameter(code = "relations", name = "关系属性", description = "关系属性", dataType = "JSON_ARRAY", extraInfos = {"isRequired:false"}) List<JSONObject> relations
    ) throws Exception {
        log.info("getRelaEntitiesByEntityCodeAndRelation入参graphCode={}, kGEntityCode= {}, relations={}", graphCode, kGEntityCode, relations);
        return knowledgeGraphService.getRelaEntitiesByEntityCodeAndRelation(graphCode, kGEntityCode, relations);
    }

    @KLServiceDefinition(code = "getRelaEntitiesAndRelationsByEntityCode", name = "通过实体code查询直接关联实体详情和关系属性", description = "通过实体code查询直接关联实体详情和关系属性", category = CategoryType.KNOWLEDGEGRAPH)
    @KLServiceResult(code = "result", name = "执行结果", description = "执行结果", dataType = "APIResponse")
    public APIResponse<Object> getRelaEntitiesAndRelationsByEntityCode(
            @KLServiceParameter(code = "graphCode", name = "图谱编码", description = "图谱编码", dataType = "STRING", extraInfos = {"isRequired: true"}) String graphCode,
            @KLServiceParameter(code = "kGEntityCode", name = "实体code", description = "实体code", dataType = "STRING", extraInfos = {"isRequired: true"}) String kGEntityCode
    ) throws Exception {
        log.info("getRelaEntitiesAndRelationsByEntityCode入参graphCode={}, kGEntityCode= {}", graphCode, kGEntityCode);
        return knowledgeGraphService.getRelaEntitiesAndRelationsByEntityCode(graphCode, kGEntityCode);
    }

    @KLServiceDefinition(code = "getEntityDataByTwinCode", name = "通过本体code查询当前本体下所有实体，支持传排序条件", description = "通过本体code查询当前本体下所有实体，支持传排序条件", category = CategoryType.KNOWLEDGEGRAPH)
    @KLServiceResult(code = "result", name = "执行结果", description = "执行结果", dataType = "APIResponse")
    public APIResponse<Object> getEntityDataByTwinCode(
            @KLServiceParameter(code = "twinCode", name = "本体code", description = "本体code", dataType = "STRING", extraInfos = {"isRequired: true"}) String twinCode,
            @KLServiceParameter(code = "sortBy", name = "排序字段", description = "排序字段", dataType = "STRING", extraInfos = {"isRequired:false"}) String sortBy,
            @KLServiceParameter(code = "sortOrder", name = "排序顺序", description = "排序顺序:ASC-升序;DESC-降序", dataType = "STRING", extraInfos = {"isRequired:false"}) String sortOrder,
            @KLServiceParameter(code = "pageNum", name = "页码", description = "页码,从1开始", dataType = "INT", extraInfos = {"isRequired:true"}) Integer pageNum,
            @KLServiceParameter(code = "pageSize", name = "每页数据条数", description = "每页数据条数", dataType = "INT", extraInfos = {"isRequired:true"}) Integer pageSize
    ) throws Exception {
        log.info("getEntityDataByTwinCode入参：twinCode={}, sortBy={}, sortOrder={}, pageNum={}, pageSize={}", twinCode, sortBy, sortOrder, pageNum, pageSize);
        return knowledgeGraphService.getEntityDataByTwinCode(twinCode, sortBy, sortOrder, pageNum, pageSize);
    }
    /************************************************通用查询接口-END*****************************************************/


    /************************************************通用统计接口-START*****************************************************/
    @KLServiceDefinition(code = "getEntityNumByTwinCodeAndProperties", name = "根据本体code+属性(可选)统计所有实体数量", description = "根据本体code+属性(可选)查所有实体数量,可传多个本体、多个属性(可选)", category = CategoryType.KNOWLEDGEGRAPH)
    @KLServiceResult(code = "result", name = "执行结果", description = "执行结果", dataType = "APIResponse")
    public APIResponse<Object> getEntityNumByTwinCodeAndProperties(
            @KLServiceParameter(code = "twinCodeAndProperties", name = "本体code和属性", dataType = "JSON_ARRAY", extraInfos = {"isRequired: true"}) List<JSONObject> twinCodeAndProperties
    ) throws Exception {
        log.info("getEntityNumByTwinCodeAndProperties入参={}", twinCodeAndProperties);//KGTwinCodeAndPropertiesDto
        return knowledgeGraphService.getEntityNumByTwinCodeAndProperties(twinCodeAndProperties);
    }

    //KGRelationNumStatisticsRequestDto
    @KLServiceDefinition(code = "getEntityNumByGraphCodeAndRelaProperties", name = "通过图谱的关系属性统计关系数量", description = "通过图谱的关系属性统计关系数量", category = CategoryType.KNOWLEDGEGRAPH)
    @KLServiceResult(code = "result", name = "执行结果", description = "执行结果", dataType = "APIResponse")
    public APIResponse<Object> getEntityNumByGraphCodeAndRelaProperties(
            @KLServiceParameter(code = "graphCode", name = "子图编码", description = "子图编码", dataType = "STRING", extraInfos = {"isRequired: true"}) String graphCode,
            @KLServiceParameter(code = "relations", name = "关系和属性", dataType = "JSON_ARRAY", extraInfos = {"isRequired: true"}) List<JSONObject> relations
    ) throws Exception {
        log.info("getEntityNumByGraphCodeAndRelaProperties入参,graphCode={}, relations={}", graphCode, relations);
        return knowledgeGraphService.getEntityNumByGraphCodeAndRelaProperties(graphCode, relations);
    }
    /************************************************通用统计接口-END*****************************************************/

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
                    // 设置当前本体实体关联本体实体code
                    log.info("REF_org_include_entity  digitalTwin={}, param={}", orgDigitalTwin.getCode(), twinCode+", "+entityCode);
                    orgDigitalTwin.setRelationEntityCode(Constant.REF_org_include_entity, twinCode, entityCode);
                }
            }
        }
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
        DigitalTwin digitalTwin = DigitalTwinManager.getInstance().getEntity(twinCode);
        if (null == digitalTwin) {
            log.error("没有当前本体 {}", twinCode);
            throw new RuntimeException("没有当前本体 " + twinCode);
        }
        return digitalTwin;
    }


    @KLServiceDefinition(code = "similarityDetection", name = "实体相似性检测", description = "实体相似性检测", category = CategoryType.AGENT)
    @KLServiceResult(code = "result", name = "执行结果", description = "执行结果", dataType = "NOTHING")
    public void similarityDetection(){
        LambdaQueryWrapper<DigitalTwinEntity> qw = new LambdaQueryWrapper<>();
        qw.eq(DigitalTwinEntity::getAudit, 1);
        List<DigitalTwinEntity> entitieList = digitalTwinEntityMapper.selectList(qw);
        if(entitieList == null || entitieList.isEmpty()){
            return;
        }

        Map<String, DigitalTwinEntity> entityMap = entitieList.stream().collect(Collectors.toMap(DigitalTwinEntity::getId, v -> v));
        // 库里已有的主实体id
        Set<String> entityIdSet = new HashSet<>();
        LambdaQueryWrapper<DigitalTwinEntityAlignment> alignmentQW = new LambdaQueryWrapper<>();
        for(Map.Entry<String, DigitalTwinEntity> entry : entityMap.entrySet()){
            DigitalTwinEntity entity = entry.getValue();
            if(entityIdSet.contains(entity.getId())){
                continue;
            }

            DigitalTwin digitalTwin = DigitalTwinManager.getInstance().getEntity(entity.getTwinCode());
            if (null == digitalTwin) {
                log.error("实体相似性检测2 没有当前孪生体 {}", entity.getTwinCode());
                continue;
            }

            Set<String> idList = new HashSet<>();
            List<String> attributes = new ArrayList<>();
            String matchStr = entity.getEntityName();
            Map<String, Object> filterCollection = new HashMap<>();
            filterCollection.put("ability_code", entity.getAbilityCode());
            filterCollection.put("twin_code", entity.getTwinCode());
            Object obj = searchService.compoundQuery(20, matchStr, "entity_attributes_vector", vectorTableName, filterCollection);
            System.out.println("向量结果 = "+ obj);

            JSONObject object = new JSONObject( obj);
            if(object.has("hits")){
                object = object.getJSONObject("hits");
                JSONArray hits = object.getJSONArray("hits");
                for (int i = 0; i < hits.length(); i++) {
                    JSONObject hit = hits.getJSONObject(i);
                    if(hit.has("knnDist")){
                        // 过滤掉 距离 > 0.5 的数据
                        double knnDist = hit.getDouble("knnDist");
                        if(knnDist > 0.5){
                            continue;
                        }
                    }
                    JSONObject source = hit.getJSONObject("source");
                    // 相似的实体id
                    String entityId = source.getString("entity_id");
                    // 获取实体属性 并把实体id 添加到属性中
                    String entityAttribute = source.getString("attributes");
                    com.alibaba.fastjson.JSONObject entityAttributeJson = JSON.parseObject(entityAttribute);
                    entityAttributeJson.put("entityId", entityId);
                    attributes.add(entityAttributeJson.toJSONString());
                    idList.add(entityId);
                }
            }

            Date now = new DateTime();
            idList.add(entity.getId());

            LambdaUpdateWrapper<DigitalTwinEntityRelation> updateQW = new LambdaUpdateWrapper<>();
            // 如果召回的实体只有一个，那么这个就是主实体，不用再重排序
            if(idList.size() == 1 && entity.getId().equals(idList.iterator().next())){
                alignmentQW.eq(DigitalTwinEntityAlignment::getTargetEntityId, idList.iterator().next());
                DigitalTwinEntityAlignment alignment = alignmentMapper.selectOne(alignmentQW);
                if(alignment == null){
                    alignment = new DigitalTwinEntityAlignment();
                    alignment.setId(String.valueOf(IdUtil.getSnowflakeNextId()));
                    alignment.setTargetEntityId(entity.getId());
                    alignment.setTargetEntityCode(entity.getEntityCode());
                    alignment.setTargetEntityName(entity.getEntityName());
                    alignment.setTwinId(entity.getTwinId());
                    alignment.setTwinCode(entity.getTwinCode());
                    alignment.setTwinName(entity.getTwinName());
                    alignment.setAbilityCode(entity.getAbilityCode());
                    // 更新问题表状态
                    alignment.setStatusFlag(2);
                    alignment.setCreateTime( now).setUpdateTime( now);
                    alignmentMapper.insert(alignment);
                    // 更新实体状态
                    entity.setAudit(2);
                    digitalTwinEntityMapper.updateById(entity);
                    // 更新关系表状态
                    updateQW.clear();
                    updateQW.set(DigitalTwinEntityRelation::getAudit, 2).eq(DigitalTwinEntityRelation::getEntityId, entity.getId());
                    relationMapper.update(updateQW);
                    // 添加数据到图数据库
                    dataToGraphDB(entity, digitalTwin);
                }
                alignmentQW.clear();
                continue;
            }

            // 查询被召回的实体 有没有主实体
            alignmentQW.clear();
            alignmentQW.in(DigitalTwinEntityAlignment::getTargetEntityId, idList);
            List<DigitalTwinEntityAlignment> alignmentList = alignmentMapper.selectList(alignmentQW);
            String result = searchService.getReranker(matchStr, attributes);
//            System.out.println("重排序结果："+ result);
            JSONObject resJson = new JSONObject( result);
            if(resJson.has("results")){
                // 将JSONArray转换为List进行排序
                List<JSONObject> resultsList = new ArrayList<>();
                JSONArray array = resJson.getJSONArray("results");
                for (int i = 0; i < array.length(); i++) {
                    JSONObject d = array.getJSONObject(i);
                    resultsList.add(d);
                }

                // 使用Stream API排序，按relevance_score（评分）降序排列（最大的在第一个）
                resultsList = resultsList.stream()
                        .filter(j -> j.getDouble("relevance_score") > 0.1)
                        .sorted(Comparator.comparingDouble((JSONObject j) -> j.getDouble("relevance_score")).reversed())
                        .toList();
                System.out.println("过滤>0.5并且倒序 重排序结果："+ resultsList);

                // 如果存在主实体，则直接更新数据
                if(alignmentList != null && !alignmentList.isEmpty()){
                    DigitalTwinEntityAlignment alignment = null;
                    Map<String, DigitalTwinEntityAlignment> map = alignmentList.stream().collect(Collectors.toMap(DigitalTwinEntityAlignment::getTargetEntityId, Function.identity()));
                    // 遍历排序好的数据，找到第一个匹配的
                    for(JSONObject d : resultsList){
                        String  text = d.getJSONObject("document").getString("text");
                        JSONObject txtJson = new JSONObject(text);
                        // 获取实体ID
                        String id = txtJson.getString("entityId");
                        if(map.containsKey(id)){
                            alignment = map.get(id);
                            entityIdSet.add(id);
                            break;
                        }
                    }
                    if(alignment != null){
                        JSONArray fArray;
                        Set<String> idSet = new HashSet<>();
                        // 取出待融合实体
                        String entityBlend = alignment.getEntityBlend();
                        if(StrUtil.isEmpty(entityBlend)){
                            fArray = new JSONArray();
                        }else{
                            fArray = new JSONArray(entityBlend);
                            for(int i = 0; i < fArray.length(); i++){
                                JSONObject f = fArray.getJSONObject(i);
                                idSet.add(f.getString("entityId"));
                            }
                        }
                        for(JSONObject d : resultsList){
                            String  text = d.getJSONObject("document").getString("text");
                            JSONObject txtJson = new JSONObject(text);
                            String id = txtJson.getString("entityId");
                            // 过滤掉主实体 以及 已存在的待融合实体
                            if(alignment.getTargetEntityId().equals(id) || map.containsKey(id) || idSet.contains(id)){
                                continue;
                            }
                            JSONObject fObj = new JSONObject();
                            DigitalTwinEntity fEntity = entityMap.get(id);
                            fObj.put("entityId", fEntity.getId());
                            fObj.put("entityCode", fEntity.getEntityCode());
                            fObj.put("entityName", fEntity.getEntityName());
                            fObj.put("relevanceScore", d.getDouble("relevance_score"));
                            fArray.put(fObj);
                            entityIdSet.add(id);
                        }
                        alignment.setUpdateTime( now);
                        alignment.setEntityBlend(fArray.toString());
                        alignmentMapper.updateById(alignment);
                        continue;
                    }
                }
                JSONObject firstResult = resultsList.get(0);
                String  text = firstResult.getJSONObject("document").getString("text");
                org.json.JSONObject txtJ = new org.json.JSONObject(text);
                String pId = txtJ.getString("entityId");
                DigitalTwinEntity pEntity = entityMap.get(pId);
                entityIdSet.add(pId);
                DigitalTwinEntityAlignment alignment = new DigitalTwinEntityAlignment();
                alignment.setTargetEntityId(pId);
                alignment.setTargetEntityCode(pEntity.getEntityCode());
                alignment.setTargetEntityName(pEntity.getEntityName());
                alignment.setTwinId(pEntity.getTwinId());
                alignment.setTwinCode(pEntity.getTwinCode());
                alignment.setTwinName(pEntity.getTwinName());
                alignment.setAbilityCode(pEntity.getAbilityCode());

                JSONArray fArray = new JSONArray();
                List<DigitalTwinEntity> updateList = new ArrayList<>();
                for(JSONObject json : resultsList){
                    String  t = json.getJSONObject("document").getString("text");
                    JSONObject txtJson = new JSONObject(t);
                    String id = txtJson.getString("entityId");
                    if(pId.equals(id)){
                        continue;
                    }
                    // 修改状态
                    DigitalTwinEntity fEntity = entityMap.get(id);
                    fEntity.setAudit(3);
                    updateList.add(fEntity);

                    JSONObject fObj = new JSONObject();
                    fObj.put("entityId", fEntity.getId());
                    fObj.put("entityCode", fEntity.getEntityCode());
                    fObj.put("entityName", fEntity.getEntityName());
                    fObj.put("relevanceScore", json.getDouble("relevance_score"));
                    fArray.put(fObj);
                    entityIdSet.add(id);
                }
                if(!fArray.isEmpty()){
                    alignment.setEntityBlend(fArray.toString());
                }
                // 重排 结果只有一条数据 表示合并完成
                if(resultsList.size() == 1){
                    alignment.setStatusFlag(2);
                }else{
                    alignment.setStatusFlag(1);
                }
                alignment.setCreateTime( now).setUpdateTime( now);
                alignmentMapper.insert(alignment);
                // 修改相似实体关系 状态
                if(!updateList.isEmpty()){
                    updateQW.clear();
                    List<String> idArray = updateList.stream().map(DigitalTwinEntity::getId).toList();
                    updateQW.set(DigitalTwinEntityRelation::getAudit, 3).in(DigitalTwinEntityRelation::getEntityId, idArray);
                    relationMapper.update(updateQW);
                }
                // 修改主实体关系 状态
                updateQW.clear();
                updateQW.set(DigitalTwinEntityRelation::getAudit, 2).eq(DigitalTwinEntityRelation::getEntityId, pId);
                relationMapper.update(updateQW);

                // 批量修改实体状态
                pEntity.setAudit(2);
                updateList.add(pEntity);
                if(CollUtil.isNotEmpty(updateList)){
                    digitalTwinEntityMapper.updateById(updateList);
                }
                // 重排结果只有一条数据的话 表示合并完成 并且是主实体
                if(resultsList.size() == 1){
                    if(!pEntity.getTwinCode().equals(entity.getTwinCode())){
                        digitalTwin = DigitalTwinManager.getInstance().getEntity(pEntity.getTwinCode());
                    }
                    if (null == digitalTwin) {
                        log.error("实体相似性检测3 没有当前孪生体 {}", pEntity.getTwinCode());
                        continue;
                    }

                    // 添加数据到图数据库
                    dataToGraphDB(pEntity, digitalTwin);
                }
            }
        }
    }

    /**
     * 对齐后的数据添加到图数据库
     * @param entity
     * @param digitalTwin
     */
    public void dataToGraphDB(DigitalTwinEntity entity, DigitalTwin digitalTwin){
        LocalStoreInfo newStoreInfo = LocalStoreInfo.builder()
                .abilityCode(entity.getAbilityCode())
                .twinCode(entity.getTwinCode())
                .entityCode(entity.getEntityCode())
                .entityDataId(entity.getEntityCode())
                .build();
        try (DigitalEntityReserver ignored = new DigitalEntityReserver(newStoreInfo)){
            // 将实体添加到图数据库
            digitalTwin.saveEntityToGraphDB(entity.getAbilityCode(), entity.getEntityCode(), 2);
            // 实体关系导入图数据库
            LambdaQueryWrapper<KnowledgeGraphEntityRelation> relationQW = new LambdaQueryWrapper<>();
            relationQW.eq(KnowledgeGraphEntityRelation::getEntityCode, entity.getEntityCode());
            KnowledgeGraphEntityRelation relation = graphEntityRelationMapper.selectOne(relationQW);
            if(relation != null && StrUtil.isNotEmpty(relation.getEntityRelation())){
                KnowledgeGraphEdgeDataInsertDto dto = objectMapper.readValue(relation.getEntityRelation(), KnowledgeGraphEdgeDataInsertDto.class);
                graphDBOperations.insertKnowledgeGraphEdgeData(dto);
            }

            // 找出主实体后，实体属性添加图数据库
            DigitalTwinProperty property = digitalTwin.getProperties().get(PROPERTY_CODE);
            if(property != null){
                DataSet dataSet = digitalTwin.getAspectValues(PROPERTY_CODE, null);
                if(dataSet == null || dataSet.isEmpty()){
                    log.info("当前孪生体 = {},没有此属性 = {}", entity.getTwinCode(), PROPERTY_CODE);
                    return ;
                }
                List<TwinEntityPropertyDto> propertyList = new ArrayList<>();
                KVCollection kv = dataSet.getFirstRow();
                List<FieldDefinition> list = dataSet.getSchema().getFields();
                for (FieldDefinition fieldDefinition : list) {
                    Object value = kv.getValue(fieldDefinition.getCode());
                    if(value != null){
                        String dataType = fieldDefinition.getDataType();
                        IBasicType localValue = DataType.convertToPrimitive(value, dataType);
                        TwinEntityPropertyDto propertyDto = TwinEntityPropertyDto.builder()
                                .propertyCode(PROPERTY_CODE + "·" + fieldDefinition.getCode())
                                .propertyDataType(DataType.toNebulaDataType(dataType))
                                .propertyValue(localValue.getStringValue())
                                .build();
                        propertyList.add(propertyDto);
                    }
                }
                digitalTwin.updateTwinEntityIntoGraph(entity.getTwinCode(), propertyList);
            }
        }catch (Exception e){
            log.error("添加图数据库 实体={}", entity.getEntityCode());
        }
    }

    @KLServiceDefinition(code = "setPropertyValues", name = "给本体某个属性的多个数字模型字段赋值", description = "给本体某个属性的多个数字模型字段赋值", category = CategoryType.ASPECT)
    public void setPropertyValues(
            @KLServiceParameter(code = "propertyName", name = "本体属性", description = "本体属性", dataType = "STRING", extraInfos = {"isRequired:true"}) String propertyName,
            @KLServiceParameter(code = "aspectPropValues", name = "数字模型字段", description = "SET_ASPECT_PROP_VALUES_DESC", dataType = "JSON", extraInfos = {"isRequired:true"}) JSONObject values,
            @KLServiceParameter(code = "entityCode", name = "本体实体编码", description = "本体实体编码", dataType = "STRING", extraInfos = {"isRequired:false"}) String entityCode
    ) throws Exception {
        //URL中的实体code
        String urlEntityCode = ThreadLocalUtil.getLocalStoreInfo().getEntityCode();
        //当前实体不为空且和线程上下文中的实体code不一致时,是切换实体赋值
        boolean chgToOtherEntity = StringUtils.isNotBlank(entityCode) && !entityCode.equals(urlEntityCode);
        if (chgToOtherEntity && !hasTwinEntity(entityCode)) {
            log.warn("EntityCode [{}] doesn't exist!", entityCode);
            throw StatusCodeException.error(StatusCode.E_BAD_REQUEST, "EntityCode doesn't exist!");
        }
        //entityDataId是区分一个实体不同存储区域的标志,物化图谱中的数据会保存到不同的缓存区域
        //TODO 通过entityCode查找其组织实体code,即为图谱code
        String entityDataId = igniteCacheAble.getString(Constant.ENTITY_MAPPING_PRE + entityCode + "_"  );
        assert StringUtils.isNotBlank(entityDataId) : "Entity data id is lost.";

        LocalStoreInfo newStoreInfo = ThreadLocalUtil.getLocalStoreInfo().clone();
        newStoreInfo.setEntityCode(entityCode);
        newStoreInfo.setEntityDataId(entityDataId);

        try (DigitalEntityReserver reserver = new DigitalEntityReserver(newStoreInfo)) {
            setPropertyValues(propertyName, values);
        }
    }

}
