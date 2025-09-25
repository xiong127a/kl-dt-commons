package com.zb.kl.kldtskeleton.skeleton;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateTime;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.extra.pinyin.PinyinUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.zb.kl.kldtcommons.common.Constant;
import com.zb.kl.kldtcommons.common.exceptions.StatusCode;
import com.zb.kl.kldtcommons.common.exceptions.StatusCodeException;
import com.zb.kl.kldtcommons.entity.DigitalTwinEntity;
import com.zb.kl.kldtcommons.entity.DigitalTwinEntityAlignment;
import com.zb.kl.kldtcommons.entity.dto.knowledgeGraph.*;
import com.zb.kl.kldtcommons.entity.dto.knowledgeGraph.createSubGraph.RelationPropertyCodeAndValueDto;
import com.zb.kl.kldtcommons.entity.dto.knowledgeGraph.statistics.KGPropertyCodeAndValuesDto;
import com.zb.kl.kldtcommons.entity.dto.knowledgeGraph.statistics.KGTwinCodeAndPropertiesDto;
import com.zb.kl.kldtcommons.utils.response.Response;
import com.zb.kl.kldtmetadata.metadata.FieldDefinition;
import com.zb.kl.kldtmetadata.metadata.annotations.*;
import com.zb.kl.kldtmetadata.types.CategoryType;
import com.zb.kl.kldtmetadata.types.ConfType;
import com.zb.kl.kldtmetadata.types.DataSet;
import com.zb.kl.kldtmetadata.types.basictypes.APIResponse;
import com.zb.kl.kldtmetadata.types.basictypes.BasicBoolean;
import com.zb.kl.kldtmetadata.types.basictypes.BasicString;
import com.zb.kl.kldtmetadata.types.collections.KVCollection;
import com.zb.kl.kldtmetadata.utils.DataSchemaDefinitionFactory;
import com.zb.kl.kldtmetadata.utils.DataSetInstanceFactory;
import com.zb.kl.kldtppp.entity.dto.ColumnDefinition;
import com.zb.kl.kldtppp.entity.dto.ColumnValue;
import com.zb.kl.kldtppp.entity.dto.NGQLQueryDto;
import com.zb.kl.kldtppp.entity.dto.TableData;
import com.zb.kl.kldtppp.graphdb.GraphDBOperations;
import com.zb.kl.kldtppp.manticoresearch.EmbeddingSearchService;
import com.zb.kl.kldtskeleton.entity.LocalStoreInfo;
import com.zb.kl.kldtskeleton.managers.DigitalTwinManager;
import com.zb.kl.kldtskeleton.mapper.DigitalTwinEntityAlignmentMapper;
import com.zb.kl.kldtskeleton.mapper.DigitalTwinEntityMapper;
import com.zb.kl.kldtskeleton.skeleton.service.KnowledgeGraphService;
import com.zb.kl.kldtskeleton.utils.DigitalEntityReserver;
import com.zb.kl.kldtskeleton.utils.SpringContextUtil;
import com.zb.kl.kldtskeleton.utils.ThreadPoolUtil;
import lombok.AccessLevel;
import lombok.experimental.Accessors;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.json.JSONArray;
import org.json.JSONObject;

import java.util.*;
import java.util.concurrent.ThreadPoolExecutor;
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

    private static final String vectorTableName = "digital_twin_entity";
    private static final List<String> vectorFieldName = List.of("abilityCode","entityId","entityCode","entityName","twinId","twinCode","twinName","organizationId","organizationCode","attributes","entityAttributesVector-float_vector");
    private static final DigitalTwinEntityMapper entityMapper = SpringContextUtil.getBean(DigitalTwinEntityMapper.class);
    private static final EmbeddingSearchService searchService = SpringContextUtil.getBean(EmbeddingSearchService.class);
    private static final DigitalTwinEntityAlignmentMapper alignmentMapper = SpringContextUtil.getBean(DigitalTwinEntityAlignmentMapper.class);

    private static final KnowledgeGraphService knowledgeGraphService = SpringContextUtil.getBean(KnowledgeGraphService.class);
    private static final DigitalTwinEntityMapper digitalTwinEntityMapper = SpringContextUtil.getBean(DigitalTwinEntityMapper.class);
    private static final GraphDBOperations graphDBOperations = SpringContextUtil.getBean(GraphDBOperations.class);

    private static final String STATUS = "status";
    private static final String MESSAGE = "message";
    private final ThreadPoolExecutor poolExecutor = ThreadPoolUtil.createThreadPool();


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
        return APIResponse.success(response.getData());
    }

    @KLServiceDefinition(code = "queryKnowledgeGraph", name = "查询全量知识图谱", description = "查询全量知识图谱", category = CategoryType.KNOWLEDGEGRAPH)
    @KLServiceResult(code = "result", name = "执行结果", description = "执行结果", dataType = "APIResponse")
    public APIResponse<Object> queryKnowledgeGraph(
            @KLServiceParameter(code = "startTime", name = "开始时间", description = "开始时间,格式:2025-09-01 10:00:00", dataType = "STRING", extraInfos = {"isRequired: false"}) String startTime,
            @KLServiceParameter(code = "endTime", name = "结束时间", description = "结束时间,格式:2025-09-03 12:00:00", dataType = "STRING", extraInfos = {"isRequired: false"}) String endTime,
            @KLServiceParameter(code = "queryType", name = "查询方式", description = "查询方式:1-精确查询;2-模糊查询", dataType = "STRING", extraInfos = {"isRequired: false"}) String queryType,
            @KLServiceParameter(code = "queryContent", name = "查询内容,实体名或关系名", description = "查询内容,实体名或关系名", dataType = "STRING", extraInfos = {"isRequired: false"}) String queryContent,
            @KLServiceParameter(code = "twinCodeAndProperties", name = "本体属性过滤条件", description = "本体属性过滤条件", dataType = "JSON_ARRAY", extraInfos = {"isRequired:false"}) List<JSONObject> twinCodeAndProperties
    ) throws Exception {
        return knowledgeGraphService.queryKnowledgeGraph(startTime, endTime, queryType, queryContent, twinCodeAndProperties);
    }

    @KLServiceDefinition(code = "createSubKnowledgeGraph", name = "创建知识图谱子图", description = "创建知识图谱子图", category = CategoryType.KNOWLEDGEGRAPH)
    @KLServiceResult(code = "result", name = "执行结果", description = "执行结果", dataType = "APIResponse")
    public APIResponse<Object> createSubKnowledgeGraph(
            @KLServiceParameter(code = "abilityCode", name = "能力中心code", description = "能力中心code", dataType = "STRING", extraInfos = {"isRequired:true"}) String abilityCode,
            @KLServiceParameter(code = "organizationId", name = "全量图谱id", description = "全量图谱id", dataType = "STRING", extraInfos = {"isRequired:true"}) String organizationId,
            @KLServiceParameter(code = "subGraphCode", name = "子图编码", description = "子图编码", dataType = "STRING", extraInfos = {"isRequired:true"}) String subGraphCode,
            @KLServiceParameter(code = "subGraphName", name = "子图名称", description = "子图名称", dataType = "STRING", extraInfos = {"isRequired:true"}) String subGraphName,
            @KLServiceParameter(code = "subGraphDesc", name = "子图描述", description = "子图描述", dataType = "STRING", extraInfos = {"isRequired:false"}) String subGraphDesc,
            @KLServiceParameter(code = "notifyURL", name = "抽取结果回调通知接口地址", description = "抽取结果是异步的,抽取完后通知到这个接口", dataType = "STRING", extraInfos = {"isRequired:false"}) String notifyURL,
            @KLServiceParameter(code = "queryParams", name = "查询条件", description = "查询条件,必填", dataType = "JSON", extraInfos = {"isRequired:true"}) JSONObject queryParams
    ) throws Exception {
        log.info("createSubKnowledgeGraph 入参abilityCode={},organizationId={}, subGraphCode={}, subGraphName={}, subGraphDesc={}, notifyURL={} queryParams={}", abilityCode, organizationId, subGraphCode, subGraphName, subGraphDesc, notifyURL, queryParams);
        return knowledgeGraphService.createSubKnowledgeGraph(abilityCode, organizationId, subGraphCode, subGraphName, subGraphDesc, notifyURL, queryParams);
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
            @KLServiceParameter(code = "graphCode", name = "子图编码", description = "子图编码", dataType = "STRING", extraInfos = {"isRequired: true"}) String graphCode,
            @KLServiceParameter(code = "kGEntityCode", name = "图谱实体code", description = "图谱实体code", dataType = "STRING", extraInfos = {"isRequired: true"}) String kGEntityCode,
            @KLServiceParameter(code = "relations", name = "关系属性", description = "关系属性", dataType = "JSON_ARRAY", extraInfos = {"isRequired:false"}) List<JSONObject> relations
    ) throws Exception {
        log.info("getRelaEntitiesByEntityCodeAndRelation入参graphCode={}, kGEntityCode= {}, relations={}", graphCode, kGEntityCode, relations);
       return knowledgeGraphService.getRelaEntitiesByEntityCodeAndRelation(graphCode, kGEntityCode, relations);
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
        List<DigitalTwinEntity> entitieList = entityMapper.selectList(qw);
        if(entitieList == null || entitieList.isEmpty()){
            return;
        }
        // 创建向量表
        createVectorizerTable();

        Map<String, DigitalTwinEntity> entityMap = new HashMap<>();
        // 添加向量数据
        for(DigitalTwinEntity entity : entitieList){
            TableData tableData = new TableData();
            List<ColumnValue> documentData = new ArrayList<>();
            tableData.setDocumentData(documentData);
            tableData.setTableName(vectorTableName);
            // 添加列数据
            addColumnValue(tableData, entity);
            // 获取孪生体实例对象
            DigitalTwin digitalTwin = DigitalTwinManager.getInstance().getEntity(entity.getTwinCode());
            if (null == digitalTwin) {
                log.error("实体相似性检测1 没有当前孪生体 {}", entity.getTwinCode());
                continue;
            }
            if(digitalTwin.getProperties() == null){
                log.error("实体相似性检测 孪生体 {} 属性为空", entity.getTwinCode());
                continue;
            }
            // 实体属性添加向量库
            entityPropToVector(entity, digitalTwin, tableData);
            entityMap.put(entity.getId(), entity);
        }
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

            Map<String, String> attrEntity = new HashMap<>();
            Set<String> idList = new HashSet<>();
            List<String> attributes = new ArrayList<>();
            JSONObject properties = entityPropToVector(entity, digitalTwin, null);
            String matchStr = properties.toString();
            Map<String, Object> filterCollection = new HashMap<>();
            filterCollection.put("abilityCode", entity.getAbilityCode());
            filterCollection.put("twinCode", entity.getTwinCode());
//            filterCollection.put("organizationCode", entity.getOrganizationCode());
            System.out.println("matchStr = "+matchStr);
            Object obj = searchService.compoundQuery(20, matchStr, "entityAttributesVector", vectorTableName, filterCollection);
            System.out.println("向量结果 = "+ obj);

            JSONObject object = new JSONObject( obj);
            if(object.has("hits")){
                object = object.getJSONObject("hits");
                JSONArray hits = object.getJSONArray("hits");
                for (int i = 0; i < hits.length(); i++) {
                    JSONObject hit = hits.getJSONObject(i);
                    JSONObject source = hit.getJSONObject("source");
                    attributes.add(source.getString("attributes"));
                    idList.add(source.getString("entityid"));
                    attrEntity.put(source.getString("attributes"), source.getString("entityid"));
                }
            }

            Date now = new DateTime();
            idList.add(entity.getId());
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
                    alignment.setStatusFlag(1);
                    alignment.setCreateTime( now).setUpdateTime( now);
                    alignmentMapper.insert(alignment);
                }
                alignmentQW.clear();
                continue;
            }

            // 查询被召回的实体 有没有主实体
            alignmentQW.in(DigitalTwinEntityAlignment::getTargetEntityId, idList);
            List<DigitalTwinEntityAlignment> alignmentList = alignmentMapper.selectList(alignmentQW);
            alignmentQW.clear();
            String result = searchService.getReranker(matchStr, attributes);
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
                        .filter(j -> j.getDouble("relevance_score") > 0.5)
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
                        // 怎么通过 txtJson 属性获取实体ID

                        String id = attrEntity.get(txtJson.toString());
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
                            String id = attrEntity.get(txtJson.toString());
                            // 过滤掉主实体 以及 已存在的待融合实体
                            if(alignment.getTargetEntityId().equals(id) || map.containsKey(id) || idSet.contains(id)){
                                continue;
                            }
                            JSONObject fObj = new JSONObject();
                            DigitalTwinEntity fEntity = entityMap.get(id);
                            fObj.put("entityId", fEntity.getId());
                            fObj.put("entityCode", fEntity.getEntityCode());
                            fObj.put("entityName", fEntity.getEntityName());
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
                String pId = attrEntity.get(text);
                DigitalTwinEntity pEntity = entityMap.get(pId);
                entityIdSet.add(pId);
                DigitalTwinEntityAlignment alignment = new DigitalTwinEntityAlignment();
                alignment.setTargetEntityId(pId);
                alignment.setTargetEntityCode(pEntity.getEntityCode());
                alignment.setTargetEntityName(pEntity.getEntityName());
                alignment.setTwinId(entity.getTwinId());
                alignment.setTwinCode(entity.getTwinCode());
                alignment.setTwinName(entity.getTwinName());
                alignment.setAbilityCode(entity.getAbilityCode());

                JSONArray fArray = new JSONArray();
                for(JSONObject json : resultsList){
                    String  t = json.getJSONObject("document").getString("text");
                    JSONObject txtJson = new JSONObject(t);
                    String id = attrEntity.get(txtJson.toString());
                    DigitalTwinEntity fEntity = entityMap.get(id);
                    JSONObject fObj = new JSONObject();
                    fObj.put("entityId", fEntity.getId());
                    fObj.put("entityCode", fEntity.getEntityCode());
                    fObj.put("entityName", fEntity.getEntityName());
                    fArray.put(fObj);
                    entityIdSet.add(id);
                }
                alignment.setEntityBlend(fArray.toString());
                alignment.setStatusFlag(1);
                alignment.setCreateTime( now).setUpdateTime( now);
                alignmentMapper.insert(alignment);
            }
        }
    }

    /**
     * 实体属性添加向量库
     */
    public JSONObject entityPropToVector(DigitalTwinEntity entity, DigitalTwin digitalTwin, TableData tableData){
        //设置上级组织与新建实体的包含关系
        LocalStoreInfo newStoreInfo = LocalStoreInfo.builder()
                .abilityCode(entity.getAbilityCode())
                .twinCode(entity.getTwinCode())
                .entityCode(entity.getEntityCode())
                .entityDataId(entity.getEntityCode())
                .build();
        JSONObject map = new JSONObject();
        map.put("entityName", entity.getEntityName());
        JSONArray array = new JSONArray();
        map.put("propertyList", array);
        try (DigitalEntityReserver ignored = new DigitalEntityReserver(newStoreInfo)) {
            for(Map.Entry<String, DigitalTwinProperty> entry : digitalTwin.getProperties().entrySet()){
                String propertyCode = entry.getKey();
                if(isInnerProperty(propertyCode)){
                    continue;
                }
                DataSet dataSet = digitalTwin.getAspectValues(propertyCode, null);
                if(dataSet.isEmpty()){
                    log.error("当前孪生体 = {},没有此属性 = {}", entity.getTwinCode(), propertyCode);
                    return null;
                }
                JSONObject property = new JSONObject();
                JSONObject attributes = new JSONObject();
                KVCollection kv = dataSet.getFirstRow();
                List<FieldDefinition> list = dataSet.getSchema().getFields();
                for (FieldDefinition fieldDefinition : list) {
                    Object value = kv.getValue(fieldDefinition.getCode());
                    if(value != null){
                        attributes.put(fieldDefinition.getCode(), value);
                    }
                }
                property.put("attributes", attributes);
                property.put("propertyCode", entry.getValue().getPropertyDefinition().getName());
                array.put( property);
            }
            if(tableData != null){
                Map<String, Object> queryConditions = new HashMap<>();
                queryConditions.put("entityId", entity.getId());
                queryConditions.put("entityCode", entity.getEntityCode());
                Object result = searchService.preciseSearch(queryConditions, vectorTableName, 0,1);
                JSONObject object = new JSONObject( result);
                if(object.has("hits")){
                    object = object.getJSONObject("hits");
                    if(object.getInt("total") == 0){
                        String entityAttributes = map.toString();
                        tableData.addColumnValue("attributes", entityAttributes, false);
                        tableData.addColumnValue("entityAttributesVector", entityAttributes, true);
                        searchService.insert(tableData);
                    }
                }
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        return map;
    }

    /**
     * 添加列值
     */
    public void addColumnValue(TableData tableData, DigitalTwinEntity entity){
        tableData.addColumnValue("abilityCode", entity.getAbilityCode(), false);
        tableData.addColumnValue("entityId", entity.getId(), false);
        tableData.addColumnValue("entityCode", entity.getEntityCode(), false);
        tableData.addColumnValue("entityName", entity.getEntityName(), false);
        tableData.addColumnValue("twinId", entity.getTwinId(), false);
        tableData.addColumnValue("twinCode", entity.getTwinCode(), false);
        tableData.addColumnValue("twinName", entity.getTwinName(), false);
        tableData.addColumnValue("organizationId", entity.getOrganizationId(), false);
        tableData.addColumnValue("organizationCode", entity.getOrganizationCode(), false);
    }

    /**
     * 创建向量表
     */
    public void createVectorizerTable(){
        String sql = "SHOW TABLES LIKE '"+vectorTableName+"'";
        Object result = searchService.exeSql(sql, true);
        if(result == null){
            return;
        }
        cn.hutool.json.JSONArray array =  JSONUtil.parseArray(result);
        cn.hutool.json.JSONObject object = array.getJSONObject(0);
        if(object.getInt("total") > 0){
            array = object.getJSONArray("data");
            for(int i = 0; i < array.size(); i++){
                cn.hutool.json.JSONObject item = array.getJSONObject(i);
                // 判断表是否存在
                if(vectorTableName.equals(item.getStr("Table"))){
                    return;
                }
            }
        }
        List<ColumnDefinition> columns = new ArrayList<>();
        for(String fieldName : vectorFieldName){
            ColumnDefinition column = new ColumnDefinition();
            column.setTableName(vectorTableName);
            String[] fieldNameArr = fieldName.split("-");
            if(fieldNameArr.length == 1){
                column.setColumnName(fieldName);
                column.setColumnType("string");
            }else{
                column.setColumnName(fieldNameArr[0]);
                column.setColumnType(fieldNameArr[1]);
                column.setIsVector(true);
            }
            columns.add(column);
        }
        searchService.create(columns);
    }
}
