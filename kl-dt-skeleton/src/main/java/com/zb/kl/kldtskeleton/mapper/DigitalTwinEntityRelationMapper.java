package com.zb.kl.kldtskeleton.mapper;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zb.kl.kldtcommons.entity.DigitalTwinEntityRelation;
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

    /**
     * 根据实体编码、能力编码、组织编码查询实体关联关系
     * @param entityCode
     * @param abilityCode
     * @param organizationId
     * @return
     */
    DigitalTwinEntityRelation getEntityRelation(@Param("entityCode") String entityCode, @Param("abilityCode") String abilityCode, @Param("organizationId") String organizationId);

    void deleteEntityRelation(@Param("entityCode") String entityCode, @Param("abilityCode") String abilityCode, @Param("organizationId") String organizationId);

    List<DigitalTwinEntityRelation> getEntityRelationByAbilityCode(String abilityCode);

    List<DigitalTwinEntityRelation> getEntityRelationList(@Param("abilityCode")String abilityCode, @Param("organizationId")String organizationId);

    List<DigitalTwinEntityRelation> page(@Param("abilityCode")String abilityCode, @Param("organizationId")String organizationId, @Param("param")String param, @Param("limitCount") Long limitCount, @Param("pageSize") Long pageSize);

}
