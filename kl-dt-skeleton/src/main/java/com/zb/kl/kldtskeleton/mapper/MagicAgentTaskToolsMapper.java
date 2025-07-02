package com.zb.kl.kldtskeleton.mapper;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zb.kl.kldtcommons.entity.MagicAgentTaskTools;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@DS("igniteBuilder")
@Mapper
public interface MagicAgentTaskToolsMapper extends BaseMapper<MagicAgentTaskTools> {

    List<MagicAgentTaskTools> selectByToolCodesAndUserId(@Param("toolCodes") List<String> toolCodes, @Param("userId") String userId);

    /**
     * 根据实体编码和用户ID查询工具列表
     *
     * @param entityCode 实体编码
     * @param userId     用户ID
     * @return 工具列表
     */
    List<MagicAgentTaskTools> selectByEntityCodeAndUserId(@Param("entityCode") String entityCode, @Param("userId") String userId);

    void deleteByIds(@Param("idList") List<String> idList);

    // 新增方法
    void updateByToolCode(MagicAgentTaskTools vo);

    List<String> getFunctionIdList(String entityCode);

    List<String> getFunctionParamIdList(String entityCode);
}