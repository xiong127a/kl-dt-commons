package com.zb.kl.kldtskeleton.mapper;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zb.kl.kldtcommons.entity.ZeebeServiceTaskResult;

@DS("igniteBuilder")
public interface ZeebeServiceTaskResultMapper extends BaseMapper<ZeebeServiceTaskResult> {
}
