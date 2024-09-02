package com.zb.kl.kldtskeleton.resource.entity;

import cn.hutool.core.date.DateUtil;
import com.zb.kl.kldtcommons.entity.DigitalTwinEntity;
import com.zb.kl.kldtcommons.enums.DigitalTwinStatus;
import com.zb.kl.kldtcommons.utils.response.Response;
import com.zb.kl.kldtmetadata.metadata.annotations.KLResources;
import com.zb.kl.kldtmetadata.metadata.annotations.KLServiceDefinition;
import com.zb.kl.kldtmetadata.metadata.annotations.KLServiceParameter;
import com.zb.kl.kldtmetadata.metadata.annotations.KLServiceResult;
import com.zb.kl.kldtmetadata.types.DataSet;
import com.zb.kl.kldtskeleton.managers.DigitalTwinManager;
import com.zb.kl.kldtskeleton.mapper.DigitalTwinEntityMapper;
import com.zb.kl.kldtskeleton.skeleton.DigitalTwin;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import static com.baomidou.mybatisplus.extension.toolkit.Db.getById;

/**
 * @Author: wyt
 * @CreateTime: 2024-08-26  10:14
 * @Description: TODO
 */


@Slf4j
@KLResources(name = "DigitalTwinEntityService", description = "数字孪生体实体服务")
public class DigitalTwinEntityService {



    @KLServiceDefinition(name = "addOrganizationEntity", description = "添加组织实体")
    @KLServiceResult(name = "result", description = "添加组织实体", dataType = "BOOLEAN")
    public Boolean addOrganizationEntity(
                                        @KLServiceParameter(name = "entityName", description = "实体名称", dataType = "STRING") String entityName,
                                        @KLServiceParameter(name = "entityCode", description = "实体编码", dataType = "STRING") String entityCode,
                                        @KLServiceParameter(name = "twinCode", description = "孪生体code", dataType = "STRING") String twinCode,
                                        @KLServiceParameter(name = "organizationId", description = "上级组织", dataType = "STRING") String organizationId,
                                        @KLServiceParameter(name = "description", description = "描述", dataType = "STRING") String description,
                                        @KLServiceParameter(name = "abilityCode", description = "能力code", dataType = "STRING") String abilityCode,
                                        @KLServiceParameter(name = "entityType", description = "实体类型 1-组织实体;2-孪生体实体", dataType = "INT") Integer entityType,
                                        @KLServiceParameter(name = "relationCode", description = "关系code", dataType = "STRING") String relationCode) {

        DigitalTwin digitalTwin = verificationData(entityName, entityCode, twinCode, abilityCode);
        try {
            // 初始化实体属性值，并持久化实体对象
            digitalTwin.addTwinEntity(entityName, entityCode, description, organizationId, entityType);
            if(entityType == 2){
                // 设置当前孪生体实体关联孪生体实体code
                digitalTwin.setRelationEntityCode(relationCode, twinCode, entityCode);
            }
        }catch (Exception e){
            log.error("addOrganizationEntity 添加组织孪生体程序异常", e);
            throw new RuntimeException("addOrganizationEntity 添加组织孪生体程序异常", e);
        }
        return true;
    }

    public DigitalTwin verificationData(String entityName, String entityCode, String twinCode, String abilityCode){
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
            throw new RuntimeException("没有当前孪生体 "+twinCode);
        }
        if (!DigitalTwinStatus.START.getCode().equals(digitalTwin.getStatus())) {
            log.error("The digitalTwin status = [{}], It's Off-line state  !", digitalTwin.getStatus());
            throw new RuntimeException("The digitalTwin "+twinCode+" status = "+digitalTwin.getStatus()+", It's Off-line state  !");
        }
        return digitalTwin;
    }

    @KLServiceDefinition(name = "updateOrganizationEntity", description = "添加组织实体")
    @KLServiceResult(name = "result", description = "编辑组织实体", dataType = "BOOLEAN")
    public Boolean updateOrganizationEntity(
                                        @KLServiceParameter(name = "entityId", description = "实体id", dataType = "STRING") String entityId,
                                        @KLServiceParameter(name = "entityName", description = "实体名称", dataType = "STRING") String entityName,
                                         @KLServiceParameter(name = "entityCode", description = "实体编码", dataType = "STRING") String entityCode,
                                         @KLServiceParameter(name = "twinCode", description = "生体code", dataType = "STRING") String twinCode,
                                         @KLServiceParameter(name = "organizationId", description = "上级组织", dataType = "STRING") String organizationId,
                                         @KLServiceParameter(name = "description", description = "描述", dataType = "STRING") String description,
                                         @KLServiceParameter(name = "abilityCode", description = "能力code", dataType = "STRING") String abilityCode) {

        if (StringUtils.isEmpty(entityId)) {
            throw new RuntimeException("addOrganizationEntity entityId 参数不能为null");
        }
        DigitalTwin digitalTwin = verificationData(entityName, entityCode, twinCode, abilityCode);
        DigitalTwinEntityMapper mapper = digitalTwin.getDigitalTwinEntityMapper();
        DigitalTwinEntity entity = mapper.getById(entityId);
        if (null == entity){
            throw new RuntimeException("没有当前孪生体 "+entityId+"-"+entityCode);
        }
        entity.setEntityCode(entityCode);
        entity.setEntityName(entityName);
        entity.setUpdateTime(DateUtil.date());
        entity.setDescription(description);
        entity.setOrganizationId(organizationId);
        mapper.update(entity);
        return true;
    }


}
