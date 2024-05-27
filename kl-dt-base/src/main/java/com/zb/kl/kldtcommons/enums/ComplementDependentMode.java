package com.zb.kl.kldtcommons.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;

/**
 * @author: guo hao
 * @date: 2024/1/30 16:56
 * @description: task node depend type
 */
public enum ComplementDependentMode {

    /**
     * 0 off mode
     * 1 run complement data with all dependent process
     */
    OFF_MODE(0, "off mode"),
    ALL_DEPENDENT(1, "all dependent"),

    ;

    @EnumValue
    private final Integer code;

    private final String name;

    ComplementDependentMode(Integer code, String name) {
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
