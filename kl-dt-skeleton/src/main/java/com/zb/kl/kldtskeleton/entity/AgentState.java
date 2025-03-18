package com.zb.kl.kldtskeleton.entity;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @date 2025/3/18 10:57
 * @author chenghuikang
 * @version 1.0
 * @description
 **/

@Getter
@AllArgsConstructor
public enum AgentState {
    IDLE(0, "空闲"),
    RUNNING(1, "运行中"),
    FINISHED(2, "已完成"),
    ERROR(3, "发生错误");

    private final Integer code;
    private final String name;
}

