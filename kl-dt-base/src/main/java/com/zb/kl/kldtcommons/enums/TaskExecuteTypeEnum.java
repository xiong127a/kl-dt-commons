package com.zb.kl.kldtcommons.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;

/**
 * @author: guo hao
 * @date: 2024/1/11 14:35
 * @description: task execute type enum
 */
public enum TaskExecuteTypeEnum {

    BATCH(0, "批量"),
    STREAM(1, "流"),
    ;

    @EnumValue
    private final Integer code;

    private final String name;

    TaskExecuteTypeEnum(Integer code, String name) {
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
