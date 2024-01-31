package com.zb.kl.kldtcommons.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;

/**
 * @author: guo hao
 * @date: 2024/1/30 16:58
 * @description: execution order
 */
public enum ExecutionOrder {

    /**
     * 0 complement data in descending order
     * 1 complement data in ascending order
     */
    DESC_ORDER(0, "降序"),
    ASC_ORDER(1, "升序");
    ;

    @EnumValue
    private final Integer code;

    private final String name;

    ExecutionOrder(Integer code, String name) {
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
