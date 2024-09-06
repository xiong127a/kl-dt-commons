package com.zb.kl.kldtcommons.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @date 2024/2/29 16:09
 * @author chenghuikang
 * @version 1.0
 * @description
 **/


@AllArgsConstructor
@Getter
public enum DigitalTwinStatus {
    /**
     * 孪生体状态
     */
    INITIALIZE_ENTITY(1, "Initialize(Entity)", "初始化Entity,用于初始化孪生体初始化所需的一切"),
    INITIALIZE_DIGITAL(2, "Initialize(Digital)", "初始化Digital,其主要功能用于构造Digital的initial状态"),
    START(3, "Start", "Start状态,可以提供服务"),
    DISABLE(4, "Disable", "不可用状态"),
    STOP(5, "Stop", "Digital已经收到stop请求。所有的后端处理进程将被终结");

    private final Integer code;
    private final String status;
    private final String description;
}
