package com.zb.kl.kldtcommons.enums;

import com.zb.kl.kldtcommons.entity.dto.aitools.*;

public enum ToolCodeAndResultTypeEnum {

    MAGIC_AGENT_TOOL("magicAgentTool", MagicAgentToolResult.class),
    MAGIC_AGENT_TOOL_ENHANCED("magicAgentToolEnhanced", MagicAgentToolEnhancedResult.class),
    BROWSER_USE("browserUse", BrowserUseResult.class),
    FILE_SAVER("fileSaver", FileSaverResult.class),
    BAIDU_SEARCH("baiduSearch", BaiduSearchResult.class),
    TERMINATE("terminate", TerminateResult.class);

    private final String toolCode;
    private final Class<?> resultType;

    ToolCodeAndResultTypeEnum(String toolCode, Class<?> resultType) {
        this.toolCode = toolCode;
        this.resultType = resultType;
    }

    public String getToolCode() {
        return toolCode;
    }

    public Class<?> getResultType() {
        return resultType;
    }

    public static ToolCodeAndResultTypeEnum getByToolCode(String toolCode) {
        for (ToolCodeAndResultTypeEnum tool : ToolCodeAndResultTypeEnum.values()) {
            if (tool.getToolCode().equals(toolCode)) {
                return tool;
            }
        }
        throw new IllegalArgumentException("Unknown tool code: " + toolCode);
    }
}
