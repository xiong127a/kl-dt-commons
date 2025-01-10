package com.zb.kl.kldtskeleton.mapper;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zb.kl.kldtcommons.entity.DigitalTwinMixEntity;
import org.apache.ibatis.annotations.Param;

/**
 * @date 2024/3/5 17:55
 * @author chenghuikang
 * @version 1.0
 * @description 孪生体实体持久化接口
 **/

@DS("igniteBuilder")
public interface DigitalTwinMixEntityMapper extends BaseMapper<DigitalTwinMixEntity> {
    /**
     * 保存孪生体实体
     *
     * @param digitalTwinEntity
     */
    void save(DigitalTwinMixEntity digitalTwinEntity);

    DigitalTwinMixEntity getById(@Param("id") String id);
}
