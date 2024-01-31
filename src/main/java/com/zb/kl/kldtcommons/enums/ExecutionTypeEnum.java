package com.zb.kl.kldtcommons.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;

/**
 * @author: guo hao
 * @date: 2024/1/10 16:26
 * @description: execution type enum
 */
public enum ExecutionTypeEnum {

    PARALLEL(0, "并行"),
    SERIAL_WAIT(1, "串行等待"),
    SERIAL_DISCARD(2, "串行抛弃"),
    SERIAL_PRIORITY(3, "串行优先")
    ;

    @EnumValue
    private final Integer code;

    private final String name;

    ExecutionTypeEnum(Integer code, String name) {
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
