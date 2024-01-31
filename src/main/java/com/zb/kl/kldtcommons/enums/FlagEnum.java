package com.zb.kl.kldtcommons.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;

/**
 * @author: guo hao
 * @date: 2024/1/10 16:22
 * @description: flag enum
 */
public enum FlagEnum {

    NO(0, "No"),
    YES(1, "Yes")
    ;

    @EnumValue
    private final Integer code;

    private final String name;

    FlagEnum(Integer code, String name) {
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
