package com.zb.kl.kldtmetadata.types.basictypes;

import com.zb.kl.kldtmetadata.types.DataType;
import org.apache.commons.lang3.StringUtils;

public final class BasicAVI implements IBasicType<BasicAVI, String>, Cloneable {
    private String _value = "";

    public BasicAVI() {
    }

    public BasicAVI(String value) {
        this.setValue(value);
    }

    public static BasicAVI convertFromObject(Object data) {

        if (data instanceof String) {
            return new BasicAVI((String) data);
        }

        return new BasicAVI(data.toString());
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
    public int compare(BasicAVI v1, BasicAVI v2) {
        return v1.getValue().compareToIgnoreCase(v2.getValue());
    }

    public BasicAVI clone() {
        return new BasicAVI(this._value);
    }

    public String toString() {
        return this._value;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj instanceof BasicAVI that) {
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

