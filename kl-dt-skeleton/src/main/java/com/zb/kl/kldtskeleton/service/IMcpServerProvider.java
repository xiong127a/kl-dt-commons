package com.zb.kl.kldtskeleton.service;

import io.modelcontextprotocol.spec.McpSchema;

import java.util.Map;

/**
 * @date 2025/5/15 11:13
 * @author chenghuikang
 * @version 1.0
 * @description
 **/
public interface IMcpServerProvider {

    default McpSchema.ListToolsResult listTools(String entityCode, String userId) {
        return null;
    }

    default McpSchema.CallToolResult executeTool(String entityCode, String toolCode, Map<String, Object> params
//            ,String mcpCode
    ) throws Exception {
        return null;
    }
}
