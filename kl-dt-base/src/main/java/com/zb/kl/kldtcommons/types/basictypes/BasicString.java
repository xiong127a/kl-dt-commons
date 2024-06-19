package com.zb.kl.kldtcommons.types.basictypes;

import com.zb.kl.kldtcommons.types.DataType;
import org.apache.commons.lang3.StringUtils;

public final class BasicString implements IBasicType<BasicString, String>, Cloneable {
    private String _value = "";

    public BasicString() {
    }

    public BasicString(String value) {
        this.setValue(value);
    }

    @Override
    public DataType getDataType() {
        return DataType.STRING;
    }

    @Override
    public void setSerializedValue(String var1) {
        this._value = var1;
    }

    @Override
    public String getValue() {
        return this._value;
    }

    @Override
    public String getStringValue() {
        return this._value;
    }

    @Override
    public void setValue(String value) {
        this._value = value;
    }

    @Override
    public Object getSerializedValue() {
        return this._value;
    }

    public int compareTo(Object value) {
        return this.getValue().compareToIgnoreCase((String) value);
    }

    @Override
    public int compare(BasicString v1, BasicString v2) {
        return v1.getValue().compareToIgnoreCase(v2.getValue());
    }

    public static BasicString convertFromObject(Object data) {

        if (data instanceof String) {
            return new BasicString((String) data);
        }

        return new BasicString(data.toString());
    }

    public BasicString clone() {
        return new BasicString(this._value);
    }

    public String toString() {
        return this._value;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj instanceof BasicString) {
            BasicString that = (BasicString) obj;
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

