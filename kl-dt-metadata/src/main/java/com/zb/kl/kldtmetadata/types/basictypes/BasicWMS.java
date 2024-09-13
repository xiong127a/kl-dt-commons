package com.zb.kl.kldtmetadata.types.basictypes;

import com.zb.kl.kldtmetadata.types.DataType;
import org.apache.commons.lang3.StringUtils;

public final class BasicWMS implements IBasicType<BasicWMS, String>, Cloneable {
    private String _value = "";

    public BasicWMS() {
    }

    public BasicWMS(String value) {
        this.setValue(value);
    }

    public static BasicWMS convertFromObject(Object data) {

        if (data instanceof String) {
            return new BasicWMS((String) data);
        }

        return new BasicWMS(data.toString());
    }

    @Override
    public DataType getDataType() {
        return DataType.STRING;
    }

    @Override
    public String getValue() {
        return this._value;
    }

    @Override
    public void setValue(String value) {
        this._value = value;
    }

    @Override
    public String getStringValue() {
        return this._value;
    }

    @Override
    public Object getSerializedValue() {
        return this._value;
    }

    @Override
    public void setSerializedValue(String var1) {
        this._value = var1;
    }

    public int compareTo(Object value) {
        return this.getValue().compareToIgnoreCase((String) value);
    }

    @Override
    public int compare(BasicWMS v1, BasicWMS v2) {
        return v1.getValue().compareToIgnoreCase(v2.getValue());
    }

    public BasicWMS clone() {
        return new BasicWMS(this._value);
    }

    public String toString() {
        return this._value;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj instanceof BasicWMS that) {
            return StringUtils.equals(this._value, that._value);
        }
        return false;
    }

    public int hashCode() {
        if (this._value == null) {
            return 0;
        }
        return this._value.hashCode();
    }

}

