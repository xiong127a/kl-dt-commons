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

    /**
     * 根据实体编码和用户ID查询工具列表
     *
     * @param entityCode 实体编码
     * @param userId     用户ID
     * @return 工具列表
     */
    List<MagicAgentUserTools> selectByEntityCodeAndUserId(@Param("entityCode") String entityCode, @Param("userId") String userId);

    void deleteByToolCodes(@Param("toolCodes") List<String> toolCodes);

    // 新增方法
    void updateByToolCode(MagicAgentUserTools vo);
}