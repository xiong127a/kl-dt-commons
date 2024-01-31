package com.zb.kl.kldtcommons.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;

/**
 * @author: guo hao
 * @date: 2024/1/11 14:57
 * @description: timeout flag enum
 */
public enum TimeoutFlagEnum {

    CLOSE(0, "关闭"),
    OPEN(1, "打开"),
    ;

    @EnumValue
    private final Integer code;

    private final String name;

    TimeoutFlagEnum(Integer code, String name) {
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
