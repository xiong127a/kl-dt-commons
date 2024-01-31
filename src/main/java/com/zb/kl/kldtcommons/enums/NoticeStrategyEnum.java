package com.zb.kl.kldtcommons.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;

/**
 * @author: guo hao
 * @date: 2024/1/24 14:26
 * @description: strategy of digital-thread-instance finish
 */
public enum NoticeStrategyEnum {

    NONE(0, "都不发"),
    SUCCESS(1, "成功发"),
    FAILURE(2, "失败发"),
    ALL(3, "成功或失败都发"),
    GLOBAL(4, "发送全局事件")
    ;

    @EnumValue
    private final Integer code;

    private final String name;

    NoticeStrategyEnum(Integer code, String name) {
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
