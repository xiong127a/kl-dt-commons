package com.zb.kl.kldtcommons.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;

/**
 * @author: guo hao
 * @date: 2024/1/18 14:32
 * @description: running state enum
 */
public enum RunningStateEnum {

    OFFLINE(0, "下线"),
    RUNNING(1, "运行中"),
    SUCCESS(2, "成功"),
    FAILURE(3, "失败")
    ;

    @EnumValue
    private final Integer code;

    private final String name;

    RunningStateEnum(Integer code, String name) {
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
