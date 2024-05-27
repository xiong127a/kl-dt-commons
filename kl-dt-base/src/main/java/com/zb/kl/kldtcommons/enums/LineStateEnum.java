package com.zb.kl.kldtcommons.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;

/**
 * @author: guo hao
 * @date: 2024/1/10 16:33
 * @description: line state enum
 */
public enum LineStateEnum {

    OFF_LINE(0, "下线/撤销"),
    ON_LINE(1, "上线/发布"),
    ;

    @EnumValue
    private final Integer code;

    private final String name;

    LineStateEnum(Integer code, String name) {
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
