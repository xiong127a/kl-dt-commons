package com.zb.kl.kldtcommons.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;

/**
 * @author: guo hao
 * @date: 2024/1/24 14:21
 * @description: digital thread failure strategy
 */
public enum FailureStrategyEnum {

    END(0, "结束 即当某些任务节点失败后 流程结束"),
    CONTINUE(1, "继续 即当某些任务节点失败后 流程继续")
    ;

    @EnumValue
    private final Integer code;

    private final String name;

    FailureStrategyEnum(Integer code, String name) {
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
