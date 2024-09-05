package com.zb.kl.kldtskeleton.resource.entity;

import cn.hutool.core.date.DateUtil;
import com.zb.kl.kldtcommons.entity.DigitalTwinEntity;
import com.zb.kl.kldtcommons.enums.DigitalTwinStatus;
import com.zb.kl.kldtmetadata.metadata.annotations.KLResources;
import com.zb.kl.kldtmetadata.metadata.annotations.KLServiceDefinition;
import com.zb.kl.kldtmetadata.metadata.annotations.KLServiceParameter;
import com.zb.kl.kldtmetadata.metadata.annotations.KLServiceResult;
import com.zb.kl.kldtmetadata.types.DataSet;
import com.zb.kl.kldtmetadata.types.basictypes.BasicBoolean;
import com.zb.kl.kldtmetadata.types.basictypes.BasicInteger;
import com.zb.kl.kldtmetadata.types.basictypes.BasicString;
import com.zb.kl.kldtmetadata.types.collections.KVCollection;
import com.zb.kl.kldtmetadata.utils.DataSchemaDefinitionFactory;
import com.zb.kl.kldtmetadata.utils.DataSetInstanceFactory;
import com.zb.kl.kldtskeleton.managers.DigitalTwinManager;
import com.zb.kl.kldtskeleton.mapper.DigitalTwinEntityMapper;
import com.zb.kl.kldtskeleton.skeleton.DigitalTwin;
import com.zb.kl.kldtskeleton.skeleton.ResourceModel;
import com.zb.kl.kldtskeleton.utils.SpringContextUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.util.UUID;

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

    private static final DigitalTwinEntityMapper digitalTwinEntityMapper = SpringContextUtil.getBean(DigitalTwinEntityMapper.class);

    @KLServiceDefinition(code = "addOrganizationEntity", name = "添加组织实体", description = "添加组织实体")
    @KLServiceResult(code = "result", name = "添加组织实体操作结果", description = "添加组织实体操作结果", dataType = "BOOLEAN")
    public DataSet addOrganizationEntity(
            @KLServiceParameter(code = "entityName", name = "实体名称", description = "实体名称", dataType = "STRING") String entityName,
            @KLServiceParameter(code = "entityCode", name = "实体编码", description = "实体编码", dataType = "STRING") String entityCode,
            @KLServiceParameter(code = "twinCode", name = "孪生体code", description = "孪生体code", dataType = "STRING") String twinCode,
            @KLServiceParameter(code = "twinName", name = "孪生体名称", description = "孪生体名称", dataType = "STRING") String twinName,
            @KLServiceParameter(code = "organizationId", name = "上级组织", description = "上级组织", dataType = "STRING") String organizationId,
            @KLServiceParameter(code = "description", name = "描述", description = "描述", dataType = "STRING") String description,
            @KLServiceParameter(code = "abilityCode", name = "能力code", description = "能力code", dataType = "STRING") String abilityCode,
            @KLServiceParameter(code = "entityType", name = "实体类型 1-组织实体;2-孪生体实体", description = "实体类型 1-组织实体;2-孪生体实体", dataType = "INT") Integer entityType,
            @KLServiceParameter(code = "relationCode", name = "关系code", description = "关系code", dataType = "STRING") String relationCode,
            @KLServiceParameter(code = "relationName", name = "关系名称", description = "关系名称", dataType = "STRING") String relationName) throws Exception {

        final DataSet dataSet = DataSetInstanceFactory.createDataSetFromDataSchema(DataSchemaDefinitionFactory.CHECK_SCRIPT_RESULT);

        if(digitalTwinEntityMapper.countByCode(entityCode) > 0){
            dataSet.addRow(buildResult(false, "entityCode = "+entityCode+" 已存在"));
            return dataSet;
        }
        if(digitalTwinEntityMapper.countByName(entityName) > 0){
            dataSet.addRow(buildResult(false, "entityName = "+entityName+" 已存在"));
            return dataSet;
        }

        String id  = UUID.randomUUID().toString();
        DigitalTwinEntity digitalTwinEntity = DigitalTwinEntity.builder()
                .id(id)
                .entityCode(entityCode)
                .entityName(entityName)
                .twinId(getId())
                .twinCode(twinCode)
                .twinName(twinName)
                .abilityCode(abilityCode)
//                .processCode(processCode)
                .entityDataId(twinCode)
                .generateType(1)
                .createTime(DateUtil.date())
                .updateTime(DateUtil.date())
                .description(description)
                .organizationId(organizationId)
                .entityType(entityType)
                .relationCode(relationCode)
                .relationName(relationName)
                .build();
        digitalTwinEntityMapper.save(digitalTwinEntity);


//        DigitalTwin digitalTwin = verificationData(entityName, entityCode, twinCode, abilityCode);
//        try {
//            // 初始化实体属性值，并持久化实体对象
//            digitalTwin.addTwinEntity(entityName, entityCode, description, organizationId, entityType);
//            if (entityType == 2) {
//                // 设置当前孪生体实体关联孪生体实体code
//                digitalTwin.setRelationEntityCode(relationCode, twinCode, entityCode);
//            }
//        } catch (Exception e) {
//            log.error("addOrganizationEntity 添加组织孪生体程序异常", e);
//            throw new RuntimeException("addOrganizationEntity 添加组织孪生体程序异常", e);
//        }
        dataSet.addRow(buildResult(true, id));
        return dataSet;
    }

    public DigitalTwin verificationData(String entityName, String entityCode, String twinCode, String abilityCode) {
        if (StringUtils.isEmpty(entityName)) {
            throw new RuntimeException("addOrganizationEntity entityName 参数不能为null");
        }
        if (StringUtils.isEmpty(entityCode)) {
            throw new RuntimeException("addOrganizationEntity entityCode 参数不能为null");
        }
        if (StringUtils.isEmpty(twinCode)) {
            throw new RuntimeException("addOrganizationEntity twinCode 参数不能为null");
        }
        if (StringUtils.isEmpty(abilityCode)) {
            throw new RuntimeException("addOrganizationEntity abilityCode 参数不能为null");
        }
        DigitalTwin digitalTwin = DigitalTwinManager.getInstance().getEntity(DigitalTwin.getAbilityTwinCodesAndSuffix(abilityCode, twinCode));
        if (null == digitalTwin) {
            log.error("没有当前孪生体 {}", twinCode);
            throw new RuntimeException("没有当前孪生体 " + twinCode);
        }
        if (!DigitalTwinStatus.START.getCode().equals(digitalTwin.getStatus())) {
            log.error("The digitalTwin status = [{}], It's Off-line state  !", digitalTwin.getStatus());
            throw new RuntimeException("The digitalTwin " + twinCode + " status = " + digitalTwin.getStatus() + ", It's Off-line state  !");
        }
        return digitalTwin;
    }

    @KLServiceDefinition(code = "updateOrganizationEntity", name = "编辑组织实体", description = "添加组织实体")
    @KLServiceResult(code = "result", name = "编辑组织实体操作结果", description = "编辑组织实体操作结果", dataType = "BOOLEAN")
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
//        DigitalTwin digitalTwin = verificationData(entityName, entityCode, twinCode, abilityCode);
//        DigitalTwinEntityMapper mapper = digitalTwin.getDigitalTwinEntityMapper();
//        DigitalTwinEntity entity = mapper.getById(entityId);
//        if (null == entity) {
//            throw new RuntimeException("没有当前孪生体 " + entityId + "-" + entityCode);
//        }
        DigitalTwinEntity entity = digitalTwinEntityMapper.getById(entityId);
        if(!entity.getEntityName().equals(entityName)){
            if(digitalTwinEntityMapper.countByName(entityName) > 0){
                dataSet.addRow(buildResult(false, "entityName = "+entityName+" 已存在"));
                return dataSet;
            }
        }
        if(!entity.getEntityCode().equals(entityCode)){
            if(digitalTwinEntityMapper.countByCode(entityCode) > 0){
                dataSet.addRow(buildResult(false, "entityCode = "+entityCode+" 已存在"));
                return dataSet;
            }
        }

        entity.setEntityCode(entityCode);
        entity.setEntityName(entityName);
        entity.setUpdateTime(DateUtil.date());
        entity.setDescription(description);
        entity.setOrganizationId(organizationId);
        entity.setRelationCode(relationCode);
        entity.setRelationName(relationName);
        digitalTwinEntityMapper.update(entity);

        dataSet.addRow(buildResult(true, "修改成功！！"));
        return dataSet;
    }

    private KVCollection buildResult(final boolean status, final String msg) {
        final KVCollection result = new KVCollection();
        result.put(STATUS, new BasicBoolean(status));
        result.put(MESSAGE, new BasicString(msg));
        return result;
    }

}
