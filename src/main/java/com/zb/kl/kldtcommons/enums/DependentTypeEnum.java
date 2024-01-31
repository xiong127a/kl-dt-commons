package com.zb.kl.kldtcommons.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;

/**
 * @author: guo hao
 * @date: 2024/1/24 14:45
 * @description: task dependent type
 */
public enum DependentTypeEnum {

    TASK_ONLY(0, "只运行当前任务"),
    TASK_PRE(1, "运行当前任务及其前驱任务"),
    TASK_POST(2, "运行前后所有任务及依赖任务")
    ;

    @EnumValue
    private final Integer code;

    private final String name;

    DependentTypeEnum(Integer code, String name) {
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
