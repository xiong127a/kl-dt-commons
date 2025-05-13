package com.zb.kl.kldtskeleton.mapper;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zb.kl.kldtcommons.entity.MagicAgentUserTools;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@DS("igniteBuilder")
@Mapper
public interface MagicAgentUserToolsMapper extends BaseMapper<MagicAgentUserTools> {

    List<MagicAgentUserTools> selectByToolCodesAndUserId(@Param("toolCodes") List<String> toolCodes, @Param("userId") String userId);

    void deleteByToolCodes(@Param("toolCodes") List<String> toolCodes);

    // 新增方法
    void updateByToolCode(MagicAgentUserTools vo);
}