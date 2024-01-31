package com.zb.kl.kldtcommons.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;

/**
 * @author: guo hao
 * @date: 2024/1/24 11:12
 * @description: digital thread instance running type enum
 */
public enum RunningTypeEnum {

    START_PROCESS(0, "启动数字线程"),
    START_CURRENT_TASK_PROCESS(1, "从当前节点启动数字线程"),
    RECOVER_TOLERANCE_FAULT_PROCESS(2, "恢复容错故障数字线程"),
    RECOVER_SUSPENDED_PROCESS(3, "恢复暂停数字线程"),
    START_FAILURE_TASK_PROCESS(4, "从失败节点启动数字线程"),
    COMPLEMENT_DATA(5, "补充数据"),
    SCHEDULER(6, "从定时任务启动数字线程"),
    REPEAT_RUNNING(7, "重跑"),
    PAUSE(8, "暂停"),
    STOP(9, "停止"),
    RECOVER_WAITING_THREAD(10, "恢复等待中的线程"),
    RECOVER_SERIAL_WAIT(11, "恢复串行等待"),
    EXECUTE_TASK(12, "启动实例中的一个任务节点"),
    DYNAMIC_GENERATION(13, "动态生成")
    ;

    @EnumValue
    private final Integer code;

    private final String name;

    RunningTypeEnum(Integer code, String name) {
        this.code = code;
        this.name = name;
    }

    public Integer getCode() {
        return code;
    }

    public String getName() {
        return name;
    }
}
