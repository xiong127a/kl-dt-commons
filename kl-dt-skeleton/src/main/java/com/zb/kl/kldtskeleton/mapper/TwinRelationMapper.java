package com.zb.kl.kldtskeleton.mapper;

import com.zb.kl.kldtcommons.entity.ArrangeDigitalTwinRelation;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @date 2024/9/2 14:39
 * @author chenghuikang
 * @version 1.0
 * @description
 **/
public interface TwinRelationMapper {

    ArrangeDigitalTwinRelation getRelation(@Param("twinId") String twinId, @Param("relationCode") String relationCode);

    List<ArrangeDigitalTwinRelation> getRelationList(@Param("twinId") String twinId);
}
