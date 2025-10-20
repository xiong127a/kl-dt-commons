package com.zb.kl.kldtskeleton.mapper;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zb.kl.kldtcommons.entity.DigitalTwinEntityAlignment;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @Author: wyt
 * @CreateTime: 2025-09-18  14:51
 * @Description: TODO
 */
@DS("igniteBuilder")
public interface DigitalTwinEntityAlignmentMapper extends BaseMapper<DigitalTwinEntityAlignment> {
    List<DigitalTwinEntityAlignment> similarityPage(@Param("twinCode")String twinCode, @Param("entityName")String entityName, @Param("pageNo") Long pageNo, @Param("pageSize") Long pageSize);
    Long similarityCount(@Param("twinCode")String twinCode, @Param("entityName")String entityName);
}
