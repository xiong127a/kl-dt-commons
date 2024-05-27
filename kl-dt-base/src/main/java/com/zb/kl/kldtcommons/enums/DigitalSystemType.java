package com.zb.kl.kldtcommons.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;

/**
 * @author: guo hao
 * @date: 2024/2/22 16:39
 * @description: digital system type
 */
public enum DigitalSystemType {

    /**
     * digital system type
     * 0: datasource eg: mysql、oracle...
     * 1: data com.zb.kl.kldtcommons.service eg: noah...
     * 2: data share eg: kafka、redis...
     */
    DATA_SOURCE(0, "datasource"),
    DATA_SERVICE(1, "data com.zb.kl.kldtcommons.service"),
    DATA_SHARE(2, "data share"),

    ;

    @EnumValue
    private final Integer code;

    private final String name;

    DigitalSystemType(Integer code, String name) {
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
