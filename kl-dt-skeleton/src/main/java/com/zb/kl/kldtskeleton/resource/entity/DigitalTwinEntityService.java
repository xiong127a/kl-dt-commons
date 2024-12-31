package com.zb.kl.kldtskeleton.resource.entity;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.StrUtil;
import com.google.common.collect.Lists;
import com.zb.kl.kldtcommons.common.Constant;
import com.zb.kl.kldtcommons.common.exceptions.CommonException;
import com.zb.kl.kldtcommons.entity.DigitalTwinEntity;
import com.zb.kl.kldtcommons.entity.DigitalTwinEntityAlias;
import com.zb.kl.kldtcommons.entity.DigitalTwinEntityRelation;
import com.zb.kl.kldtcommons.entity.TwinEntityQuery;
import com.zb.kl.kldtcommons.utils.SnowflakeIdWorker;
import com.zb.kl.kldtmetadata.metadata.*;
import com.zb.kl.kldtmetadata.metadata.annotations.KLResources;
import com.zb.kl.kldtmetadata.metadata.annotations.KLServiceDefinition;
import com.zb.kl.kldtmetadata.metadata.annotations.KLServiceParameter;
import com.zb.kl.kldtmetadata.metadata.annotations.KLServiceResult;
import com.zb.kl.kldtmetadata.types.DataSet;
import com.zb.kl.kldtmetadata.types.DataType;
import com.zb.kl.kldtmetadata.types.basictypes.*;
import com.zb.kl.kldtmetadata.types.collections.KVCollection;
import com.zb.kl.kldtmetadata.types.data.filters.*;
import com.zb.kl.kldtmetadata.utils.DataSchemaDefinitionFactory;
import com.zb.kl.kldtmetadata.utils.DataSetInstanceFactory;
import com.zb.kl.kldtmetadata.utils.JSONUtilities;
import com.zb.kl.kldtskeleton.entity.LocalStoreInfo;
import com.zb.kl.kldtskeleton.managers.DigitalTwinManager;
import com.zb.kl.kldtskeleton.mapper.DigitalTwinEntityAliasMapper;
import com.zb.kl.kldtskeleton.mapper.DigitalTwinEntityMapper;
import com.zb.kl.kldtskeleton.mapper.DigitalTwinEntityRelationMapper;
import com.zb.kl.kldtskeleton.skeleton.DigitalTwin;
import com.zb.kl.kldtskeleton.skeleton.ResourceModel;
import com.zb.kl.kldtskeleton.utils.DigitalEntityReserver;
import com.zb.kl.kldtskeleton.utils.SpringContextUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.jetbrains.annotations.NotNull;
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
@KLResources(name = "DigitalTwinEntityService", description = "数字孪生体实体服务")
public class DigitalTwinEntityService extends ResourceModel {

    private static final String STATUS = "status";
    private static final String MESSAGE = "message";

    private final SnowflakeIdWorker idWorker = new SnowflakeIdWorker(1, 3);

    private static final DigitalTwinEntityMapper digitalTwinEntityMapper = SpringContextUtil.getBean(DigitalTwinEntityMapper.class);
    private static final DigitalTwinEntityRelationMapper entityRelationMapper = SpringContextUtil.getBean(DigitalTwinEntityRelationMapper.class);

    private static final DigitalTwinEntityAliasMapper aliasMapper = SpringContextUtil.getBean(DigitalTwinEntityAliasMapper.class);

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
            @KLServiceParameter(code = "entityType", name = "实体类型 1-组织实体;2-孪生体实体", description = "实体类型 1-组织实体;2-元素实体;3-管理中心实体", dataType = "INT") Integer entityType,
            @KLServiceParameter(code = "relationCode", name = "关系code", description = "关系code", dataType = "STRING") String relationCode,
            @KLServiceParameter(code = "relationName", name = "关系名称", description = "关系名称", dataType = "STRING") String relationName) throws Exception {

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
        try {
            // 初始化实体属性值，并持久化实体对象
            digitalTwin.addTwinEntity(entityCode, description, null, entityName, organizationId, abilityCode, entityType, relationCode, relationName, id, twinName, 2);
            if (entityType == 2 && StrUtil.isNotEmpty(relationCode)) {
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
        //在设置线程变量的地方clean
//        finally {
//            ThreadLocalUtil.clear();
//        }
        dataSet.addRow(buildResult(true, id));
        return dataSet;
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

    @KLServiceDefinition(code = "updateOrganizationEntity", name = "编辑组织实体", description = "添加组织实体")
    @KLServiceResult(code = "result", name = "编辑组织实体操作结果", description = "编辑组织实体操作结果", dataType = "DataSet")
    public DataSet updateOrganizationEntity(
            @KLServiceParameter(code = "entityId", name = "实体id", description = "实体id", dataType = "STRING") String entityId,
            @KLServiceParameter(code = "entityName", name = "实体名称", description = "实体名称", dataType = "STRING") String entityName,
            @KLServiceParameter(code = "entityCode", name = "实体编码", description = "实体编码", dataType = "STRING") String entityCode,
            @KLServiceParameter(code = "organizationId", name = "上级组织", description = "上级组织", dataType = "STRING") String organizationId,
            @KLServiceParameter(code = "description", name = "描述", description = "描述", dataType = "STRING") String description,
            @KLServiceParameter(code = "relationCode", name = "关系code", description = "关系code", dataType = "STRING") String relationCode,
            @KLServiceParameter(code = "relationName", name = "关系名称", description = "关系名称", dataType = "STRING") String relationName) throws Exception {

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
        entity.setRelationCode(relationCode);
        entity.setRelationName(relationName);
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
                    DigitalTwinEntityRelation entityRelation = new DigitalTwinEntityRelation();
                    entityRelation.setId(idWorker.nextId() + "")
                            .setEntityId(entityId)
                            .setEntityCode(entityCode)
                            .setEntityName(entityName)
                            .setEntityType(entity.getEntityType())
                            .setTwinCode(entity.getTwinCode())
                            .setTwinId(entity.getTwinId())
                            .setManageCenterFlag(0)
                            .setAbilityCode(preAbilityCode)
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
            @KLServiceParameter(code = "param", name = "查询参数", description = "实体编码或实体名称", dataType = "STRING") String param) throws Exception {
        if (StringUtils.isEmpty(abilityId)) {
            throw new RuntimeException("entityFind abilityCode 参数不能为null");
        }
        final DataSet dataSet = DataSetInstanceFactory.createDataSetFromDataSchema(DataSchemaDefinitionFactory.ABILITY_ENTITY);
        DigitalTwinEntity twinEntity = new DigitalTwinEntity();
        twinEntity.setAbilityCode(abilityId);
        twinEntity.setEntityName(param);
        twinEntity.setEntityType(2);
        // 根据实体名称查询

        List<DigitalTwinEntity> twinEntities = digitalTwinEntityMapper.entityRelationPage(twinEntity, 0L, 999L, null);
        // 根据别名查询
        twinEntity.setEntityName(null);

        List<String> idList = null;
        if (StrUtil.isNotEmpty(param)) {
            List<DigitalTwinEntityAlias> aliasList = aliasMapper.getListByAliasName(param);
            if (!aliasList.isEmpty()) {
                idList = aliasList.stream().map(DigitalTwinEntityAlias::getEntityId).toList();
                twinEntity.setIdList(idList);
            }
        }
        if (idList != null && !idList.isEmpty()) {
            List<DigitalTwinEntity> twinEntityAlias = digitalTwinEntityMapper.entityRelationPage(twinEntity, 0L, 999L, null);
            // 合并两个列表
            List<DigitalTwinEntity> combinedList = Stream.concat(twinEntities.stream(), twinEntityAlias.stream()).toList();
            // 根据对象ID去重
            twinEntities = combinedList.stream()
                    .collect(Collectors.collectingAndThen(
                            Collectors.toMap(DigitalTwinEntity::getId, entity -> entity, (existing, replacement) -> existing),
                            map -> new ArrayList<>(map.values())
                    ));
        }
        if (CollUtil.isEmpty(twinEntities)) {
            log.info("entityFind 未查询到实体");
            return dataSet;
        }
        for (DigitalTwinEntity entity : twinEntities) {
            List<String> aliasList = new ArrayList<>();
            final KVCollection result = new KVCollection();
            result.put("entityId", new BasicString(entity.getId()));
            result.put("entityCode", new BasicString(entity.getEntityCode()));
            result.put("entityName", new BasicString(entity.getEntityName()));
            result.put("twinId", new BasicString(entity.getTwinId()));
            result.put("twinCode", new BasicString(entity.getTwinCode()));
            result.put("twinName", new BasicString(entity.getTwinName()));
            // 获取别名
            List<DigitalTwinEntityAlias> list = aliasMapper.getEntityAliasList(entity.getId());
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

    @KLServiceDefinition(code = "getEntityByTwinCode", name = "根据孪生体获取实体名称（包括了孪生体的下位孪生体）", description = "根据孪生体获取实体名称（包括了孪生体的下位孪生体）")
    @KLServiceResult(code = "result", name = "实体结果", description = "实体结果", dataType = "DataSet")
    public DataSet getEntityByTwinCode(
            @KLServiceParameter(code = "abilityCode", name = "能力中心Code", description = "能力中心Code", dataType = "STRING") String abilityCode,
            @KLServiceParameter(code = "twinCode", name = "孪生体Code", description = "孪生体编码", dataType = "STRING") String twinCode) throws Exception {
        if (StrUtil.isEmpty(abilityCode) || StrUtil.isEmpty(twinCode)) {
            throw new RuntimeException("getEntityByTwinCode abilityCode 和 twinCode 参数不能为null");
        }
        DigitalTwin digitalTwin = DigitalTwinManager.getInstance().getEntity(twinCode);
        if (digitalTwin == null) {
            log.error("没有当前孪生体 {}", twinCode);
            throw new RuntimeException("没有当前孪生体 " + twinCode);
        }
        TwinningDefinition twinDef = digitalTwin.getTwinningDefinition();
        if (twinDef == null) {
            log.error("该孪生体={}定义为null ", twinCode);
            throw new RuntimeException("该孪生体={}定义为null " + twinCode);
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

        // 过滤当前孪生体（包括所有子孪生体）的实体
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

    @KLServiceDefinition(code = "filter", name = "根据孪生体各属性面字段当前值，筛选过滤实体")
    @KLServiceResult(code = "result", name = "过滤结果", dataType = "DATASET")
    public DataSet filter(
            @KLServiceParameter(code = "abilityCode", name = "能力中心编码", dataType = "STRING",
                    extraInfos = {"isRequired:true"}) String abilityCode,
            @KLServiceParameter(code = "organizationCode", name = "组织编码", dataType = "STRING",
                    extraInfos = {"isRequired:false"}) String organizationCode,
            @KLServiceParameter(code = "twinCode", name = "孪生体编码", dataType = "STRING",
                    extraInfos = {"isRequired:true"}) String twinCode,
            @KLServiceParameter(code = "selectPropCodes", name = "筛选条件", description = "属性编码字符串数组", dataType = "STRING_ARRAY",
                    extraInfos = {"isRequired:false"}) List<String> selectPropCodes,
            @KLServiceParameter(code = "filter", name = "过滤条件", description = "过滤条件", dataType = "STRING",
                    extraInfos = {"isRequired:false"}) String filter,
            @KLServiceParameter(code = "maxResultCount", name = "最大返回数量", description = "整型，必须，默认及最大值10000", dataType = "INT",
                    extraInfos = {"isRequired:true", "defaultValue:10000"}) Integer maxResultCount) {

        // 查询符合条件的实体集合
        Result result = getResult(abilityCode, organizationCode, twinCode, filter);

        DataSet dataSet = new DataSet();
        List<PropertyDefinition> propertyDefinitions = result.digitalTwin().getTwinningDefinition().getProperties()
                .stream()
                .filter(propertyDefinition -> {
                    if (null != selectPropCodes && !selectPropCodes.isEmpty()) {
                        return selectPropCodes.contains(propertyDefinition.getCode());
                    }
                    return true;
                })
                .toList();
        DataSchemaDefinition schema = new DataSchemaDefinition(new ArrayList<>(propertyDefinitions));
        dataSet.setSchema(schema);

        KVCollection param = new KVCollection();
        DataSet filterDataSet;
        for (DigitalTwinEntity entity : result.entityList()) {
            LocalStoreInfo localStoreInfo = LocalStoreInfo.builder()
                    .abilityCode(abilityCode)
                    .twinCode(twinCode)
                    .entityCode(entity.getEntityCode())
                    .entityDataId(entity.getEntityCode()).build();

            try (DigitalEntityReserver ignore = new DigitalEntityReserver(localStoreInfo)) {

                if (null != result.filterPropCodes()) {
                    param.put("propertyCodes", new BasicString(result.filterPropCodes));
                    DataSet allValues = result.digitalTwin.executeService("getAllValues", param);

                    // 将结果处理成 属性编码#字段编码 格式
                    if (allValues.getData().isEmpty()) {
                        continue;
                    }


                    List<FieldDefinition> fieldDefinitions = new ArrayList<>();
                    KVCollection kvCollection = new KVCollection();
                    KVCollection firstRow = allValues.getData().getFirstRow();
                    for (Map.Entry<String, IBasicType> firstRowEntry : firstRow.entrySet()) {

                        String propCode = firstRowEntry.getKey();
                        DataSet aspectValue = ((BasicDataSet) firstRowEntry.getValue()).getValue();

                        List<FieldDefinition> fields = aspectValue.getSchema().getFields();
                        if (fields.isEmpty()) {
                            continue;
                        }

                        for (FieldDefinition field : fields) {
                            fieldDefinitions.add(new FieldDefinition(propCode + "#" + field.getCode(), field.getName(), field.getDescription(), field.getDataType()));
                        }

                        KVCollection aspectFirstRow = aspectValue.getData().getFirstRow();
                        if (null == aspectFirstRow || aspectFirstRow.isEmpty()) {
                            continue;
                        }

                        for (Map.Entry<String, IBasicType> aspectFirstRowEntry : aspectFirstRow.entrySet()) {
                            kvCollection.put(propCode + "#" + aspectFirstRowEntry.getKey(), aspectFirstRowEntry.getValue());
                        }
                    }

                    filterDataSet = new DataSet();
                    filterDataSet.setSchema(new DataSchemaDefinition(fieldDefinitions));
                    filterDataSet.addRow(kvCollection);
                    filterDataSet.filterRows(result.filterCollection());

                    // 符合条件，添加到返回结果集
                    if (!filterDataSet.getData().isEmpty()) {
                        dataSet.addRow(allValues.getFirstRow());
                    }
                } else {
                    DataSet allValues = result.digitalTwin.executeService("getAllValues", param);
                    dataSet.addRow(allValues.getFirstRow());
                }

                if (dataSet.getRowCount() >= maxResultCount) {
                    break;
                }
            } catch (Exception e) {
                throw new RuntimeException(e);
            }

        }
        return dataSet;
    }

    @NotNull
    private static Result getResult(String abilityCode, String organizationCode, String twinCode, String filter) {
        TwinEntityQuery twinEntityQuery = new TwinEntityQuery();
        twinEntityQuery.setAbilityCode(abilityCode);
        twinEntityQuery.setTwinCode(twinCode);
        if (null != organizationCode && !organizationCode.isEmpty()) {
            twinEntityQuery.setOrganizationCode(organizationCode);
        }
        List<DigitalTwinEntity> entityList = digitalTwinEntityMapper.getDigitalTwinEntityList(twinEntityQuery);

        // 根据IFilter对象进行过滤
        DigitalTwin digitalTwin = DigitalTwinManager.getInstance().getEntity(twinCode);
        if (null == digitalTwin) {
            log.error("The twin instance[twinCode={}] does not exist.", twinCode);

            throw CommonException.error(String.format("The twin instance[twinCode=%s] does not exist.", twinCode));
        }

        // 将字符串转换为IFilter对象
        FilterCollection filterCollection = null;
        String filterPropCodes = null;
        if (null != filter && !filter.isEmpty()) {
            JSONObject jsonObject = JSONUtilities.readJSON(filter);
            if (!jsonObject.has("filterPropCodes") || !jsonObject.has("filters") || !jsonObject.has("type")) {
                log.error("Specify the query attribute face and specify the filter criteria.");

                throw CommonException.error("Specify the query attribute face and specify the filter criteria.");
            }

            filterPropCodes = jsonObject.getString("filterPropCodes");
            String conditionType = jsonObject.getString("type");

            if ("AND".equalsIgnoreCase(conditionType)) {
                filterCollection = new AndFilterCollection();
            } else if ("OR".equalsIgnoreCase(conditionType)) {
                filterCollection = new OrFilterCollection();
            }
            if (null == filterCollection) {
                throw CommonException.error("Filtering inter-condition relationships should only be and or OR.");
            }

            JSONArray filters = jsonObject.getJSONArray("filters");
            if (!filters.isEmpty()) {

                JSONObject filterJsonObject;
                String filterType;
                String fieldName;
                RangeFilter rangeFilter;
                for (Object filterObj : filters) {

                    filterJsonObject = JSONUtilities.readJSON(filterObj.toString());

                    if (!filterJsonObject.has("type") || !filterJsonObject.has("fieldName")) {
                        log.error("Specify the filter criteria type or fieldName.");
                        throw CommonException.error("Specify the filter criteria type or fieldName.");
                    }
                    filterType = filterJsonObject.getString("type");
                    fieldName = filterJsonObject.getString("fieldName");

                    switch (filterType) {
                        case "LT":
                            if (filterJsonObject.has("caseSensitive")) {
                                rangeFilter = new RangeFilter(fieldName, RangeFilter.Type.LT, filterJsonObject.get("value"), filterJsonObject.getBoolean("caseSensitive"));
                            } else {
                                rangeFilter = new RangeFilter(fieldName, RangeFilter.Type.LT, filterJsonObject.get("value"));
                            }

                            filterCollection.addFilter(rangeFilter);
                            break;
                        case "LE":
                            if (filterJsonObject.has("caseSensitive")) {
                                rangeFilter = new RangeFilter(fieldName, RangeFilter.Type.LE, filterJsonObject.get("value"), filterJsonObject.getBoolean("caseSensitive"));
                            } else {
                                rangeFilter = new RangeFilter(fieldName, RangeFilter.Type.LE, filterJsonObject.get("value"));
                            }

                            filterCollection.addFilter(rangeFilter);
                            break;
                        case "EQ":
                            if (filterJsonObject.has("caseSensitive")) {
                                rangeFilter = new RangeFilter(fieldName, RangeFilter.Type.EQ, filterJsonObject.get("value"), filterJsonObject.getBoolean("caseSensitive"));
                            } else {
                                rangeFilter = new RangeFilter(fieldName, RangeFilter.Type.EQ, filterJsonObject.get("value"));
                            }

                            filterCollection.addFilter(rangeFilter);
                            break;
                        case "GE":
                            if (filterJsonObject.has("caseSensitive")) {
                                rangeFilter = new RangeFilter(fieldName, RangeFilter.Type.GE, filterJsonObject.get("value"), filterJsonObject.getBoolean("caseSensitive"));
                            } else {
                                rangeFilter = new RangeFilter(fieldName, RangeFilter.Type.GE, filterJsonObject.get("value"));
                            }

                            filterCollection.addFilter(rangeFilter);
                            break;
                        case "GT":
                            if (filterJsonObject.has("caseSensitive")) {
                                rangeFilter = new RangeFilter(fieldName, RangeFilter.Type.GT, filterJsonObject.get("value"), filterJsonObject.getBoolean("caseSensitive"));
                            } else {
                                rangeFilter = new RangeFilter(fieldName, RangeFilter.Type.GT, filterJsonObject.get("value"));
                            }

                            filterCollection.addFilter(rangeFilter);
                            break;
                        case "NE":
                            if (filterJsonObject.has("caseSensitive")) {
                                rangeFilter = new RangeFilter(fieldName, RangeFilter.Type.NE, filterJsonObject.get("value"), filterJsonObject.getBoolean("caseSensitive"));
                            } else {
                                rangeFilter = new RangeFilter(fieldName, RangeFilter.Type.NE, filterJsonObject.get("value"));
                            }

                            filterCollection.addFilter(rangeFilter);
                            break;
                        case "IN":
                            if (!filterJsonObject.has("values") || !filterJsonObject.has("inclusive")) {
                                log.error("Missing data set or inclusive.");

                                throw CommonException.error("Missing data set or inclusive.");
                            }

                            if (filterJsonObject.has("caseSensitive")) {
                                filterCollection.addFilter(new SetFilter(fieldName, filterJsonObject.getJSONArray("values").toList(),
                                        filterJsonObject.getBoolean("inclusive"), filterJsonObject.getBoolean("caseSensitive")));
                            } else {
                                filterCollection.addFilter(new SetFilter(fieldName, filterJsonObject.getJSONArray("values").toList(),
                                        filterJsonObject.getBoolean("inclusive")));
                            }

                            break;
                    }
                }
            }
        }
        return new Result(entityList, digitalTwin, filterCollection, filterPropCodes);
    }

    private record Result(List<DigitalTwinEntity> entityList, DigitalTwin digitalTwin,
                          FilterCollection filterCollection, String filterPropCodes) {
    }

    @KLServiceDefinition(code = "count", name = "根据孪生体各属性面字段当前值，统计符合过滤条件的实体数量")
    @KLServiceResult(code = "result", name = "过滤结果", dataType = "INT")
    public Integer count(
            @KLServiceParameter(code = "abilityCode", name = "能力中心编码", dataType = "STRING",
                    extraInfos = {"isRequired:true"}) String abilityCode,
            @KLServiceParameter(code = "organizationCode", name = "组织编码", dataType = "STRING",
                    extraInfos = {"isRequired:false"}) String organizationCode,
            @KLServiceParameter(code = "twinCode", name = "孪生体编码", dataType = "STRING",
                    extraInfos = {"isRequired:true"}) String twinCode,
            @KLServiceParameter(code = "filter", name = "过滤条件", description = "过滤条件", dataType = "STRING",
                    extraInfos = {"isRequired:false"}) String filter) {
        Result result = getResult(abilityCode, organizationCode, twinCode, filter);

        if (null == result.filterPropCodes) {
            return result.entityList.size();
        }

        int count = 0;
        DataSet filterDataSet;
        KVCollection param = new KVCollection();
        for (DigitalTwinEntity entity : result.entityList()) {
            LocalStoreInfo localStoreInfo = LocalStoreInfo.builder()
                    .abilityCode(abilityCode)
                    .twinCode(twinCode)
                    .entityCode(entity.getEntityCode())
                    .entityDataId(entity.getEntityCode()).build();

            try (DigitalEntityReserver ignore = new DigitalEntityReserver(localStoreInfo)) {

                if (null != result.filterPropCodes()) {
                    param.put("propertyCodes", new BasicString(result.filterPropCodes));
                    DataSet allValues = result.digitalTwin.executeService("getAllValues", param);

                    // 将结果处理成 属性编码#字段编码 格式
                    if (allValues.getData().isEmpty()) {
                        continue;
                    }


                    List<FieldDefinition> fieldDefinitions = new ArrayList<>();
                    KVCollection kvCollection = new KVCollection();
                    KVCollection firstRow = allValues.getData().getFirstRow();
                    for (Map.Entry<String, IBasicType> firstRowEntry : firstRow.entrySet()) {

                        String propCode = firstRowEntry.getKey();
                        DataSet aspectValue = ((BasicDataSet) firstRowEntry.getValue()).getValue();

                        List<FieldDefinition> fields = aspectValue.getSchema().getFields();
                        if (fields.isEmpty()) {
                            continue;
                        }

                        for (FieldDefinition field : fields) {
                            fieldDefinitions.add(new FieldDefinition(propCode + "#" + field.getCode(), field.getName(), field.getDescription(), field.getDataType()));
                        }

                        KVCollection aspectFirstRow = aspectValue.getData().getFirstRow();
                        if (null == aspectFirstRow || aspectFirstRow.isEmpty()) {
                            continue;
                        }

                        for (Map.Entry<String, IBasicType> aspectFirstRowEntry : aspectFirstRow.entrySet()) {
                            kvCollection.put(propCode + "#" + aspectFirstRowEntry.getKey(), aspectFirstRowEntry.getValue());
                        }
                    }

                    filterDataSet = new DataSet();
                    filterDataSet.setSchema(new DataSchemaDefinition(fieldDefinitions));
                    filterDataSet.addRow(kvCollection);
                    filterDataSet.filterRows(result.filterCollection());

                    // 符合条件，添加到返回结果集
                    if (!filterDataSet.getData().isEmpty()) {
                        count++;
                    }
                }
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }

        return count;
    }

}
