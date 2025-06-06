package com.zb.kl.kldtmetadata.types.basictypes;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.zb.kl.kldtmetadata.types.DataType;
import io.modelcontextprotocol.spec.McpSchema;

/**
 * @date 2025/5/16 14:24
 * @author chenghuikang
 * @version 1.0
 * @description
 **/
public class BasicCallToosResult implements IBasicType<BasicCallToosResult, McpSchema.CallToolResult>, Cloneable {

    private final ObjectMapper objectMapper = new ObjectMapper();
    private McpSchema.CallToolResult value;

    public BasicCallToosResult(Object value) {
        this.value = (McpSchema.CallToolResult) value;
    }

    public static BasicCallToosResult convertFromObject(Object value) throws Exception {
        return new BasicCallToosResult(value);
    }

    @Override
    public IBasicType<BasicCallToosResult, McpSchema.CallToolResult> clone() {
        try {
            BasicCallToosResult cloned = (BasicCallToosResult) super.clone();
            cloned.value = this.value;
            return cloned;
        } catch (CloneNotSupportedException e) {
            throw new RuntimeException("Clone not supported", e);
        }
    }

    @Override
    public Object getSerializedValue() throws Exception {
        return this.value;
    }

    @Override
    public void setSerializedValue(McpSchema.CallToolResult var1) {
        this.value = var1;
    }

    @Override
    public String getStringValue() {
        try {
            return objectMapper.writeValueAsString(value);
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public McpSchema.CallToolResult getValue() {
        return value;
    }

    @Override
    public void setValue(McpSchema.CallToolResult var1) {
        this.value = var1;
    }

    @Override
    public DataType getDataType() {
        return DataType.LIST_TOOLS_RESULT;
    }

    @Override
    public int compareTo(Object value) {
        return this.getValue().toString().compareTo(value.toString());
    }

    @Override
    public int compare(BasicCallToosResult o1, BasicCallToosResult o2) {
        return o1.value.toString().compareTo(o2.value.toString());
    }
}
