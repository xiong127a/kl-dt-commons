package com.zb.kl.kldtcommons.enums;

/**
 * @date 2025/6/5 14:34
 * @author chenghuikang
 * @version 1.0
 * @description
 **/

public enum ToolTypeEnum {
    DT("自定义的js服务"),
    MCP("外部接入MCP的服务"),
    MAGIC_AGENT("MagicAgent录制的服务"),
    INTERNAL("内置工具，例如terminate、browserUse、FileSaver等"),
    OTHER_DT("其他本体的js服务");

    private String desc;

    ToolTypeEnum(String desc) {

    }
}
