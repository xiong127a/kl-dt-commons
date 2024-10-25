package com.zb.kl.kldtskeleton.mapper;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zb.kl.kldtcommons.entity.DigitalTwinEntityRelation;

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
    DigitalTwinEntityRelation getEntityRelation(String entityCode, String abilityCode, String organizationId);

}
