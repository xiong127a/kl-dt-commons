package com.zb.kl.kldtcommons.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;

/**
 * @author: guo hao
 * @date: 2024/1/11 14:39
 * @description: priority enum
 */
public enum PriorityEnum {

    HIGHEST(0, "最高级"),
    HIGH(1, "高级"),
    MEDIUM(2, "中级"),
    LOW(3, "低级"),
    LOWEST(4, "最低级"),
    ;

    @EnumValue
    private final Integer code;

    private final String name;

    PriorityEnum(Integer code, String name) {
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
