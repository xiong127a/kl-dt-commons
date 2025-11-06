package com.zb.kl.kldtskeleton.mapper;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zb.kl.kldtcommons.entity.KnowledgeGraphEntityRelation;

/**
 * @date 2024/3/5 17:55
 * @author chenghuikang
 * @version 1.0
 * @description 孪生体实体持久化接口
 **/

@DS("igniteBuilder")
public interface KnowledgeGraphEntityRelationMapper extends BaseMapper<KnowledgeGraphEntityRelation> {


}
