package com.zb.kl.kldtmetadata.types.basictypes;

import com.zb.kl.kldtmetadata.types.DataType;
import io.modelcontextprotocol.spec.McpSchema;

/**
 * @date 2025/5/16 14:24
 * @author chenghuikang
 * @version 1.0
 * @description
 **/
public class BasicListToosResult implements IBasicType<BasicListToosResult, McpSchema.ListToolsResult>, Cloneable {

    private McpSchema.ListToolsResult value;

    public BasicListToosResult(Object value) {
        this.value = (McpSchema.ListToolsResult) value;
    }

    public static BasicListToosResult convertFromObject(Object value) throws Exception {
        return new BasicListToosResult(value);
    }

    @Override
    public IBasicType<BasicListToosResult, McpSchema.ListToolsResult> clone() {
        try {
            BasicListToosResult cloned = (BasicListToosResult) super.clone();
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
    public void setSerializedValue(McpSchema.ListToolsResult var1) {
        this.value = var1;
    }

    @Override
    public String getStringValue() {
        return null;
    }

    @Override
    public McpSchema.ListToolsResult getValue() {
        return value;
    }

    @Override
    public void setValue(McpSchema.ListToolsResult var1) {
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
    public int compare(BasicListToosResult o1, BasicListToosResult o2) {
        return o1.value.toString().compareTo(o2.value.toString());
    }
}
