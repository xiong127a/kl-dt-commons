package com.zb.kl.kldtskeleton.mapper;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zb.kl.kldtcommons.entity.DigitalTwinEntity;
import com.zb.kl.kldtcommons.entity.DigitalTwinEntityRelation;
import com.zb.kl.kldtcommons.entity.TwinEntityQuery;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@DS("igniteBuilder")
public interface DigitalTwinEntityRelationMapper extends BaseMapper<DigitalTwinEntityRelation> {

    /**
     * 根据实体编码查询实体关联关系
     * @param entityCode
     * @return
     */
    List<DigitalTwinEntityRelation> getEntityRelationByEntityCode(String entityCode);

    /**
     * 保存实体关联关系
     * @param entityRelation
     */
    void save(DigitalTwinEntityRelation entityRelation);

    /**
     * 更新实体关联关系
     * @param entityRelation
     */
    void update(DigitalTwinEntityRelation entityRelation);

    void updateByCode(DigitalTwinEntityRelation entityRelation);

    void deleteById(String id);

    /**
     * 根据实体编码、能力编码、组织编码查询实体关联关系
     * @param entityCode
     * @param abilityCode
     * @param organizationId
     * @return
     */
    DigitalTwinEntityRelation getEntityRelation(@Param("entityCode") String entityCode, @Param("abilityCode") String abilityCode, @Param("organizationId") String organizationId);

    List<DigitalTwinEntityRelation> getEntityRelations(@Param("entityCode") String entityCode, @Param("abilityCode") String abilityCode);

    void deleteEntityRelation(@Param("entityCode") String entityCode, @Param("abilityCode") String abilityCode, @Param("organizationId") String organizationId);

    List<DigitalTwinEntityRelation> getEntityRelationByAbilityCode(String abilityCode);

    List<DigitalTwinEntityRelation> getEntityRelationList(@Param("abilityCode")String abilityCode, @Param("organizationId")String organizationId);

    List<DigitalTwinEntityRelation> page(@Param("twinEntity") DigitalTwinEntity twinEntity, @Param("limitCount") Long limitCount, @Param("pageSize") Long pageSize);
    Long countPage(@Param("twinEntity") DigitalTwinEntity twinEntity);

    Long countTwinEntityByRelation(@Param("idList") List<String> idList);

    Long countByEntityCode(@Param("entityCode") String entityCode);

    List<DigitalTwinEntityRelation> getTwinEntityByEntityType(@Param("abilityCode") String abilityCode, @Param("entityType") Integer entityType, @Param("queryParam") String queryParam);

    List<DigitalTwinEntityRelation> getEntityByNode(@Param("abilityCode") String abilityCode, @Param("idList") List<String> idList, @Param("limitCount") Long limitCount, @Param("pageSize") Long pageSize, @Param("entityNameParam") String entityNameParam);
    Long getEntityByNodeCount(@Param("abilityCode") String abilityCode, @Param("idList") List<String> idList, @Param("entityNameParam") String entityNameParam);

    void deleteByEntityAbilityCode(@Param("entityCode") String entityCode, @Param("abilityCode") String abilityCode);

    List<DigitalTwinEntityRelation> getEntityByAbilityCode(@Param("abilityCode") String abilityCode, @Param("entityType") Integer entityType);

    List<DigitalTwinEntityRelation> getEntityByAbilityCodeAndEntityId(@Param("abilityCode") String abilityCode, @Param("entityType") Integer entityType, @Param("entityId") String entityId);

    void deleteByEntityId(@Param("abilityCode") String abilityCode, @Param("entityId") String entityId);

    Long isManageCenterEntity(@Param("abilityCode")String abilityCode, @Param("entityIdList") List<String> entityIdList, @Param("entityType") Integer entityType);

    List<DigitalTwinEntityRelation> getTwinByAbilityCode(@Param("abilityCode") String abilityCode);

    Long entityCountPage(@Param("twinEntity") TwinEntityQuery twinEntity, @Param("orgIdList") List<String> orgIdList);
    List<DigitalTwinEntityRelation> entityPageList(@Param("twinEntity") TwinEntityQuery twinEntity, @Param("orgIdList") List<String> orgIdList);
}
