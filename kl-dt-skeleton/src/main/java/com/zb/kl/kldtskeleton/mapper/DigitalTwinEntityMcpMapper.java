package com.zb.kl.kldtskeleton.mapper;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zb.kl.kldtcommons.entity.DigitalTwinEntityMcp;

@DS("igniteBuilder")
public interface DigitalTwinEntityMcpMapper extends BaseMapper<DigitalTwinEntityMcp> {
    DigitalTwinEntityMcp getByEntityId(String entityId);

    DigitalTwinEntityMcp getByEntityCode(String entityCode);

    void deleteByEntityId(String entityId);
}
