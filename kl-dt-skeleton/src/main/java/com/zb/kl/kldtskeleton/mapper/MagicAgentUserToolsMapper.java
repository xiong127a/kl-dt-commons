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

    /*@Select("SELECT * FROM BUILDER.MAGIC_AGENT_USER_TOOLS WHERE TOOL_CODE IN (${toolCodes}) AND USER_ID = #{userId}")
    List<MagicAgentUserTools> selectByToolCodesAndUserId(@Param("toolCodes") String toolCodes, @Param("userId") String userId);*/

    List<MagicAgentUserTools> selectByToolCodesAndUserId(@Param("toolCodes") List<String> toolCodes, @Param("userId") String userId);

}