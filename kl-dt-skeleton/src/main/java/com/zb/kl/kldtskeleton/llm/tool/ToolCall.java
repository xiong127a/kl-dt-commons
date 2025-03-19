package com.zb.kl.kldtskeleton.llm.tool;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import lombok.experimental.FieldDefaults;

/**
 * @Author: wyt
 * @CreateTime: 2025-03-17  14:27
 * @Description: 工具调用
 */
@Getter
@Setter
@Accessors(chain = true)
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ToolCall {
    String id;
    String type = "function";
    Function function;
}
