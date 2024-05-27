package com.zb.kl.kldtcommons.types.basictypes;

import com.fasterxml.jackson.core.JsonGenerator;
import com.zb.kl.kldtcommons.types.DataType;

import java.math.BigDecimal;
import java.math.BigInteger;

public final class BasicByte implements IBasicType<BasicByte, Short>, Cloneable {

    private Short value;

    public BasicByte() {
    }

    public BasicByte(Short value) {
        this((Number) value);
    }

    private BasicByte(Number value) {
        if (value == null) {
            this.setValue(null);
        } else {
            this.setValue(value.shortValue());
        }
    }

    private static BasicByte fromShort(Short value) throws Exception {
        short BYTE_MIN_VALUE = 0;
        short BYTE_MAX_VALUE = 255;

        if (value > BYTE_MAX_VALUE || value < BYTE_MIN_VALUE) {
            throw new Exception("The value specified was out of range of the possible range of valid Integer property values");
        }

        return new BasicByte(value);
    }

    @Override
    public DataType getDataType() {
        return DataType.BYTE;
    }

    @Override
    public void setSerializedValue(Short var1) {
        this.value = var1;
    }

    @Override
    public Short getValue() {
        return this.value;
    }

    @Override
    public void setValue(Short value) {
        this.value = value;
    }

    @Override
    public Object getSerializedValue() {
        return this.value;
    }

    public int compareTo(Object value) {
        return this.getValue().compareTo((Short) value);
    }

    @Override
    public int compare(BasicByte v1, BasicByte v2) {
        return v1.getValue().compareTo(v2.getValue());
    }

    public static BasicByte convertFromObject(Object data) throws Exception {

        if (data instanceof Boolean) {
            return new BasicByte((short) ((Boolean) data ? 1 : 0));
        }

        if (data instanceof Byte) {
            return fromShort(((Byte) data).shortValue());
        }

        if (data instanceof Short) {
            return fromShort((Short) data);
        }

        if (data instanceof Long) {
            return fromShort(((Long) data).shortValue());
        }

        if (data instanceof Float) {
            return fromShort(((Float) data).shortValue());
        }

        if (data instanceof Double) {
            return fromShort(((Double) data).shortValue());
        }

        if (data instanceof BigInteger) {
            return fromShort(((BigInteger) data).shortValueExact());
        }

        if (data instanceof BigDecimal) {
            return fromShort(((BigDecimal) data).shortValueExact());
        }

        if (data instanceof Number) {
            return fromShort(((Number) data).shortValue());
        }

        if (data instanceof String) {
            if (data.equals("")) {
                return new BasicByte((short) 0);
            }

            double tdata = Double.parseDouble((String) data);
            return fromShort((short) tdata);
        }

        DataType.generateConversionException(data, DataType.BYTE);
        return null;
    }

    public BasicByte clone() {
        return new BasicByte(this.value);
    }

    @Override
    public String getStringValue() {
        return this.value != null ? this.value.toString() : null;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj instanceof BasicByte) {
            BasicByte that = (BasicByte) obj;
            return this.value == null && that.value == null || this.value != null && this.value.equals(that.value);
        }
        return false;
    }

    public int hashCode() {
        if (this.value == null) {
            return Short.MIN_VALUE;
        }
        return this.value.hashCode();
    }

    public void writeToGenerator(JsonGenerator generator) throws Exception {
        generator.writeNumber(this.getValue());
    }
}

