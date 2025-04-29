package com.zb.kl.kldtskeleton.service;

/**
 * @date 2025/4/28 17:15
 * @author chenghuikang
 * @version 1.0
 * @description
 **/
public interface IReActAbleAgent extends ICallToolAbleAgent{
    String next_step_prompt = "";

    int max_steps = 1; //默认1
    int current_step = 0; //默认0
    int duplicate_threshold = 2;

    boolean think();

    String act();

    String step(); //依次调用 think() 和 act()

    void handle_stuck_state();

    boolean is_stuck(); //判断是否答不上来


}
