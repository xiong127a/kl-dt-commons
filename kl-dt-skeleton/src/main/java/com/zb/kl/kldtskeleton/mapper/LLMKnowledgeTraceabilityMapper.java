package com.zb.kl.kldtskeleton.mapper;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zb.kl.kldtcommons.entity.LLMKnowledgeTraceability;

@DS("igniteBuilder")
public interface LLMKnowledgeTraceabilityMapper extends BaseMapper<LLMKnowledgeTraceability> {
}
