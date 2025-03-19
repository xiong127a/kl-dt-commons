package com.zb.kl.kldtskeleton.mapper;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zb.kl.kldtcommons.entity.LLMConfiguration;

@DS("igniteBuilder")
public interface LLMConfigurationMapper extends BaseMapper<LLMConfiguration> {
    LLMConfiguration getConfigurationByEntityId(String entityId);

    LLMConfiguration getConfigurationByEntityCode(String entityCode);
}
