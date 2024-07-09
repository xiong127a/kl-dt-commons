package com.zb.kl.kldtskeleton.digital_system.enums;

/**
 * @author: guo hao
 * @date: 2024/5/23 17:04
 * @description: integer enum
 */
public enum IntegerEnum {

    /**
     * condition type
     */
    CONDITION_TYPE_1(1, "1: '=' '<' '>' '<=' '>=' '!=' like"),
    CONDITION_TYPE_2(2, "2: 'in' 'not in'"),
    CONDITION_TYPE_3(3, "3: 'between and'"),
    CONDITION_TYPE_4(4, "4: 'is null' 'is not null'"),

    ;

    private final Integer code;

    private final String name;

    IntegerEnum(Integer code, String name) {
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
