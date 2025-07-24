package com.zb.kl.kldtcommons.enums;

import lombok.Getter;

/**
 * @date 2025/6/5 14:34
 * @author chenghuikang
 * @version 1.0
 * @description
 **/

@Getter
public enum ToolTypeEnum {
    DT("自定义的js服务","本体"),
    MCP("外部接入MCP的服务","MCP"),
    MAGIC_AGENT("MagicAgent录制的服务","MagicAgent"),
    INTERNAL("内置工具，例如terminate、browserUse、FileSaver等","内置"),
    OTHER_DT("其他本体的js服务","外部本体"),

    PLAN_EXECUTE_SERVICE("planExecuteAgent的服务，执行时需要打印软件名","planExecuteAgent的服务");

    private final String desc;
    private final String type;

    ToolTypeEnum(String desc,String type) {
        this.desc = desc;
        this.type = type;
    }
}
