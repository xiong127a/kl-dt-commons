package com.zb.kl.kldtcommons.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;

/**
 * @author: guo hao
 * @date: 2024/1/24 10:44
 * @description: digital-thread instance execution state
 */
public enum ExecutionStateEnum {

    SUBMITTED_SUCCESS(0, "提交成功"),
    RUNNING_EXECUTION(1, "运行中"),
    READY_PAUSE(2, "准备暂停"),
    PAUSE(3, "暂停"),
    READY_STOP(4, "准备停止"),
    STOP(5, "停止"),
    FAILURE(6, "失败"),
    SUCCESS(7, "成功"),
    DELAY_EXECUTION(12, "延迟执行"),
    SERIAL_WAIT(14, "串行等待"),
    READY_BLOCK(15, "准备锁定"),
    BLOCK(16, "锁定"),
    WAIT_TO_RUN(17, "等待运行")
    ;

    @EnumValue
    private final Integer code;

    private final String name;

    ExecutionStateEnum(Integer code, String name) {
        this.code = code;
        this.name = name;
    }

    public Integer getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

    public boolean isPause() {
        return this == PAUSE;
    }

    public boolean isStop() {
        return this == STOP;
    }

    public boolean isFailure() {
        return this == FAILURE;
    }

    public boolean isSuccess() {
        return this == SUCCESS;
    }

    public boolean isBlock() {
        return this == BLOCK;
    }

    public boolean isFinished() {
        return isPause() || isStop() || isFailure() || isSuccess() || isBlock();
    }
}
