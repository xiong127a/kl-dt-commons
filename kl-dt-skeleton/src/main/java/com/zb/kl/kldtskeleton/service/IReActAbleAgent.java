package com.zb.kl.kldtskeleton.service;

import com.zb.kl.kldtskeleton.llm.Message;
import com.zb.kl.kldtskeleton.llm.tool.QASingle;
import reactor.core.publisher.Sinks;

import java.util.List;
import java.util.Map;

/**
 * @date 2025/4/28 17:15
 * @author chenghuikang
 * @version 1.0
 * @description
 **/
public interface IReActAbleAgent extends ICallToolAbleAgent {
    String next_step_prompt = "";

    int max_steps = 1; //默认1
    int current_step = 0; //默认0
    int duplicate_threshold = 2;

    boolean think(List<QASingle> copyQASingles, String llmCode, Message sysMessage, List<Map<String, Object>> funcList,
                  QASingle qaSingle, Sinks.Many<String> eventSink);

    boolean act(QASingle qaSingle, Sinks.Many<String> eventSink) throws Exception;

    ; //依次调用 think() 和 act()

//    void handle_stuck_state();

    boolean isStuck(QASingle qaSingle); //判断是否答不上来


}
