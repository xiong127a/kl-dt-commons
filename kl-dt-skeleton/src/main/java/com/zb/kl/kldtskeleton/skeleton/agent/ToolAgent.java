package com.zb.kl.kldtskeleton.skeleton.agent;

import com.zb.kl.kldtmetadata.metadata.annotations.KLConfigurationTable;
import com.zb.kl.kldtmetadata.metadata.annotations.KLConfigurationTables;
import com.zb.kl.kldtmetadata.metadata.annotations.KLDigitalTwin;
import com.zb.kl.kldtmetadata.metadata.annotations.KLFieldDefinition;
import com.zb.kl.kldtmetadata.types.ConfType;
import lombok.AccessLevel;
import lombok.experimental.Accessors;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;

/**
 * 工具智能体
 */
@Slf4j
@Accessors(chain = true)
@FieldDefaults(level = AccessLevel.PRIVATE)
@KLConfigurationTables(definitions = {
        @KLConfigurationTable(code = "toolList", name = "工具", description = "当前智能体可用的工具集合", hidden = false, multiRow = false, order = -1008, type = ConfType.TOOLS, items = {
                @KLFieldDefinition(code = "toolCodeArray", name = "工具编码集合", dataType = "JSON", description = "当前智能体可用的工具编码集合", ordinal = 1, extraInfos = {"confType:AGENT_TOOLS", "isRequired:true"})
        }),
        @KLConfigurationTable(code = "reAct", name = "ReAct配置", description = "ReAct配置", order = -1004, type = ConfType.REACT, items = {
                @KLFieldDefinition(code = "switch", name = "启用开关", dataType = "BOOLEAN", description = "启用开关", ordinal = 2, extraInfos = {"confType:SWITCH", "isRequired:true"}),
                @KLFieldDefinition(code = "maxSteps", name = "反思最大执行次数", dataType = "STRING", description = "反思最大执行次数", ordinal = 2, extraInfos = {"isRequired:true"}),
                @KLFieldDefinition(code = "userPrompt", name = "反思提示词", dataType = "STRING", description = "反思提示词", ordinal = 2, extraInfos = {"isRequired:true"})
        })
})
@KLDigitalTwin(code = "ToolAgent", name = "工具智能体", description = "工具智能体")
public class ToolAgent extends AIAgent {
}