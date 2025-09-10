package com.zb.kl.kldtskeleton.skeleton;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.StopWatch;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.extra.pinyin.PinyinUtil;
import com.alibaba.fastjson.JSON;
import com.zb.kl.kldtcommons.common.Constant;
import com.zb.kl.kldtcommons.common.exceptions.CommonException;
import com.zb.kl.kldtcommons.common.exceptions.StatusCode;
import com.zb.kl.kldtcommons.common.exceptions.StatusCodeException;
import com.zb.kl.kldtcommons.entity.DigitalTwinEntity;
import com.zb.kl.kldtcommons.entity.dto.knowledgeGraph.*;
import com.zb.kl.kldtcommons.entity.dto.knowledgeGraph.createSubGraph.CreateSubGraphParamsDto;
import com.zb.kl.kldtcommons.entity.dto.knowledgeGraph.createSubGraph.EntityPropertyDto;
import com.zb.kl.kldtcommons.entity.dto.knowledgeGraph.createSubGraph.RelationPropertyCodeAndValueDto;
import com.zb.kl.kldtcommons.entity.dto.knowledgeGraph.createSubGraph.TwinCodeAndPropertiesDto;
import com.zb.kl.kldtcommons.entity.vo.nebulaGraph.AttributeVo;
import com.zb.kl.kldtcommons.utils.response.Response;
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
import com.zb.kl.kldtppp.entity.dto.NGQLQueryDto;
import com.zb.kl.kldtppp.graphdb.GraphDBOperations;
import com.zb.kl.kldtskeleton.entity.LocalStoreInfo;
import com.zb.kl.kldtskeleton.managers.DigitalTwinManager;
import com.zb.kl.kldtskeleton.managers.ResourceManager;
import com.zb.kl.kldtskeleton.mapper.DigitalTwinEntityMapper;
import com.zb.kl.kldtskeleton.resource.entity.DigitalTwinEntityService;
import com.zb.kl.kldtskeleton.utils.DigitalEntityReserver;
import com.zb.kl.kldtskeleton.utils.SpringContextUtil;
import com.zb.kl.kldtskeleton.utils.ThreadPoolUtil;
import lombok.AccessLevel;
import lombok.experimental.Accessors;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.poi.ss.formula.functions.T;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.Future;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

/**
 * 知识图谱为组织下位
 */
@Slf4j
@Accessors(chain = true)
@FieldDefaults(level = AccessLevel.PRIVATE)
@KLConfigurationTables(definitions = {
    @KLConfigurationTable(code = "KGNebulaEdgeSchema", name = "知识图谱关系表字段定义", description = "知识图谱关系表字段定义,即Nebula中Edge Type定义", hidden = false, multiRow = true, order = -1002, type = ConfType.MCP, items = {
        @KLFieldDefinition(code = "propertyName", name = "字段名", dataType = "STRING", description = "字段名", ordinal = 1, extraInfos = {"isRequired:true"}),
        @KLFieldDefinition(code = "dataType", name = "字段类型", dataType = "STRING", description = "字段类型", ordinal = 2, extraInfos = {"isRequired:true"}),
        @KLFieldDefinition(code = "allowNull", name = "是否可为空", dataType = "STRING", description = "是否可为空:NULL-可为空;NOT NULL-不可为空", ordinal = 3, extraInfos = {"isRequired:true"}),
        @KLFieldDefinition(code = "defautlValue", name = "默认值", dataType = "STRING", description = "默认值", ordinal = 4, extraInfos = {"isRequired:false"}),
        @KLFieldDefinition(code = "comment", name = "描述", dataType = "STRING", description = "描述", ordinal = 5, extraInfos = {"isRequired:false"})
    })
})
@KLDigitalTwin(code = "KnowledgeGraph", name = "知识图谱", description = "知识图谱")
public class KnowledgeGraph extends OrganizationModel {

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
            @KLServiceParameter(code = "queryContent", name = "查询内容", description = "查询内容", dataType = "STRING", extraInfos = {"isRequired: false"}) String queryContent
    ) throws Exception {
        try {
            String ngql = "";
            //边关系属性查询条件,要区分精确还是模糊,默认为精确
            String relationQuery = " == \"" + queryContent + "\" ";;
            //符合条件的实体
            List<DigitalTwinEntity> entityList = null;
            //有搜索条件时
            if (StrUtil.isNotEmpty(startTime) || StrUtil.isNotEmpty(endTime) || StrUtil.isNotEmpty(queryContent)) {
                if ("1".equalsIgnoreCase(queryType)) {
                    //通过实体名精确查
                    entityList = digitalTwinEntityMapper.getAllEntityByTimeAndEntityName(startTime, endTime, queryContent);
                } else if ("2".equalsIgnoreCase(queryType)) {
                    //通过实体名模糊查
                    entityList = digitalTwinEntityMapper.getEntityListByTimeAndEntityNameFuzzy(startTime, endTime, queryContent);
                    relationQuery = " =~ \".*" + queryContent + ".*\" ";
                }
            }

            // 如果有实体code，则构建NGQL查询语句
            if (CollUtil.isNotEmpty(entityList)) {
                // 收集所有实体代码
                List<String> entityCodes = new ArrayList<>();
                for (DigitalTwinEntity digitalTwinEntity : entityList) {
                    entityCodes.add(digitalTwinEntity.getEntityCode());
                }
                StringBuilder entityCodesBuilder = new StringBuilder();
                entityCodesBuilder.append("[");
                for (int i = 0; i < entityCodes.size(); i++) {
                    entityCodesBuilder.append("\"").append(entityCodes.get(i)).append("\"");
                    if (i < entityCodes.size() - 1) {
                        entityCodesBuilder.append(", ");
                    }
                }
                entityCodesBuilder.append("]");

                String entityCodesStr = entityCodesBuilder.toString();

                ngql = "MATCH (a)-[e:knowledge_ENTITY_KnowledgeGraph]->(b) " +
                        " WHERE id(a) IN " + entityCodesStr +
                        " OR id(b) IN " + entityCodesStr;
                if (StrUtil.isNotEmpty(queryContent)){
                    ngql += " OR e.relationName " + relationQuery;
                }
            }else{
                //只有queryContent时
                if (StrUtil.isNotEmpty(queryContent)){
                    ngql = "MATCH (a)-[e:knowledge_ENTITY_KnowledgeGraph]->(b) " +
                            " WHERE e.relationName " + relationQuery;
                }
            }

            if (StrUtil.isEmpty(ngql)){
                ngql = "MATCH (a)-[e:knowledge_ENTITY_KnowledgeGraph]->(b)";
            }

            ngql += " RETURN properties(a) as startTag,properties(b) as endTag,e LIMIT 3000";

            NGQLQueryDto request = NGQLQueryDto.builder()
                    .nGQL(ngql)
                    .build();
            Response response = graphDBOperations.executeNGQL(request);
            return APIResponse.success(response.getData());
        } catch (Exception e) {
            log.error("queryKnowledgeGraph异常,e={}", e);
        }
        return APIResponse.success();
    }

    /**
     * 从全量图谱中查询要构建子图的数据,构建子图时的数据来源
     * @param keyWordList
     * @param domainList
     * @param startTime
     * @param endTime
     * @return
     * @throws Exception
     */
    @KLServiceDefinition(code = "queryDataFromFullKnowledgeGraph", name = "从全量图谱中查询要构建子图的数据", description = "从全量图谱中查询要构建子图的数据", category = CategoryType.KNOWLEDGEGRAPH)
    @KLServiceResult(code = "result", name = "执行结果", description = "执行结果", dataType = "APIResponse")
    public APIResponse<Object> queryDataFromFullKnowledgeGraph(
            @KLServiceParameter(code = "keyWordList", name = "关键词", description = "关键词(实体名或关系名)", dataType = "String_Array", extraInfos = {"isRequired:true"}) List<String> keyWordList,
            @KLServiceParameter(code = "twinCodeList", name = "面向领域(本体编码)", description = "面向领域(本体编码)", dataType = "String_Array", extraInfos = {"isRequired:false"}) List<String> twinCodeList,
            @KLServiceParameter(code = "startTime", name = "开始时间", description = "开始时间,格式:2025-09-01 10:00:00", dataType = "STRING", extraInfos = {"isRequired: false"}) String startTime,
            @KLServiceParameter(code = "endTime", name = "结束时间", description = "结束时间,格式:2025-09-03 12:00:00", dataType = "STRING", extraInfos = {"isRequired: false"}) String endTime
    ) throws Exception {
        try {
            if (CollUtil.isEmpty(keyWordList)){
                return APIResponse.failure(-1, "关键词keyWordList不能为空");
            }

            String ngql = "MATCH (a)-[e:knowledge_ENTITY_KnowledgeGraph]->(b) ";
            //符合条件的实体
            List<DigitalTwinEntity> entityList = null;
            //有搜索条件时
            entityList = digitalTwinEntityMapper.getEntityListByTwinCodeEntityNameTime(startTime, endTime, keyWordList, twinCodeList);

            // 如果有实体code，则构建NGQL查询语句
            if (CollUtil.isNotEmpty(entityList)) {
                // 收集所有实体代码
                List<String> entityCodes = new ArrayList<>();
                for (DigitalTwinEntity digitalTwinEntity : entityList) {
                    entityCodes.add(digitalTwinEntity.getEntityCode());
                }
                StringBuilder entityCodesBuilder = new StringBuilder();
                entityCodesBuilder.append("[");
                for (int i = 0; i < entityCodes.size(); i++) {
                    entityCodesBuilder.append("\"").append(entityCodes.get(i)).append("\"");
                    if (i < entityCodes.size() - 1) {
                        entityCodesBuilder.append(", ");
                    }
                }
                entityCodesBuilder.append("]");

                String entityCodesStr = entityCodesBuilder.toString();

                ngql += " WHERE id(a) IN " + entityCodesStr +
                        " OR id(b) IN " + entityCodesStr +
                        " RETURN properties(a) as startTag,properties(b) as endTag,e LIMIT 3000";
                //关键词不为空时,加上关系查询
                /*if (CollUtil.isNotEmpty(keyWordList)){
                    ngql += " OR e.relationName =~ \".*" + queryContent + ".*\" ";
                }*/
            }else{
                return APIResponse.failure(-1, "没有符合条件数据");
            }

            NGQLQueryDto request = NGQLQueryDto.builder()
                    .nGQL(ngql)
                    .build();
            Response response = graphDBOperations.executeNGQL(request);
            return APIResponse.success(response.getData());
        } catch (Exception e) {
            log.error("queryDataFromFullKnowledgeGraph异常,e={}", e);
        }
        return APIResponse.success();
    }

    /**
     * 创建知识图谱子图
     * @param keyWordList
     * @param domainList
     * @param startTime
     * @param endTime
     * @return
     * @throws Exception
     */
    @KLServiceDefinition(code = "createSubKnowledgeGraph", name = "创建知识图谱子图", description = "创建知识图谱子图", category = CategoryType.KNOWLEDGEGRAPH)
    @KLServiceResult(code = "result", name = "执行结果", description = "执行结果", dataType = "APIResponse")
    public APIResponse<Object> createSubKnowledgeGraph(
            @KLServiceParameter(code = "abilityCode", name = "能力中心code", description = "能力中心code", dataType = "STRING", extraInfos = {"isRequired:true"}) String abilityCode,
            @KLServiceParameter(code = "organizationId", name = "全量图谱id", description = "全量图谱id", dataType = "STRING", extraInfos = {"isRequired:true"}) String organizationId,
            @KLServiceParameter(code = "subGraphCode", name = "子图编码", description = "子图编码", dataType = "STRING", extraInfos = {"isRequired:true"}) String subGraphCode,
            @KLServiceParameter(code = "subGraphName", name = "子图名称", description = "子图名称", dataType = "STRING", extraInfos = {"isRequired:true"}) String subGraphName,
            @KLServiceParameter(code = "subGraphDesc", name = "子图描述", description = "子图描述", dataType = "STRING", extraInfos = {"isRequired:false"}) String subGraphDesc,
            @KLServiceParameter(code = "queryParams", name = "查询条件", description = "查询条件,必填", dataType = "JSON", extraInfos = {"isRequired:true"}) JSONObject queryParams
    ) throws Exception {
        log.info("createSubKnowledgeGraph 入参organizationId={}, subGraphCode={}, subGraphName={}, subGraphDesc={}, queryParams={}", organizationId, subGraphCode, subGraphName, subGraphDesc, queryParams);
        try {
            if (StrUtil.isEmpty(abilityCode)){
                return APIResponse.failure(-1, "能力中心code不能为空");
            }

            //subGraphCode必须以ENTITY_开头
            if (!subGraphCode.startsWith("ENTITY_")){
                return APIResponse.failure(-1, "子图编码subGraphCode必须以ENTITY_开头");
            }

            if (queryParams == null){
                return APIResponse.failure(-1, "查询条件不能为空");
            }

            /**
             * 组装本体、属性条件
             *
             *
             */
            StringBuilder entityCondition = new StringBuilder();
            //将JSONObject转为实体CreateSubGraphParamsDto
            String queryParamsString = queryParams.toString();
            CreateSubGraphParamsDto createSubGraphParamsDto = JSON.parseObject(queryParamsString, CreateSubGraphParamsDto.class);

            if (CollUtil.isNotEmpty(createSubGraphParamsDto.getTwinCodeAndProperties())){
                entityCondition.append(" AND (");
                boolean firstTwin = true;
                for (TwinCodeAndPropertiesDto twinCodeAndProperty : createSubGraphParamsDto.getTwinCodeAndProperties()) {
                    String twinCode = twinCodeAndProperty.getTwinCode();
                    if (StrUtil.isEmpty(twinCode)){
                        continue;
                    }
                    List<EntityPropertyDto> properties = twinCodeAndProperty.getProperties();
                    if (CollUtil.isEmpty(properties)) {
                        continue;
                    }
                    
                    if (!firstTwin) {
                        entityCondition.append(" OR ");
                    }
                    firstTwin = false;
                    
                    entityCondition.append("(");
                    for (int i = 0; i < properties.size(); i++) {
                        EntityPropertyDto property = properties.get(i);
                        String propertyCode = property.getPropertyCode();
                        String condition = property.getCondition();
                        //属性值
                        List<String> propertyValues = property.getPropertyValues();
                        
                        if (i > 0) {
                            entityCondition.append(" OR ");
                        }
                        entityCondition.append("a.twin_entity_").append(twinCode).append(".").append(propertyCode);
                        if ("IN".equalsIgnoreCase(condition)) {
                            entityCondition.append(" IN [");
                            for (int j = 0; j < propertyValues.size(); j++) {
                                if (j > 0) {
                                    entityCondition.append(", ");
                                }
                                entityCondition.append("'").append(propertyValues.get(j)).append("'");
                            }
                            entityCondition.append("]");
                        } else {
                            // 其他条件处理
                            entityCondition.append(" ").append(condition).append(" '").append(propertyValues.get(0)).append("'");
                        }
                    }
                    entityCondition.append(")");
                }
                entityCondition.append(")");
            }

            //组装关系条件
            StringBuilder relationCondition = new StringBuilder();
            List<RelationPropertyCodeAndValueDto> relations = createSubGraphParamsDto.getRelations();
            if (CollUtil.isNotEmpty(relations)){
                relationCondition.append(" AND (");
                for (int i = 0; i < relations.size(); i++) {
                    if (i > 0) {
                        relationCondition.append(" OR ");
                    }
                    RelationPropertyCodeAndValueDto relation = relations.get(i);

                    /**
                     * 关系属性和关系值,接拼成下面的格式
                     * 单个值：AND e.relationName == '对抗'
                     * 多个值：AND e.relationName IN ['对抗', '协同']
                     */
                    String relationPropertyCode = relation.getRelationPropertyCode();
                    String condition = relation.getCondition();
                    List<String> relationPropertyValues = relation.getRelationPropertyValues();
                    //编码、条件和值都不为空时才组合条件
                    if (StrUtil.isNotEmpty(relationPropertyCode) && StrUtil.isNotEmpty(condition) && CollUtil.isNotEmpty(relationPropertyValues)){
                        relationCondition.append("e.").append(relationPropertyCode);
                        if ("IN".equalsIgnoreCase(condition)) {
                            relationCondition.append(" IN [");
                            for (int j = 0; j < relationPropertyValues.size(); j++) {
                                if (j > 0) {
                                    relationCondition.append(", ");
                                }
                                relationCondition.append("\"").append(relationPropertyValues.get(j)).append("\"");
                            }
                            relationCondition.append("]");
                        }else{
                            relationCondition.append(" ").append(condition).append(" \"").append(relationPropertyValues.get(0)).append("\"");
                        }
                    }
                }
                relationCondition.append(")");
            }

            String ngql = "MATCH (a)-[e:knowledge_ENTITY_KnowledgeGraph]->(b) WHERE 1==1 ";
            // 添加实体属性条件
            if (entityCondition.length() > 0) {
                ngql += entityCondition.toString();
            }
            
            // 添加关系属性条件
            if (relationCondition.length() > 0) {
                ngql += relationCondition.toString();
            }
            //生成插入子图的nGQL,子图名为:knowledge_【twinCode】
            ngql += " RETURN 'INSERT EDGE knowledge_"+subGraphCode+"(abilityCode,relationCode,relationName,linkType) VALUES \\\"' + id(a) + '\\\"->\\\"' + id(b) + '\\\"@' + rank(e) + ':(\\\"' + e.abilityCode + '\\\",\\\"' + e.relationCode + '\\\",\\\"' + e.relationName + '\\\",\\\"' + e.linkType + '\\\");' AS insert_stmt";

            log.info("生成插入子图的nGQL={}", ngql);
            NGQLQueryDto request = NGQLQueryDto.builder()
                    .nGQL(ngql)
                    .build();
            //取data->data中每个元素的row response={"code":100000,"msg":"请求成功！","data":[{"latencyInUs":20034,"spaceName":"kl_ability_center","data":[{"row":["INSERT EDGE knowledge_ENTITY_zyctzt(abilityCode,relationCode,relationName,linkType) VALUES \"ENTITY_zhongguo055xingquzhujianqianchuduimahaixia\"->\"ENTITY_meiriaoduikangbei2024donghaiduan\"@0:(\"kl_ability_center\",\"REF_duikang\",\"对抗\",\"O2M\");"]},{"row":["INSERT EDGE knowledge_ENTITY_zyctzt(abilityCode,relationCode,relationName,linkType) VALUES \"ENTITY_2024nian7yueyinduduizhongguogangtiezhengsho\"->\"ENTITY_2024nian8yuezhongyinjuxingdi22cibianjingshi\"@0:(\"kl_ability_center\",\"REF_duikang\",\"对抗\",\"O2M\");"]}],"columns":["insertNgql"],"errors":{"code":0}}]}
            Response response = graphDBOperations.executeNGQL(request);
            if (Response.success().getCode() == response.getCode()){
                // 处理返回的row数据
                List<AttributeVo> dataList = (List<AttributeVo>) response.getData();
                if (CollUtil.isNotEmpty(dataList)) {
                    //创建子图组织实体
                    String subGraphId = createSubGraphEntity(abilityCode, organizationId, subGraphCode, subGraphName, subGraphDesc);
                    if (subGraphId == null){
                        return APIResponse.failure(-1, "创建子图组织实体失败");
                    }
                    //抽取生成子图,此部分比较慢,开线程处理
                    Future<?> future = poolExecutor.submit(() -> {
                        log.info("开始抽取子图,子图实体code={}", subGraphCode);
                        StopWatch stopWatch = new StopWatch();
                        stopWatch.start();
                        extractSubGraph(organizationId, subGraphCode, subGraphName, subGraphDesc, dataList);
                        stopWatch.stop();
                        log.info("结束抽取子图,子图实体code={},耗时={}ms", subGraphCode, stopWatch.getTotal(TimeUnit.MILLISECONDS));
                    });
                    //将生成的子图id返回给前端
                    return APIResponse.success(0, "data中为生成的子图实体id", subGraphId);
                }else{
                    log.info("执行ngql={}没有符合条件的数据", ngql);
                    return APIResponse.success(0, "没有符合条件的数据");
                }
            }

            return APIResponse.success("生成子图中,请稍等...");
        } catch (Exception e) {
            log.error("queryDataFromFullKnowledgeGraph异常,e={}", e);
        }
        return APIResponse.success();
    }

    /**
     * 创建子图实体
     * @param organizationId
     * @param subGraphCode
     * @param subGraphName
     * @param subGraphDesc
     * @throws Exception
     */
    private String createSubGraphEntity(String abilityCode, String organizationId, String subGraphCode, String subGraphName, String subGraphDesc) throws Exception {
        try {
            DigitalTwinEntityService digitalTwinEntityService = (DigitalTwinEntityService) ResourceManager.getInstance().getEntity("DigitalTwinEntityService");
            String twinCode = "KnowledgeGraph";
            String twinName = "知识图谱";
            int entityType = 1;//1-组织实体
            LocalStoreInfo localStoreInfo = LocalStoreInfo.builder()
                    .twinCode(twinCode)
                    .abilityCode(abilityCode)
                    .entityCode(subGraphCode)
                    .entityDataId(subGraphCode).build();
            try (DigitalEntityReserver ignore = new DigitalEntityReserver(localStoreInfo)) {
                //addEntityDataSet={"code":0,"msg":"请求成功！","data":{"schema":[{"code":"status","dataType":"BOOLEAN","ordinal":0},{"code":"message","dataType":"STRING","ordinal":0}],"data":[{"message":"ae6702b5-df9b-4041-82f9-6fc9f3828680","status":true}]}}
                DataSet addEntityDataSet = digitalTwinEntityService.addOrganizationEntity(subGraphName, subGraphCode,
                        twinCode, twinName, organizationId, subGraphDesc,
                        getAbilityCode(), entityType, null, null, null, null);

                KVCollection firstRow = addEntityDataSet.getFirstRow();
                Boolean addEntityResult = (Boolean) firstRow.getValue("status");
                if (!addEntityResult) {
                    APIResponse.failure(-1, "生成子图失败,message={}" + firstRow.getStringValue("message"));
                }
                //生成的子图实体id
                String entityId = firstRow.getStringValue("message");
                return entityId;
            }
        } catch (Exception e) {
            log.error("createSubGraphEntity异常,e={}", e);
        }
        return null;
    }

    /**
     * 创建子图实体、创建EDGE表、插入数据
     * @param organizationId
     * @param subGraphCode
     * @param subGraphName
     * @param subGraphDesc
     * @param dataList
     * @throws Exception
     */
    private void extractSubGraph(String organizationId, String subGraphCode, String subGraphName, String subGraphDesc, List<AttributeVo> dataList) {
        try {
                /**
                 * 刚创建完EDGE后不可用,meta 服务先把 schema 写入，再由各 storaged 在下一个心跳周期（默认 10 s）内拉到本地缓存。只有等拉取完成，
                 * storage 才承认这条 edge type 存在，否则就会报edge not found、Storage Error: Vertex or edge not found 等错
                 */
                log.info("等待EDGE可用,11s...");
                Thread.sleep(11000);
                log.info("EDGE已可用");

                for (AttributeVo attributeVo : dataList) {
                    List<AttributeVo.DataBean> innerDataList = attributeVo.getData();
                    if (CollUtil.isNotEmpty(innerDataList)) {
                        for (AttributeVo.DataBean dataBean : innerDataList) {
                            List<String> rowList = dataBean.getRow();
                            if (CollUtil.isNotEmpty(rowList)) {
                                //插入新EDGE的语句
                                String insertNgql = rowList.get(0);
                                log.info("执行插入新EDGE的语句={}", insertNgql);
                                //执行ngql
                                this.executeNgql(null, insertNgql);
                            }
                        }
                    }
                }

        } catch (Exception e) {
            log.error("extractSubGraph异常,e={}", e);
        }
    }

    @KLServiceDefinition(code = "querySubKnowledgeGraph", name = "查询子图", description = "查询子图", category = CategoryType.KNOWLEDGEGRAPH)
    @KLServiceResult(code = "result", name = "执行结果", description = "执行结果", dataType = "APIResponse")
    public APIResponse<Object> querySubKnowledgeGraph(
            @KLServiceParameter(code = "graphCode", name = "子图编码", description = "子图编码", dataType = "STRING", extraInfos = {"isRequired: true"}) String graphCode,
            @KLServiceParameter(code = "twinCodeList", name = "面向领域(本体编码)", description = "面向领域(本体编码)", dataType = "String_Array", extraInfos = {"isRequired:false"}) List<String> twinCodeList,
            @KLServiceParameter(code = "queryContent", name = "查询内容", description = "查询内容", dataType = "STRING", extraInfos = {"isRequired: false"}) String queryContent,
            @KLServiceParameter(code = "startTime", name = "开始时间", description = "开始时间,格式:2025-09-01 10:00:00", dataType = "STRING", extraInfos = {"isRequired: false"}) String startTime,
            @KLServiceParameter(code = "endTime", name = "结束时间", description = "结束时间,格式:2025-09-03 12:00:00", dataType = "STRING", extraInfos = {"isRequired: false"}) String endTime
    ) throws Exception {
        try {
            if (StrUtil.isEmpty(graphCode)){
                return APIResponse.failure(-1, "子图编码graphCode不能为空");
            }
            //EDGE表名
            String edgeName = "knowledge_" + graphCode;

            StringBuffer ngqlBuffer = new StringBuffer();
            ngqlBuffer.append("MATCH (a)-[e:"+edgeName+"]->(b) ");

            List<DigitalTwinEntity> entityList = List.of();
            //有搜索条件时
            if (StrUtil.isNotEmpty(startTime) || StrUtil.isNotEmpty(endTime) || StrUtil.isNotEmpty(queryContent)) {
                //根据实体名模糊查
                entityList = digitalTwinEntityMapper.getEntityListByTimeAndEntityNameFuzzy(startTime, endTime, queryContent);
            }

            if (CollUtil.isNotEmpty(entityList)) {
                // 收集所有实体代码
                List<String> entityCodes = new ArrayList<>();
                for (DigitalTwinEntity digitalTwinEntity : entityList) {
                    entityCodes.add(digitalTwinEntity.getEntityCode());
                }
                StringBuilder entityCodesBuilder = new StringBuilder();
                entityCodesBuilder.append("[");
                for (int i = 0; i < entityCodes.size(); i++) {
                    entityCodesBuilder.append("\"").append(entityCodes.get(i)).append("\"");
                    if (i < entityCodes.size() - 1) {
                        entityCodesBuilder.append(", ");
                    }
                }
                entityCodesBuilder.append("]");

                String entityCodesStr = entityCodesBuilder.toString();

                ngqlBuffer.append(" WHERE id(a) IN ").append(entityCodesStr)
                        .append(" OR id(b) IN " + entityCodesStr);
                if (StrUtil.isNotEmpty(queryContent)){
                    ngqlBuffer.append(" OR e.relationName =~ \".*" + queryContent + ".*\" ");
                }
            }else{
                //搜索条件不为空时
                if (StrUtil.isNotEmpty(queryContent)){
                    ngqlBuffer.append(" WHERE e.relationName =~ \".*" + queryContent + ".*\" ");
                }
            }

            ngqlBuffer.append(" RETURN properties(a) as startTag,properties(b) as endTag,e LIMIT 10000");

            NGQLQueryDto request = NGQLQueryDto.builder()
                    .nGQL(ngqlBuffer.toString())
                    .build();
            Response response = graphDBOperations.executeNGQL(request);
            return APIResponse.success(response.getData());
        } catch (Exception e) {
            log.error("queryKnowledgeGraph异常,e={}", e);
        }
        return APIResponse.success();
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

}
