package com.zb.kl.kldtmetadata.types.basictypes;

import com.zb.kl.kldtmetadata.types.DataType;

import java.util.Map;

/**
 * @date 2025/5/16 14:24
 * @author chenghuikang
 * @version 1.0
 * @description
 **/
public class BasicMap implements IBasicType<BasicMap, Map<String,Object>>, Cloneable {

    private Map<String,Object> value;

    public BasicMap(Object value) {
        this.value = (Map<String,Object>) value;
    }

    public static BasicMap convertFromObject(Object value) throws Exception {
        return new BasicMap(value);
    }

    @Override
    public IBasicType<BasicMap, Map<String,Object>> clone() {
        try {
            BasicMap cloned = (BasicMap) super.clone();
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
    public void setSerializedValue(Map<String,Object> var1) {
        this.value = var1;
    }

    @Override
    public String getStringValue() {
        return null;
    }

    @Override
    public Map<String,Object> getValue() {
        return value;
    }

    @Override
    public void setValue(Map<String,Object> var1) {
        this.value = var1;
    }

    @Override
    public DataType getDataType() {
        return DataType.MAP;
    }

    @Override
    public int compareTo(Object value) {
        return this.getValue().toString().compareTo(value.toString());
    }

    @Override
    public int compare(BasicMap o1, BasicMap o2) {
        return o1.value.toString().compareTo(o2.value.toString());
    }
}
