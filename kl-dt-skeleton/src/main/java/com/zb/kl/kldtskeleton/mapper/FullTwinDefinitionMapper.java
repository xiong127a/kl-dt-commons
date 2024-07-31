package com.zb.kl.kldtskeleton.mapper;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.zb.kl.kldtskeleton.entity.FullTwinDefinition;
import org.apache.ibatis.annotations.Param;

/**
 * @date 2024/7/31 10:19
 * @author chenghuikang
 * @version 1.0
 * @description
 **/
@DS("igniteBuilder")
public interface FullTwinDefinitionMapper {
    void save(FullTwinDefinition definition);

    void removeByTwinIdAndType(@Param("twinId") String twinId, @Param("type") Integer type);

    void update(FullTwinDefinition definition);

    FullTwinDefinition selectById(String id);

    FullTwinDefinition selectByTwinIdAndType(@Param("twinId") String twinId, @Param("type") Integer type);
}
