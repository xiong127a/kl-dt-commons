package com.zb.kl.kldtcommons.types.basictypes;

import com.fasterxml.jackson.core.JsonGenerator;
import com.zb.kl.kldtcommons.types.DataType;
import org.apache.commons.lang3.BooleanUtils;

import java.math.BigDecimal;
import java.math.BigInteger;


public final class BasicBoolean implements IBasicType<BasicBoolean, Boolean>, Cloneable {
    private Boolean _value;

    public BasicBoolean() {
    }

    public BasicBoolean(Boolean value) {
        this.setValue(value);
    }

    @Override
    public Boolean getValue() {
        return this._value;
    }

    @Override
    public void setValue(Boolean value) {
        this._value = value;
    }

    @Override
    public Object getSerializedValue() {
        return this._value;
    }

    @Override
    public String getStringValue() {
        return this._value != null ? this._value.toString() : null;
    }

    @Override
    public int compare(BasicBoolean v1, BasicBoolean v2) {
        return v1.getValue().compareTo(v2.getValue());
    }

    public int compareTo(Object value) {
        return this.getValue().compareTo((Boolean) value);
    }

    @Override
    public DataType getDataType() {
        return DataType.BOOLEAN;
    }

    @Override
    public void setSerializedValue(Boolean var1) {
        this._value = var1;
    }

    public static BasicBoolean convertFromObject(Object data) throws Exception {

        if (data instanceof Boolean) {
            return new BasicBoolean((Boolean) data);
        }
        if (data instanceof Byte) {
            return new BasicBoolean((Byte) data != 0);
        }
        if (data instanceof Short) {
            return new BasicBoolean((Short) data != 0);
        }
        if (data instanceof Integer) {
            return new BasicBoolean((Integer) data != 0);
        }
        if (data instanceof Long) {
            return new BasicBoolean((Long) data != 0L);
        }
        if (data instanceof BigInteger) {
            return new BasicBoolean(!(data).equals(BigInteger.valueOf(0)));
        }
        if (data instanceof BigDecimal) {
            return new BasicBoolean(!(data).equals(BigDecimal.valueOf(0)));
        }
        if (data instanceof Float) {
            return new BasicBoolean((Float) data != 0.0f);
        }
        if (data instanceof Double) {
            return new BasicBoolean((Double) data != 0.0);
        }
        if (data instanceof String) {
            return new BasicBoolean(BooleanUtils.toBooleanObject((String) data));
        }
        DataType.generateConversionException(data, DataType.BOOLEAN);
        return null;
    }

    public BasicBoolean clone() {
        return new BasicBoolean(this._value);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj instanceof BasicBoolean) {
            BasicBoolean that = (BasicBoolean) obj;
            return this._value == null && that._value == null || this._value != null && this._value.equals(that._value);
        }
        return false;
    }

    public int hashCode() {
        if (this._value == null) {
            return 0;
        }
        return this._value.hashCode();
    }

    public void writeToGenerator(JsonGenerator generator) throws Exception {
        generator.writeBoolean(this.getValue());
    }
}

