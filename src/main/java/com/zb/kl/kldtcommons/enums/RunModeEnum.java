package com.zb.kl.kldtcommons.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;

/**
 * @author: guo hao
 * @date: 2024/1/30 17:02
 * @description: complement data run mode
 */
public enum RunModeEnum {

    /**
     * 0 serial run
     * 1 parallel run
     * */
    RUN_MODE_SERIAL(0, "串行运行"),
    RUN_MODE_PARALLEL(1, "并行运行");
    ;

    @EnumValue
    private final Integer code;

    private final String name;

    RunModeEnum(Integer code, String name) {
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
