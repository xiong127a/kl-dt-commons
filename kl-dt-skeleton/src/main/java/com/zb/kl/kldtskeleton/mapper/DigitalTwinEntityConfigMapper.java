package com.zb.kl.kldtskeleton.mapper;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zb.kl.kldtcommons.entity.DigitalTwinEntityConfig;

@DS("igniteBuilder")
public interface DigitalTwinEntityConfigMapper extends BaseMapper<DigitalTwinEntityConfig> {
    DigitalTwinEntityConfig getByEntityId(String entityId);

    DigitalTwinEntityConfig getByEntityCode(String entityCode);

    void deleteByEntityId(String entityId);
}
