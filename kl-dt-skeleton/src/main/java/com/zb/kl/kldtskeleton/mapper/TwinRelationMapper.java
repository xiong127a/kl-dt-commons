package com.zb.kl.kldtskeleton.mapper;

import com.zb.kl.kldtcommons.entity.ModelRelation;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @date 2024/9/2 14:39
 * @author chenghuikang
 * @version 1.0
 * @description
 **/
public interface TwinRelationMapper {

    ModelRelation getRelation(@Param("twinCode") String twinCode, @Param("relationCode") String code);

    List<ModelRelation> getRelationList(@Param("twinCode") String twinCode);
}
