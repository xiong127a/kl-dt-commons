package com.zb.kl.kldtskeleton.resource.entity;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.http.HttpUtil;
import com.google.common.collect.Lists;
import com.zb.kl.kldtcommons.common.Constant;
import com.zb.kl.kldtcommons.common.exceptions.StatusCode;
import com.zb.kl.kldtcommons.common.exceptions.StatusCodeException;
import com.zb.kl.kldtcommons.entity.DigitalTwinEntity;
import com.zb.kl.kldtcommons.entity.DigitalTwinEntityAlias;
import com.zb.kl.kldtcommons.entity.DigitalTwinEntityRelation;
import com.zb.kl.kldtcommons.entity.TwinEntityQuery;
import com.zb.kl.kldtcommons.jdbckl.KLJdbc;
import com.zb.kl.kldtcommons.jdbckl.handler.ResultSetHandler;
import com.zb.kl.kldtcommons.utils.SnowflakeIdWorker;
import com.zb.kl.kldtmetadata.metadata.DataSchemaDefinition;
import com.zb.kl.kldtmetadata.metadata.FieldDefinition;
import com.zb.kl.kldtmetadata.metadata.RelationshipDefinition;
import com.zb.kl.kldtmetadata.metadata.TwinningDefinition;
import com.zb.kl.kldtmetadata.metadata.annotations.KLResources;
import com.zb.kl.kldtmetadata.metadata.annotations.KLServiceDefinition;
import com.zb.kl.kldtmetadata.metadata.annotations.KLServiceParameter;
import com.zb.kl.kldtmetadata.metadata.annotations.KLServiceResult;
import com.zb.kl.kldtmetadata.types.DataSet;
import com.zb.kl.kldtmetadata.types.DataType;
import com.zb.kl.kldtmetadata.types.basictypes.*;
import com.zb.kl.kldtmetadata.types.collections.KVCollection;
import com.zb.kl.kldtmetadata.utils.DataSchemaDefinitionFactory;
import com.zb.kl.kldtmetadata.utils.DataSetInstanceFactory;
import com.zb.kl.kldtmetadata.utils.JSONUtilities;
import com.zb.kl.kldtppp.entity.dto.nebula.TwinEntityDataInsertUpdateDto;
import com.zb.kl.kldtppp.graphdb.GraphDBOperations;
import com.zb.kl.kldtskeleton.entity.LocalStoreInfo;
import com.zb.kl.kldtskeleton.managers.DigitalEntitiesManager;
import com.zb.kl.kldtskeleton.managers.DigitalTwinManager;
import com.zb.kl.kldtskeleton.mapper.DigitalTwinEntityAliasMapper;
import com.zb.kl.kldtskeleton.mapper.DigitalTwinEntityMapper;
import com.zb.kl.kldtskeleton.mapper.DigitalTwinEntityRelationMapper;
import com.zb.kl.kldtskeleton.skeleton.DigitalTwin;
import com.zb.kl.kldtskeleton.skeleton.ResourceModel;
import com.zb.kl.kldtskeleton.utils.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.json.JSONArray;
import org.json.JSONObject;

import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * @Author: wyt
 * @CreateTime: 2024-08-26  10:14
 * @Description: TODO
 */


@Slf4j
@KLResources(code = "DigitalTwinEntityService", description = "数字本体实体服务")
public class DigitalTwinEntityService extends ResourceModel {

    private static final String STATUS = "status";
    private static final String MESSAGE = "message";

    private final SnowflakeIdWorker idWorker = new SnowflakeIdWorker(1, 3);

    private static final DigitalTwinEntityMapper digitalTwinEntityMapper = SpringContextUtil.getBean(DigitalTwinEntityMapper.class);
    private static final DigitalTwinEntityRelationMapper entityRelationMapper = SpringContextUtil.getBean(DigitalTwinEntityRelationMapper.class);
    private static final IgniteCacheAble igniteCacheAble = SpringContextUtil.getBean(IgniteCacheAble.class);
    private static final DigitalTwinEntityAliasMapper aliasMapper = SpringContextUtil.getBean(DigitalTwinEntityAliasMapper.class);

    private static final GraphDBOperations graphDBOperations = SpringContextUtil.getBean(GraphDBOperations.class);

    @KLServiceDefinition(code = "addOrganizationEntity", name = "添加组织实体", description = "添加组织实体")
    @KLServiceResult(code = "result", name = "添加组织实体操作结果", description = "添加组织实体操作结果", dataType = "DataSet")
    public DataSet addOrganizationEntity(
            @KLServiceParameter(code = "entityName", name = "实体名称", description = "实体名称", dataType = "STRING") String entityName,
            @KLServiceParameter(code = "entityCode", name = "实体编码", description = "实体编码", dataType = "STRING") String entityCode,
            @KLServiceParameter(code = "twinCode", name = "本体code", description = "本体code", dataType = "STRING") String twinCode,
            @KLServiceParameter(code = "twinName", name = "本体名称", description = "本体名称", dataType = "STRING") String twinName,
            @KLServiceParameter(code = "organizationId", name = "上级组织id", description = "上级组织id", dataType = "STRING") String organizationId,
            @KLServiceParameter(code = "description", name = "描述", description = "描述", dataType = "STRING") String description,
            @KLServiceParameter(code = "abilityCode", name = "能力code", description = "能力code", dataType = "STRING") String abilityCode,
            @KLServiceParameter(code = "entityType", name = "实体类型 1-组织实体;2-本体实体", description = "实体类型 1-组织实体;2-元素实体;3-管理中心实体;4-融合实体;", dataType = "INT") Integer entityType,
            @KLServiceParameter(code = "primaryEntityCode", name = "主实体code", description = "主实体code", dataType = "STRING", extraInfos = {"isRequired:false"}) String primaryEntityCode,
            @KLServiceParameter(code = "secondaryEntityCode", name = "副实体code", description = "副实体code", dataType = "STRING", extraInfos = {"isRequired:false"}) String secondaryEntityCode,
            @KLServiceParameter(code = "userId", name = "用户id", description = "用户id", dataType = "STRING", extraInfos = {"isRequired:false"}) String userId,
            @KLServiceParameter(code = "userName", name = "用户名称", description = "用户名称", dataType = "STRING", extraInfos = {"isRequired:false"}) String userName) throws Exception {

        final DataSet dataSet = DataSetInstanceFactory.createDataSetFromDataSchema(DataSchemaDefinitionFactory.CHECK_SCRIPT_RESULT);

        if (digitalTwinEntityMapper.countByCode(entityCode) > 0) {
            dataSet.addRow(buildResult(false, "entityCode = " + entityCode + " 已存在"));
            return dataSet;
        }
//        if (digitalTwinEntityMapper.countByName(entityName) > 0) {
//            dataSet.addRow(buildResult(false, "entityName = " + entityName + " 已存在"));
//            return dataSet;
//        }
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
                DigitalTwinEntity parentOrgEntity = digitalTwinEntityMapper.selectById(orgId);
                if(parentOrgEntity == null){
                    throw new StatusCodeException(StatusCode.E_BAD_REQUEST, String.format("addOrganizationEntity[%s]组织实体不存在", orgId));
                }
                parentOrgEntityList.add(parentOrgEntity);
            }
        }

        try {
            // 初始化实体属性值，并持久化实体对象
            // 注意： 多节点时一个实例只会在一个节点上执行添加实体操作，其他节点上执行时需调整为能远程执行实例的方式，特此变更
//            digitalTwin.addTwinEntity(entityCode, description, null, entityName, organizationId, abilityCode, entityType, null, null, id, twinName, 2,
//                    primaryEntityCode, secondaryEntityCode, userId, userName);
            KVCollection params = new KVCollection();
            params.setStringValue("entityCode", entityCode);
            params.setStringValue("description", description);
            params.setStringValue("entityName", entityName);
            params.setStringValue("organizationId", organizationId);
            params.setStringValue("abilityCode", abilityCode);
            params.setIntegerValue("entityType", entityType);
            params.setStringValue("entityId", id);
            params.setStringValue("twinName", twinName);
            params.setIntegerValue("generateType", 2);
            params.setStringValue("primaryEntityCode", primaryEntityCode);
            params.setStringValue("secondaryEntityCode", secondaryEntityCode);
            params.setStringValue("userId", userId);
            params.setStringValue("userName", userName);
            LocalStoreInfo storeInfoBuilder = LocalStoreInfo.builder()
                    .twinCode(twinCode)
                    .abilityCode(abilityCode)
                    .serviceCode("addTwinEntity")
                    .entityCode(entityCode)
                    .build();
            try (DigitalEntityReserver ignored = new DigitalEntityReserver(storeInfoBuilder)) {
                digitalTwin.executeService("addTwinEntity", params);
            }

            // 设置实体与组织双向关系
            setEntityRelation(parentOrgEntityList, digitalTwin, abilityCode, twinCode, entityCode);
            // 设置知识库默认配置
            setDefaultConfigForKnowledgeBase(digitalTwin, entityCode, twinCode, abilityCode);
        } catch (Exception e) {
            log.error("addOrganizationEntity 添加组织本体程序异常", e);
            throw new RuntimeException("addOrganizationEntity 添加组织本体程序异常", e);
        }
        dataSet.addRow(buildResult(true, id));
        return dataSet;
    }

    private void setDefaultConfigForKnowledgeBase(DigitalTwin digitalTwin, String entityCode, String twinCode, String abilityCode) {
        DigitalTwin knowledgeBaseDdigitalTwin = DigitalTwinManager.getInstance().getEntity("KnowledgeBase");
        if (null == knowledgeBaseDdigitalTwin) {
            log.error("内置知识库缺失！ [{}]", "KnowledgeBase");
            throw new RuntimeException("内置知识库缺失！ [KnowledgeBase]");
        }
        if (!digitalTwin.getTwinningDefinition().getLineages().startsWith(knowledgeBaseDdigitalTwin.getTwinningDefinition().getLineages())) {
            log.info("当前实体不是知识库实体！ entityCode: {}, twinCode: {}, abilityCode: {}", entityCode, twinCode, abilityCode);
            return;
        }
        String defaultConfig = "{\"processRule\":[{\"mode\":\"custom\",\"segmentationMaxTokens\":500,\"segmentationSeparator\":\"\\\\n\\\\s*\\\\n\",\"segmentationChunkOverlap\":50,\"parentMode\":\"paragraph\",\"subchunkSegmentationSeparator\":\"。\",\"subchunkSegmentationMaxTokens\":200}],\"preProcessingRules\":[{\"removeExtraSpaces\":true,\"removeUrlsEmails\":false}],\"indexRule\":[{\"indexingTechnique\":\"high_quality\",\"embeddingModel\":\"bce-embedding-base_v1\"}],\"retrievalModel\":[{\"searchMethod\":\"semantic_search\",\"rerankingEnable\":true,\"topK\":3,\"scoreThresholdEnabled\":false,\"scoreThreshold\":0.5,\"vectorWeight\":0.7,\"keywordWeight\":0.3,\"rerankingModel\":\"bge-reranker-base\"}]}";
        digitalTwin.setConfigurationData(defaultConfig);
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
//        if (StringUtils.isEmpty(abilityCode)) {
//            throw new RuntimeException("addOrganizationEntity abilityCode 参数不能为null");
//        }
        DigitalTwin digitalTwin = DigitalTwinManager.getInstance().getEntity(twinCode);
        if (null == digitalTwin) {
            log.error("没有当前本体 {}", twinCode);
            throw new RuntimeException("没有当前本体 " + twinCode);
        }
        return digitalTwin;
    }

    @KLServiceDefinition(code = "updateOrganizationEntity", name = "编辑组织实体", description = "添加组织实体")
    @KLServiceResult(code = "result", name = "编辑组织实体操作结果", description = "编辑组织实体操作结果", dataType = "DataSet")
    public DataSet updateOrganizationEntity(
            @KLServiceParameter(code = "entityId", name = "实体id", description = "实体id", dataType = "STRING") String entityId,
            @KLServiceParameter(code = "entityName", name = "实体名称", description = "实体名称", dataType = "STRING") String entityName,
            @KLServiceParameter(code = "entityCode", name = "实体编码", description = "实体编码", dataType = "STRING") String entityCode,
            @KLServiceParameter(code = "organizationId", name = "上级组织", description = "上级组织", dataType = "STRING") String organizationId,
            @KLServiceParameter(code = "description", name = "描述", description = "描述", dataType = "STRING") String description,
            @KLServiceParameter(code = "userId", name = "用户id", description = "用户id", dataType = "STRING") String userId) throws Exception {

        final DataSet dataSet = DataSetInstanceFactory.createDataSetFromDataSchema(DataSchemaDefinitionFactory.CHECK_SCRIPT_RESULT);

        if (StringUtils.isEmpty(entityId)) {
            throw new RuntimeException("addOrganizationEntity entityId 参数不能为null");
        }
        DigitalTwinEntity entity = digitalTwinEntityMapper.getById(entityId);
//        if (!entity.getEntityName().equals(entityName)) {
//            if (digitalTwinEntityMapper.countByName(entityName) > 0) {
//                dataSet.addRow(buildResult(false, "entityName = " + entityName + " 已存在"));
//                return dataSet;
//            }
//        }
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
        digitalTwinEntityMapper.update(entity);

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
                    if(id == null || id.trim().isEmpty()){
                        continue;
                    }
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
                            .setOrganizationId(id)
                            .setCreateTime(dateTime)
                            .setUserId(userId)
                            .setUpdateTime(dateTime);
                    entityRelationMapper.save(entityRelation);
                }
            }
        }

        List<DigitalTwinEntityAlias> aliasList = aliasMapper.getEntityAliasList(entityId);
        if (CollUtil.isNotEmpty(aliasList)) {
            aliasMapper.updateEntityName(entityName, entityId);
        }

        igniteCacheAble.addHashValue(Constant.ENTITY_BASE_INFO_PRE + entityCode, "description", description);

        dataSet.addRow(buildResult(true, "修改成功！！"));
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

    @KLServiceDefinition(code = "entityFind", name = "根据实体名称、别名模糊查询实体", description = "根据实体名称、别名模糊查询实体")
    @KLServiceResult(code = "result", name = "实体结果", description = "实体结果", dataType = "DataSet")
    public DataSet entityFind(
            @KLServiceParameter(code = "abilityId", name = "能力中心Id", description = "能力中心Id", dataType = "STRING") String abilityId,
            @KLServiceParameter(code = "param", name = "查询参数", description = "实体编码或实体名称", dataType = "STRING") String param,
            @KLServiceParameter(code = "twinCode", name = "本体code", description = "本体code", dataType = "STRING") String twinCode,
            @KLServiceParameter(code = "organizationId", name = "组织id", description = "组织id", dataType = "STRING") String organizationId) throws Exception {
        if (StringUtils.isEmpty(abilityId)) {
            throw new RuntimeException("entityFind abilityCode 不能为null");
        }
        final DataSet dataSet = DataSetInstanceFactory.createDataSetFromDataSchema(DataSchemaDefinitionFactory.ABILITY_ENTITY);
        TwinEntityQuery query = new TwinEntityQuery();
        query.setAbilityCode(abilityId);
        query.setName(param);
        query.setEntityType(2);
        query.setTwinCode(twinCode);
        // organizationId下的所有子节点组织
        List<String> orgIdList = null;
        if (StrUtil.isNotEmpty(organizationId)) {
            List<DigitalTwinEntityRelation> list = entityRelationMapper.getTwinEntityByEntityType(abilityId, 1, null);
            // 获取organizationId节点下所有子节点
            Set<String> idSet = new HashSet<>();
            buildChileTreeByRelation(organizationId, list, idSet);
            idSet.add(organizationId);
            orgIdList = new ArrayList<>(idSet);
        }
        // 根据实体名称查询
        List<DigitalTwinEntityRelation> relationList = entityRelationMapper.entityPageList(query, orgIdList);

        // 使用 Stream API 过滤重复的 entityId
        relationList = relationList.stream()
                .collect(Collectors.toMap(
                        DigitalTwinEntityRelation::getEntityId, // 键为 entityId
                        relation -> relation, // 值为 relation 对象
                        (existing, replacement) -> existing // 如果键重复，保留第一个对象
                ))
                .values() // 获取 map 的 values
                .stream() // 转换为流
                .toList(); // 收集为列表

        // 根据别名查询
        query.setName(null);

        List<String> idList = null;
        if (StrUtil.isNotEmpty(param)) {
            List<DigitalTwinEntityAlias> aliasList = aliasMapper.getListByAliasName(param);
            if (!aliasList.isEmpty()) {
                idList = aliasList.stream().map(DigitalTwinEntityAlias::getEntityId).toList();
            }
        }
        final List<String> idListFinal = idList;
        if (idListFinal != null && !idListFinal.isEmpty()) {
            // 使用 Stream API 过滤重复的 entityId 并根据 idListFinal 进一步过滤
            List<DigitalTwinEntityRelation> relationList1 = relationList.stream()
                    .filter(relation -> idListFinal.contains(relation.getEntityId())) // 根据 idListFinal 过滤
                    .toList(); // 收集为列表
            // 上面集合通过param查询出数据，别名又查询出数据的情况，需要合并并去重一下
            relationList = Stream.concat(relationList.stream(), relationList1.stream()).collect(Collectors.toMap(
                            DigitalTwinEntityRelation::getEntityId, // 键为 entityId
                            relation -> relation, // 值为 relation 对象
                            (existing, replacement) -> existing // 如果键重复，保留第一个对象
                    ))
                    .values() // 获取 map 的 values
                    .stream() // 转换为流
                    .toList(); // 收集为列表;
        }
        if (CollUtil.isEmpty(relationList)) {
            log.info("entityFind 未查询到实体");
            return dataSet;
        }
        for (DigitalTwinEntityRelation entity : relationList) {
            List<String> aliasList = new ArrayList<>();
            final KVCollection result = new KVCollection();
            result.put("entityId", new BasicString(entity.getId()));
            result.put("entityCode", new BasicString(entity.getEntityCode()));
            result.put("entityName", new BasicString(entity.getEntityName()));
            result.put("twinId", new BasicString(entity.getTwinId()));
            result.put("twinCode", new BasicString(entity.getTwinCode()));
            result.put("twinName", new BasicString(entity.getTwinName()));
            // 获取别名
            List<DigitalTwinEntityAlias> list = aliasMapper.getEntityAliasList(entity.getEntityId());
            if (CollUtil.isNotEmpty(list)) {
                for (DigitalTwinEntityAlias alias : list) {
                    aliasList.add(alias.getAlias());
                }
            }
            result.put("aliasList", new BasicArray(aliasList, DataType.STRING_ARRAY));
            dataSet.addRow(result);
        }
        return dataSet;
    }

    @KLServiceDefinition(code = "getRelCodeByRelNameAndEntityCodes", name = "根据关系名称和实体编码查询关系编码", description = "根据关系名称和实体编码查询关系编码")
    @KLServiceResult(code = "result", name = "关系编码", description = "关系编码", dataType = "DataSet")
    public DataSet getRelCodeByRelNameAndEntityCodes(
            @KLServiceParameter(code = "relationName", name = "关系名称", description = "关系名称", dataType = "STRING") String relationName,
            @KLServiceParameter(code = "entityCode", name = "实体编码", description = "实体编码", dataType = "STRING") String entityCode,
            @KLServiceParameter(code = "relationEntityCode", name = "关联实体编码", description = "关联实体编码", dataType = "STRING") String relationEntityCode) throws Exception {
        if (StrUtil.isEmpty(relationName) || StringUtils.isEmpty(entityCode) || StringUtils.isEmpty(relationEntityCode)) {
            throw new RuntimeException("relationName entityCode relationEntityCode 参数不能为null");
        }

        DataSet dataSet = new DataSet(new DataSchemaDefinition(Lists.newArrayList(new FieldDefinition("relationCode", "关系编码", DataType.STRING))));

        DigitalTwinEntity twinEntity = digitalTwinEntityMapper.queryEntityByCode(entityCode);
        DigitalTwinEntity relTwinEntity = digitalTwinEntityMapper.queryEntityByCode(relationEntityCode);
        if (null == twinEntity || null == relTwinEntity) {
            log.warn("EntityCode[{}] relTwinEntity[{}] not existed.", entityCode, relationEntityCode);

            return dataSet;
        }

        DigitalTwin digitalTwin = DigitalTwinManager.getInstance().getEntity(twinEntity.getTwinCode());
        if (null == digitalTwin) {
            log.warn("Digital twin [twinCode={}] is null.", twinEntity.getTwinCode());

            return dataSet;
        }

        Optional<String> optional = digitalTwin.getTwinningDefinition().getEntityReferences().getReferences().stream()
                .filter(relationshipDefinition -> relTwinEntity.getTwinCode().equals(relationshipDefinition.getModelCode()) && relationshipDefinition.getName().contains(relationName))
                .map(RelationshipDefinition::getCode)
                .findAny();

        if (optional.isPresent()) {
            KVCollection kvCollection = new KVCollection();
            kvCollection.put("relationCode", new BasicString(optional.get()));
            dataSet.addRow(kvCollection);

            return dataSet;
        }

        return dataSet;
    }

    @KLServiceDefinition(code = "getEntityByTwinCode", name = "根据本体获取实体名称（包括了本体的下位本体）", description = "根据本体获取实体名称（包括了本体的下位本体）")
    @KLServiceResult(code = "result", name = "实体结果", description = "实体结果", dataType = "DataSet")
    public DataSet getEntityByTwinCode(
            @KLServiceParameter(code = "abilityCode", name = "能力中心Code", description = "能力中心Code", dataType = "STRING") String abilityCode,
            @KLServiceParameter(code = "twinCode", name = "本体Code", description = "本体编码", dataType = "STRING") String twinCode) throws Exception {
        if (StrUtil.isEmpty(abilityCode) || StrUtil.isEmpty(twinCode)) {
            throw new RuntimeException("getEntityByTwinCode abilityCode 和 twinCode 参数不能为null");
        }
        DigitalTwin digitalTwin = DigitalTwinManager.getInstance().getEntity(twinCode);
        if (digitalTwin == null) {
            log.error("没有当前本体 {}", twinCode);
            throw new RuntimeException("没有当前本体 " + twinCode);
        }
        TwinningDefinition twinDef = digitalTwin.getTwinningDefinition();
        if (twinDef == null) {
            log.error("该本体={}定义为null ", twinCode);
            throw new RuntimeException("该本体={}定义为null " + twinCode);
        }
        String lineages = twinDef.getLineages();

        DataSet dataSet = new DataSet(new DataSchemaDefinition(Lists.newArrayList(new FieldDefinition("entityNames", "实体名称集合", DataType.STRING_ARRAY))));

        // 查询某一领域下的所有实体(除组织实体)
        List<DigitalTwinEntityRelation> entityList = entityRelationMapper.getEntityByAbilityCode(abilityCode, 2);
        if (CollUtil.isEmpty(entityList)) {
            return dataSet;
        }

        // 使用 Stream API 过滤出 entityId 不重复的数据
        List<DigitalTwinEntityRelation> uniqueIdList = entityList.stream()
                .collect(Collectors.toMap(
                        DigitalTwinEntityRelation::getEntityId, // key
                        entity -> entity, // value
                        (existing, replacement) -> existing // mergeFunction, 保留第一个出现的对象
                ))
                .values() // 获取 map 的 values
                .stream() // 转换为流
                .toList(); // 收集为列表

        // 过滤当前本体（包括所有子本体）的实体
        List<String> entityNameList = uniqueIdList.stream().filter(entity -> {
            DigitalTwin parent = DigitalTwinManager.getInstance().getEntity(entity.getTwinCode());
            if (null == parent) {
                return false;
            }
            return StringUtils.startsWith(parent.getTwinningDefinition().getLineages(), lineages);
        }).map(DigitalTwinEntityRelation::getEntityName).toList();

        KVCollection kvCollection = new KVCollection();
        kvCollection.put("entityNames", new BasicArray(entityNameList, DataType.STRING_ARRAY));
        dataSet.addRow(kvCollection);

        return dataSet;
    }

    private KVCollection buildResult(final boolean status, final String msg) {
        final KVCollection result = new KVCollection();
        result.put(STATUS, new BasicBoolean(status));
        result.put(MESSAGE, new BasicString(msg));
        return result;
    }

    @KLServiceDefinition(code = "filter", name = "根据本体各属性面字段当前值，筛选过滤实体")
    @KLServiceResult(code = "result", name = "过滤结果", dataType = "DATASET")
    public DataSet filter(
            @KLServiceParameter(code = "abilityCode", name = "能力中心编码", dataType = "STRING",
                    extraInfos = {"isRequired:true"}) String abilityCode,
            @KLServiceParameter(code = "organizationCode", name = "组织编码", dataType = "STRING",
                    extraInfos = {"isRequired:false"}) String organizationCode,
            @KLServiceParameter(code = "twinCode", name = "本体编码", dataType = "STRING",
                    extraInfos = {"isRequired:true"}) String twinCode,
            @KLServiceParameter(code = "selectPropCodes", name = "筛选条件", description = "属性编码字符串数组", dataType = "STRING_ARRAY",
                    extraInfos = {"isRequired:false"}) List<String> selectPropCodes,
            @KLServiceParameter(code = "filter", name = "过滤条件", description = "过滤条件", dataType = "STRING",
                    extraInfos = {"isRequired:false"}) String filter,
            @KLServiceParameter(code = "sortCondition", name = "排序条件", description = "构建排序条件，组织成JSON_ARRAY格式，每一个JSON对象是一个排序条件，" +
                    "JSON属性code值为排序字段，ascending为true时为升序，为false时为降序，多个条件按照顺序排列,例如 [{\"code\":\"createTime\",\"ascending\":false}]", dataType = "JSON_ARRAY",
                    extraInfos = {"isRequired:false"}) List<JSONObject> sortCondition,
            @KLServiceParameter(code = "maxResultCount", name = "最大返回数量", description = "整型，必须，默认及最大值10000", dataType = "INT",
                    extraInfos = {"isRequired:true", "defaultValue:10000"}) Integer maxResultCount,
            @KLServiceParameter(code = "notLimitCount", name = "是否限制查询数量", description = "是否限制查询数量", dataType = "BOOLEAN",
                    extraInfos = {"isRequired:false"}) Boolean notLimitCount,
            @KLServiceParameter(code = "fillExtraInfo", name = "是否添加额外信息", description = "是否添加本体code，实体code，实体id信息", dataType = "BOOLEAN",
                    extraInfos = {"isRequired:false"}) Boolean fillExtraInfo,
            @KLServiceParameter(code = "recursive", name = "是否递归返回下位本体实体(默认false)", description = "是否递归返回下位本体实体(默认false)", dataType = "BOOLEAN",
                    extraInfos = {"isRequired:false"}) Boolean recursive
    ) throws Exception {

        List<String> twinCodeList = getTwinCodeList(abilityCode, organizationCode, twinCode);

        KVCollection kvCollection = getKVCollection(abilityCode, organizationCode, selectPropCodes, filter, maxResultCount, fillExtraInfo, recursive);
        kvCollection.put("notLimitCount", new BasicBoolean(notLimitCount));
        if (null != sortCondition) {
            JSONArray jsonArray = JSONUtilities.createJSONArray();
            for (JSONObject jsonObject : sortCondition) {
                jsonArray.put(jsonObject);
            }
            kvCollection.put("sortCondition", new BasicJSONArray(jsonArray));
        }

        DataSet filterResult = new DataSet();
        entityPropFilter(twinCodeList, kvCollection, filterResult);
        return filterResult;
    }

    public void entityPropFilter(List<String> twinCodeList, KVCollection kvCollection, DataSet filterResult) throws Exception {
        for(String tCode : twinCodeList){
            DigitalTwin digitalTwin = DigitalTwinManager.getInstance().getEntity(tCode);
            if (null == digitalTwin) {
                log.error("No twin instance[{}] was obtained.", tCode);
                continue;
            }
            DataSet result = (DataSet) digitalTwin.executeService("filter", kvCollection);
            // 设置filterResult schema
            if(filterResult.isEmpty() && result != null && !result.isEmpty()){
                filterResult.setSchema(result.getSchema());
            }
            if(result != null && result.rowCount() > 0){
                filterResult.addRowsFrom(result, false);
            }
        }
    }

    public KVCollection getKVCollection(String abilityCode, String organizationCode, List<String> selectPropCodes, String filter, Integer maxResultCount, Boolean fillExtraInfo, Boolean recursive){
        KVCollection kvCollection = new KVCollection();
        kvCollection.put("abilityCode", new BasicString(abilityCode));
        kvCollection.put("organizationCode", new BasicString(organizationCode));
        kvCollection.put("selectPropCodes", new BasicArray(selectPropCodes, DataType.STRING));
        kvCollection.put("filter", new BasicString(filter));
        kvCollection.put("maxResultCount", new BasicInteger(maxResultCount));
        kvCollection.put("fillExtraInfo", new BasicBoolean(fillExtraInfo));
        kvCollection.put("recursive", new BasicBoolean(recursive));
        return kvCollection;
    }

    public List<String> getTwinCodeList(String abilityCode, String organizationCode, String twinCode){
        TwinEntityQuery twinEntityQuery = new TwinEntityQuery();
//        twinEntityQuery.setEntityType(2);
        twinEntityQuery.setAbilityCode(abilityCode);
        if(StrUtil.isNotEmpty(organizationCode)){
            twinEntityQuery.setOrganizationCode(organizationCode);
        }
        if(StrUtil.isNotEmpty(twinCode)){
            twinEntityQuery.setTwinCode(twinCode);
        }
        return digitalTwinEntityMapper.getEntityTwinCode(twinEntityQuery);
    }

    @KLServiceDefinition(code = "pageFilter", name = "根据本体各属性面字段当前值，分页筛选过滤实体")
    @KLServiceResult(code = "result", name = "过滤结果", dataType = "String")
    public String pageFilter(
            @KLServiceParameter(code = "abilityCode", name = "能力中心编码", dataType = "STRING",
                    extraInfos = {"isRequired:true"}) String abilityCode,
            @KLServiceParameter(code = "organizationCode", name = "组织编码", dataType = "STRING",
                    extraInfos = {"isRequired:false"}) String organizationCode,
            @KLServiceParameter(code = "twinCode", name = "本体编码", dataType = "STRING",
                    extraInfos = {"isRequired:true"}) String twinCode,
            @KLServiceParameter(code = "selectPropCodes", name = "筛选条件", description = "属性编码字符串数组", dataType = "STRING_ARRAY",
                    extraInfos = {"isRequired:false"}) List<String> selectPropCodes,
            @KLServiceParameter(code = "filter", name = "过滤条件", description = "过滤条件", dataType = "STRING",
                    extraInfos = {"isRequired:false"}) String filter,
            @KLServiceParameter(code = "sortField", name = "排序字段", description = "排序字段", dataType = "STRING",
                    extraInfos = {"isRequired:false"}) String sortField,
            @KLServiceParameter(code = "recursive", name = "是否递归返回下位本体实体(默认false)", description = "是否递归返回下位本体实体(默认false)", dataType = "BOOLEAN",
                    extraInfos = {"isRequired:false"}) Boolean recursive,
            @KLServiceParameter(code = "pageNum", name = "页码", description = "页码", dataType = "LONG",
                    extraInfos = {"isRequired:true"}) Long pageNum,
            @KLServiceParameter(code = "pageSize", name = "每页展示数量", description = "每页展示数量", dataType = "LONG",
                    extraInfos = {"isRequired:true"}) Long pageSize) throws Exception {
        log.info("pageFilter abilityCode:{},organizationCode:{},twinCode:{},selectPropCodes:{},filter:{},sortField:{},recursive:{},pageNum:{},pageSize:{}", abilityCode, organizationCode, twinCode, selectPropCodes, filter, sortField, recursive, pageNum, pageSize);
        List<String> twinCodeList = getTwinCodeList(abilityCode, organizationCode, twinCode);

        KVCollection params = getKVCollection(abilityCode, organizationCode, selectPropCodes, filter, 10000, true, recursive);

        params.put("limitCount", new BasicBoolean(Boolean.FALSE));
        params.put("sortField", new BasicString(sortField));

        DataSet filterResult = new DataSet();
        // 过滤twinCodeList本体属性面数据
        entityPropFilter(twinCodeList, params, filterResult);
        if(filterResult.rowCount() == 0){
            return null;
        }

        JSONObject result = new JSONObject();
        result.put("pageNum", pageNum);
        result.put("pageSize", pageSize);
        result.put("totalNum", filterResult.getData().size());
        result.put("totalPage", (int) Math.ceil((double) filterResult.getData().size() / pageSize));

        JSONArray data = new JSONArray();
        JSONObject jsonObject;
        JSONObject aspectDataObject;

        List<KVCollection> filterCollect = filterResult.getData().stream().skip(pageNum == 1 ? 0 : (pageNum - 1) * pageSize).limit(pageSize).toList();
        for (KVCollection kvCollection : filterCollect) {

            jsonObject = new JSONObject();
            for (Map.Entry<String, IBasicType> kvEntry : kvCollection.entrySet()) {

                // 设置twinCode、entityCode、entityId
                String key = kvEntry.getKey();
                IBasicType value = kvEntry.getValue();
                if ("twinCode".equals(key) || "entityCode".equals(key) || "entityId".equals(key)) {
                    jsonObject.put(key, value.getValue());
                    continue;
                }

                // 如果是远程调用，返回的数据经过了序列化变成了String
                DataSet aspectDataSet;
                if (value.getValue() instanceof String) {
                    aspectDataSet = DataSet.fromJSON(JSONUtilities.readJSON(value.getValue().toString()));
                } else {
                    aspectDataSet = (DataSet) value.getValue();
                }
                KVCollection aspectFirstRow = aspectDataSet.getFirstRow();

                aspectDataObject = new JSONObject();
                if (!aspectFirstRow.isEmpty()) {

                    for (Map.Entry<String, IBasicType> aspectDataEntry : aspectFirstRow.entrySet()) {

                        if (null == aspectDataEntry.getValue()) {
                            // 没有值的话，不往JSON中放
                            continue;
                        }
                        aspectDataObject.put(aspectDataEntry.getKey(), aspectDataEntry.getValue().getValue());
                    }
                }

                // 属性编码：kvEntry.getKey()
                jsonObject.put(key, aspectDataObject);
            }

            data.put(jsonObject);
        }

        result.put("data", data);
        return result.toString();
    }

    @KLServiceDefinition(code = "count", name = "根据本体各属性面字段当前值，统计符合过滤条件的实体数量")
    @KLServiceResult(code = "result", name = "过滤结果", dataType = "INT")
    public Integer count(
            @KLServiceParameter(code = "abilityCode", name = "能力中心编码", dataType = "STRING",
                    extraInfos = {"isRequired:true"}) String abilityCode,
            @KLServiceParameter(code = "organizationCode", name = "组织编码", dataType = "STRING",
                    extraInfos = {"isRequired:false"}) String organizationCode,
            @KLServiceParameter(code = "twinCode", name = "本体编码", dataType = "STRING",
                    extraInfos = {"isRequired:true"}) String twinCode,
            @KLServiceParameter(code = "filter", name = "过滤条件", description = "过滤条件", dataType = "STRING",
                    extraInfos = {"isRequired:false"}) String filter,
            @KLServiceParameter(code = "recursive", name = "是否递归返回下位本体实体(默认false)", description = "是否递归返回下位本体实体(默认false)", dataType = "BOOLEAN",
                    extraInfos = {"isRequired:false"}) Boolean recursive) throws Exception {
        DigitalTwin digitalTwin = DigitalTwinManager.getInstance().getEntity(twinCode);
        if (null == digitalTwin) {
            log.error("No twin instance[{}] was obtained.", twinCode);

            return 0;
        }

        KVCollection kvCollection = new KVCollection();
        kvCollection.put("abilityCode", new BasicString(abilityCode));
        kvCollection.put("organizationCode", new BasicString(organizationCode));
        kvCollection.put("filter", new BasicString(filter));
        kvCollection.put("recursive", new BasicBoolean(recursive));

        DataSet dataSet = (DataSet) digitalTwin.executeService("count", kvCollection);
        if (dataSet.getData().isEmpty()) {
            return 0;
        }
        return (Integer) dataSet.getFirstRow().getValue("result");
    }

    @KLServiceDefinition(code = "updateEntityAlias", name = "修改实体别名")
    @KLServiceResult(code = "result", name = "修改结果", dataType = "STRING_ARRAY")
    public List<String> updateEntityAlias(
            @KLServiceParameter(code = "entityCode", name = "实体code", description = "过滤条件", dataType = "STRING", extraInfos = {"isRequired:true"}) String entityCode,
            @KLServiceParameter(code = "aliases", name = "别名数组", description = "别名数组", dataType = "STRING_ARRAY", extraInfos = {"isRequired:true"}) List<String> aliases) throws Exception {
        if (entityCode == null || entityCode.isEmpty()) {
            log.error("updateEntityAlias entityCode is null ");
            throw new RuntimeException("updateEntityAlias entityCode is null  ");
        }
        if (aliases == null || aliases.isEmpty()) {
            log.error("updateEntityAlias aliases is null");
            throw new RuntimeException("updateEntityAlias aliases is null");
        }
        Date now = new Date();
        Set<String> aliasSet = new HashSet<>();
        List<DigitalTwinEntityAlias> aliaseList = aliasMapper.listByCode(entityCode);
        if(!aliaseList.isEmpty()){
            DigitalTwinEntityAlias entityAlias = aliaseList.get(0);
            List<String> aList = aliaseList.stream().map(DigitalTwinEntityAlias::getAlias).toList();
            for(String alias : aliases){
                if(aList.contains(alias)){
                    aliasSet.add(alias);
                    continue;
                }
                // 别名已存在、别名与实体名称重复（需要查询实体表），则跳过
                if (aliasMapper.getByAlias(alias) > 0 || digitalTwinEntityMapper.countByName(alias) > 0) {
                    aliasSet.add(alias);
                    continue;
                }
                setAliasMapper(entityAlias.getEntityId(), entityAlias.getEntityCode(), entityAlias.getEntityName(), alias, now);
            }
        }else{
            DigitalTwinEntity entity = digitalTwinEntityMapper.queryEntityByCode(entityCode);
            if(entity == null){
                log.error("updateEntityAlias entityCode not entity object");
                throw new RuntimeException("updateEntityAlias entityCode not entity object");
            }
            for(String alias : aliases){
                // 别名已存在、别名与实体名称重复（需要查询实体表），则跳过
                if (aliasMapper.getByAlias(alias) > 0 || digitalTwinEntityMapper.countByName(alias) > 0) {
                    aliasSet.add(alias);
                    continue;
                }
                setAliasMapper(entity.getId(), entity.getEntityCode(), entity.getEntityName(), alias, now);
            }
        }
        return new ArrayList<>(aliasSet);
    }

    public void setAliasMapper(String id, String entityCode, String entityName, String alias, Date now){
        DigitalTwinEntityAlias newEntityAlias = new DigitalTwinEntityAlias();
        newEntityAlias.setEntityId(id);
        newEntityAlias.setEntityCode(entityCode);
        newEntityAlias.setEntityName(entityName);
        newEntityAlias.setId(idWorker.nextId() + "");
        newEntityAlias.setAlias(alias);
        newEntityAlias.setCreateTime(now);
        newEntityAlias.setUpdateTime(now);
        aliasMapper.save(newEntityAlias);
    }

    @KLServiceDefinition(code = "organizationLinks", name = "获取实体所有组织链")
    @KLServiceResult(code = "result", name = "组织链", dataType = "JSON")
    public JSONArray organizationLinks(
            @KLServiceParameter(code = "entityCode", name = "实体code", description = "实体code", dataType = "STRING", extraInfos = {"isRequired:true"}) String entityCode) throws Exception {
        if (entityCode == null || entityCode.isEmpty()) {
            log.error("updateEntityAlias entityCode is null");
            throw new RuntimeException("updateEntityAlias entityCode is null");
        }
        DigitalTwinEntity entity = digitalTwinEntityMapper.queryEntityByCode(entityCode);
        if(entity == null){
            log.error("updateEntityAlias entityCode not entity object");
            throw new RuntimeException("updateEntityAlias entityCode not entity object");
        }
        if(entity.getOrganizationId() == null || entity.getOrganizationId().isEmpty()){
            log.error("entity={} OrganizationId is null", entityCode);
            throw new RuntimeException("updateEntityAlias entityCode not entity object");
        }
        List<DigitalTwinEntity> entities = digitalTwinEntityMapper.getTwinEntityByEntityType(entity.getAbilityCode(), 1, null);
        Map<String, DigitalTwinEntity> map = entities.stream().collect(Collectors.toMap(DigitalTwinEntity::getId, v -> v));

        JSONArray nodeList = new JSONArray();
        String[] organizationIds = entity.getOrganizationId().split(",");
        for(String organizationId : organizationIds){
            Node node = getOrganizationLinks(organizationId, map, null);
            node = reverseNode(node);
            nodeList.put(node);
        }
        return nodeList;
    }

    @Getter
    @Setter
    @AllArgsConstructor
    public static class Node{
        String id;
        String code;
        String name;
        Node childNode;

        public Node(String id, String code, String name) {
            this.id = id;
            this.code = code;
            this.name = name;
            this.childNode = null;
        }

        // 添加子节点的方法
        public void addChild(Node child) {
            this.setChildNode(child); // 设置当前节点为子节点的父节点
        }
    }

    public Node reverseNode(Node head) {
        Node prev = null;
        Node current = head;
        Node next = null;

        while (current != null) {
            next = current.getChildNode(); // 暂存下一个节点
            current.setChildNode(prev);    // 反转指针
            prev = current;               // prev 前移
            current = next;               // current 前移
        }

        return prev; // prev 最终指向新的头节点
    }

    public Node getOrganizationLinks(String organizationId, Map<String, DigitalTwinEntity> map, Node node){
        if(organizationId == null || !map.containsKey(organizationId)){
            return null;
        }
        // 获取当前组织实体
        DigitalTwinEntity orgEntity = map.get(organizationId);

        if (orgEntity == null) {
            return null;
        }

        // 创建当前节点
        Node currentNode = new Node(orgEntity.getId(), orgEntity.getEntityCode(), orgEntity.getEntityName());

        // 如果有父节点，则设置当前节点为其父节点的子节点
        if (node != null) {
            node.addChild(currentNode);
        }

        // 递归调用以处理下一级（实际上是向上构建）
        String parentOrganizationId = orgEntity.getOrganizationId();
        if (parentOrganizationId != null && !parentOrganizationId.isEmpty()) {
            getOrganizationLinks(parentOrganizationId, map, currentNode);
            return currentNode; // 返回父节点作为新的根节点
        }
        // 如果没有父节点，则当前节点就是根节点
        return currentNode;
    }

    @KLServiceDefinition(code = "deleteEntityByFilter", name = "根据过滤器批量删除实体")
    @KLServiceResult(code = "result", name = "结果 true为删除成功", dataType = "Boolean")
    public Boolean deleteEntityByFilter(
            @KLServiceParameter(code = "filter", name = "过滤条件", description = "过滤条件", dataType = "JSON", extraInfos = {"isRequired:true"}) JSONObject filter) throws Exception {
        log.info("deleteEntityByFilter filter={}", filter);

        String strFilter = filter.toString();
        String whereStr = QueryConverter.convertToSqlWhereClause(strFilter, false);
        List<Object> whereValue = QueryConverter.convertToSqlWhereValue(strFilter);
        String sql = "select ENTITY_CODE from DIGITAL_TWIN_ENTITY where " + whereStr;
        log.info("deleteEntityByFilter sql: {}", sql);
        // 构建查询参数
        List<Object> values = new ArrayList<>();
        if(whereValue != null && !whereValue.isEmpty()){
            values.addAll(whereValue);
        }
        List<Map<String, Object>> result = KLJdbc.query(sql, ResultSetHandler.mapListHandler(), values);
        if(result.isEmpty()){
            log.info("deleteEntityByFilter result is empty");
            return false;
        }
        String entityCodes = result.stream().map(v -> v.get("ENTITY_CODE").toString()).collect(Collectors.joining(","));
        return deleteEntity(entityCodes);
    }

    @KLServiceDefinition(code = "deleteEntity", name = "批量删除实体服务")
    @KLServiceResult(code = "result", name = "结果 true为删除成功", dataType = "Boolean")
    public Boolean deleteEntity(
            @KLServiceParameter(code = "entityCodes", name = "实体code", description = "实体code，多个以逗号分割", dataType = "STRING", extraInfos = {"isRequired:true"}) String entityCodes) throws Exception {
        log.info("deleteEntity entityCodes={}", entityCodes);
        if (entityCodes == null || entityCodes.isEmpty()) {

            log.error("updateEntityAlias entityCode is null");
            throw new RuntimeException("updateEntityAlias entityCode is null");
        }
        String currEntityCode = null;
        try{
            String[] entityCodesArray = entityCodes.split(",");
            for(String entityCode : entityCodesArray){
                currEntityCode = entityCode;
                DigitalTwinEntity entity = digitalTwinEntityMapper.queryEntityByCode(entityCode);
                if(entity == null){
                    if(entityRelationMapper.countByEntityCode(entityCode) > 0){
                        entityRelationMapper.deleteEntityRelation(entityCode, null, null);
                    }
                    log.error("updateEntityAlias entityCode not entity object");
                    continue;
                }

                List<DigitalTwinEntityRelation> list = entityRelationMapper.getTwinEntityByEntityType(entity.getAbilityCode(), 1, null);
                if (list.isEmpty()) {
                    return false;
                }
                Set<String> idSet = new HashSet<>();
                buildChileTreeByRelation(entity.getId(), list, idSet);
                if (!idSet.isEmpty()) {
                    if (entityRelationMapper.countTwinEntityByRelation(new ArrayList<>(idSet)) > 0L) {
                        return false;
                    }
                }
                //判断要删除的节点下是否还有元素
                DigitalTwinEntity twinEntity=new DigitalTwinEntity();
                twinEntity.setEntityType(1);
                idSet.add(entity.getId());
                twinEntity.setOrgIds(new ArrayList<>(idSet));
                Long countPage = entityRelationMapper.countPage(twinEntity);
                if(countPage>0){
                    log.error("该组织下还有实体元素，故不允许删除!");
                    throw new StatusCodeException(StatusCode.E_BAD_REQUEST, "该组织下还有实体元素，故不允许删除!");
                }

                DigitalTwin digitalTwin = DigitalTwinManager.getInstance().getEntity(entity.getTwinCode());
                if (digitalTwin == null) {
                    log.error("deleteEntity The twin entityCode={}，digitalTwin={} nonexistence", entityCode, entity.getTwinCode());
                    throw new StatusCodeException(StatusCode.E_BAD_REQUEST, String.format("The twin object[%s] nonexistence", entity.getTwinCode()));
                }

                aliasMapper.deleteByEntityId(entity.getId());
                entityRelationMapper.deleteEntityRelation(entityCode, entity.getAbilityCode(), null);
                digitalTwinEntityMapper.deleteById(entity.getId());

                // 删除实体缓存
                //remove already created entityCode of cache
                igniteCacheAble.delSetValue(Constant.DIGITAL_TWIN_ENTITY_CODE, entityCode);
                //remove dbEntityCode mapping entityCode relation
                igniteCacheAble.delKey(Constant.ENTITY_MAPPING_PRE + entityCode);
                //remove entityDataId of cache
                igniteCacheAble.delKey(Constant.DIGITAL_TWIN_ENTITY_PRE + entity.getAbilityCode() + ":" + entity.getTwinName() + ":" + entityCode);
                // 删除缓存中的实体基本信息
                igniteCacheAble.delKey(Constant.ENTITY_BASE_INFO_PRE + entity.getEntityCode());

                graphDBOperations.deleteTwinEntityData(TwinEntityDataInsertUpdateDto.builder()
                        .abilityCode(entity.getAbilityCode())
                        .twinCode(entity.getTwinCode())
                        .entityCode(entityCode)
                        .build());

                // 删除实体事件
                digitalTwin.deleteTableByEntityCode(entity.getAbilityCode(), entityCode);
                digitalTwin.twinEntityLifeCycleEvent(entity.getTwinCode(), entityCode, "DESTROY");

                DigitalEntitiesManager.getInstance().remove(entityCode);
            }
        }catch (Exception ex){
            log.error("deleteEntity failed  {}.", currEntityCode);
        }
        return true;
    }

    /**
     * 用于客户端与网关建立SSE连接,js中执行结果向网关发送数据,同步或异步,网关再将数据通过SSE推送至客户端
     * @param sendType 1-同步;2-异步(事件);默认为1-同步
     * @param content 内容
     * @return
     * @throws Exception
     */
    @KLServiceDefinition(code = "sendDataToGateway", name = "向网关发送数据")
    @KLServiceResult(code = "result", name = "结果true为发送成功", dataType = "Boolean")
    public Boolean sendDataToGateway(
            @KLServiceParameter(code = "sendType", name = "发送方式", description = "1-同步;2-异步(事件);默认为1-同步", dataType = "STRING", extraInfos = {"isRequired:false"}) String sendType,
            @KLServiceParameter(code = "content", name = "发送内容", description = "发送内容", dataType = "JSON", extraInfos = {"isRequired:true"}) JSONObject content) throws Exception {
        log.info("sendDataToGateway sendType={},content={}", sendType, content);
        if (StrUtil.isEmpty(sendType)){
            sendType = "1";
        }

        if("1".equals(sendType)){
            //同步回调网关返回数据
            String gatewayUrl = ThreadLocalUtil.getGatewayUrl();
            String sessionId = ThreadLocalUtil.getSessionId();
            content.put("sessionId", sessionId);

            log.info("调用网关,gatewayUrl={}", gatewayUrl);
            HttpUtil.post(gatewayUrl, content.toString());

        } else if ("2".equals(sendType)){
            //使用事件异步发送数据
            String topic = "gatewayEngineInnerTopic";

        }

        return true;
    }

}
