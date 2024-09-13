package com.zb.kl.kldtmetadata.types.basictypes;

import com.zb.kl.kldtmetadata.types.DataType;
import org.apache.commons.lang3.StringUtils;

public final class BasicJPG implements IBasicType<BasicJPG, String>, Cloneable {
    private String _value = "";

    public BasicJPG() {
    }

    public BasicJPG(String value) {
        this.setValue(value);
    }

    public static BasicJPG convertFromObject(Object data) {

        if (data instanceof String) {
            return new BasicJPG((String) data);
        }

        return new BasicJPG(data.toString());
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
    public int compare(BasicJPG v1, BasicJPG v2) {
        return v1.getValue().compareToIgnoreCase(v2.getValue());
    }

    public BasicJPG clone() {
        return new BasicJPG(this._value);
    }

    public String toString() {
        return this._value;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj instanceof BasicJPG that) {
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

