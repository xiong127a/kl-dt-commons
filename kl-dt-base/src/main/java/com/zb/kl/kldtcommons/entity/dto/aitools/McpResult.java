package com.zb.kl.kldtcommons.entity.dto.aitools;

import com.fasterxml.jackson.core.JsonProcessingException;
import io.modelcontextprotocol.spec.McpSchema;

/**
 * @date 2025/6/5 19:24
 * @author chenghuikang
 * @version 1.0
 * @description
 **/
public class McpResult extends ToolResult<McpSchema.CallToolResult> {

    @Override
    public String formatResult() {
        if (error != null && !error.isEmpty()) {
            return "Error: " + error;
        }
        try {
            return objectMapper.writeValueAsString(output);
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
    }
}
