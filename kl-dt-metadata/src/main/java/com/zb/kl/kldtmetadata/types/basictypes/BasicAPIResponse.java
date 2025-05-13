package com.zb.kl.kldtmetadata.types.basictypes;

import com.zb.kl.kldtmetadata.types.DataType;

public class BasicAPIResponse implements IBasicType<BasicAPIResponse, APIResponse>, Cloneable {

    private APIResponse value = null;

    public BasicAPIResponse(Object value) {
        this.value = (APIResponse) value;
    }

    public static BasicAPIResponse convertFromObject(Object value) throws Exception {
        return new BasicAPIResponse(value);
    }

    @Override
    public IBasicType<BasicAPIResponse, APIResponse> clone() {
        try {
            BasicAPIResponse cloned = (BasicAPIResponse) super.clone();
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
    public void setSerializedValue(APIResponse var1) {
        this.value = var1;
    }

    @Override
    public String getStringValue() {
        return null;
    }

    @Override
    public APIResponse getValue() {
        return value;
    }

    @Override
    public void setValue(APIResponse var1) {
        this.value = var1;
    }

    @Override
    public DataType getDataType() {
        return DataType.STREAM;
    }

    @Override
    public int compareTo(Object value) {
        return this.getValue().getData().toString().compareTo(value.toString());
    }

    @Override
    public int compare(BasicAPIResponse o1, BasicAPIResponse o2) {
        return o1.value.getData().toString().compareTo(o2.value.getData().toString());
    }

}
