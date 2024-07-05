package com.zb.kl.kldtcommons.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;

/**
 * @author: guo hao
 * @date: 2024/1/11 15:01
 * @description: timeout notify strategy enum
 */
public enum TimeoutNotifyStrategyEnum {

    NONE(-1, "啥也不是"),
    WARN(0, "超时告警"),
    FAILED(1, "超时失败"),
    ;

    @EnumValue
    private final Integer code;

    private final String name;

    TimeoutNotifyStrategyEnum(Integer code, String name) {
        this.code = code;
        this.name = name;
    }

    public static TimeoutNotifyStrategyEnum getEnumByValue(String value) {
        for (TimeoutNotifyStrategyEnum strategyEnum : TimeoutNotifyStrategyEnum.values()) {
            if (strategyEnum.name().equals(value)) {
                return strategyEnum;
            }
        }
        return NONE;
    }

    public Integer getCode() {
        return code;
    }

    public String getName() {
        return name;
    }
}
