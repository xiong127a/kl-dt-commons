package com.zb.kl.kldtskeleton.mapper;

import com.zb.kl.kldtcommons.entity.DigitalTwinRelation;

/**
 * @date 2024/7/23 14:22
 * @author chenghuikang
 * @version 1.0
 * @description
 **/
public interface RelationshipDefinitionMapper2 {
    /**
     * 根据关系code查询对应关系实体
     * @param relationCode
     * @return
     */
    DigitalTwinRelation getRelationShipByRelationCode(String relationCode);
}
