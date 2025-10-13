package com.zb.kl.kldtskeleton.mapper;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zb.kl.kldtcommons.entity.LLMChat;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@DS("igniteBuilder")
public interface LLMChatMapper extends BaseMapper<LLMChat> {

    LLMChat getLLMChatByUserAndSessionId(@Param("userId") String userId, @Param("sessionId") String sessionId);

    List<LLMChat> getLLMChatList(@Param("userId")String userId, @Param("entityCode")String entityCode, @Param("pageNo")Long pageNo, @Param("pageSize")Long pageSize);

    Long countPageByUserId(@Param("userId")String userId, @Param("entityCode")String entityCode);
}
