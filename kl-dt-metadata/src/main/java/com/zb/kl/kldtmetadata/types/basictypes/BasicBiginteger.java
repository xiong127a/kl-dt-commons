package com.zb.kl.kldtmetadata.types.basictypes;

import com.zb.kl.kldtmetadata.types.DataType;

import java.math.BigDecimal;
import java.math.BigInteger;

public final class BasicBiginteger implements IBasicType<BasicBiginteger, BigInteger>, Cloneable {

    private BigInteger _value;

    public BasicBiginteger() {
    }

    public BasicBiginteger(String value) {
        this._value = new BigInteger(value);
    }

    public BasicBiginteger(BigInteger value) {
        this._value = value;
    }

    public BasicBiginteger(Number value) {
        if (value == null) {
            this.setValue(null);
        } else {
            this.setValue(BigInteger.valueOf(value.longValue()));
        }
    }

    public static BasicBiginteger convertFromObject(Object data) throws Exception {

        if (data instanceof Boolean) {
            return new BasicBiginteger((Boolean) data ? 1L : 0L);
        }
        if (data instanceof Byte) {
            return new BasicBiginteger(((Byte) data).longValue());
        }
        if (data instanceof Short) {
            return new BasicBiginteger(((Short) data).longValue());
        }
        if (data instanceof Integer) {
            return new BasicBiginteger(((Integer) data).longValue());
        }
        if (data instanceof Long) {
            return new BasicBiginteger((Long) data);
        }
        if (data instanceof Float) {
            return new BasicBiginteger(BigDecimal.valueOf(((Float) data)).toBigInteger());
        }
        if (data instanceof Double) {
            return new BasicBiginteger(BigDecimal.valueOf(((Double) data)).toBigInteger());
        }
        if (data instanceof BigInteger tdata) {
            return new BasicBiginteger(tdata);
        }
        if (data instanceof BigDecimal tdata) {
            return new BasicBiginteger(tdata.toBigInteger());
        }
        if (data instanceof String) {
            if (data.equals("")) {
                return new BasicBiginteger(0L);
            }

            return new BasicBiginteger(extractNumber((String) data));
        }
        DataType.generateConversionException(data, DataType.BIGINTEGER);
        return null;
    }

    private static String extractNumber(String value) {
        if (value == null || value.length() == 0) {
            return "";
        }

        int len = value.length();
        int offset = 0, endOffset = 0;
        char firstChar = value.charAt(0);
        if (firstChar == '+' || firstChar == '-') {
            offset = endOffset = 1;
        }

        boolean dotFound = false;
        while (offset < len) {
            char curChar = value.charAt(offset);
            if (curChar >= '0' && curChar <= '9') {
                offset++;

                if (!dotFound) {
                    endOffset = offset;
                }
            } else if (curChar == '.') {
                if (dotFound) {
                    throw new NumberFormatException(String.valueOf(curChar));
                }

                dotFound = true;
                offset++;
            } else {
                throw new NumberFormatException(String.valueOf(curChar));
            }
        }

        return value.substring(0, endOffset);
    }

    @Override
    public DataType getDataType() {
        return DataType.BIGINTEGER;
    }

    @Override
    public BigInteger getValue() {
        return this._value;
    }

    @Override
    public void setValue(BigInteger value) {
        this._value = value;
    }

    @Override
    public Object getSerializedValue() {
        return this._value == null ? null : this._value.toString();
    }

    @Override
    public void setSerializedValue(BigInteger var1) {
        this._value = var1;
    }

    public int compareTo(Object value) {
        return this.getValue().compareTo((BigInteger) value);
    }

    @Override
    public int compare(BasicBiginteger v1, BasicBiginteger v2) {
        return v1.getValue().compareTo(v2.getValue());
    }

    public BasicBiginteger clone() {
        return new BasicBiginteger(this._value);
    }

    @Override
    public String getStringValue() {
        return this._value != null ? this._value.toString() : null;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof BasicBiginteger that)) {
            return false;
        }
        return this._value == null && that._value == null || this._value != null && this._value.equals(that._value);
    }

    public int hashCode() {
        if (this._value == null) {
            return 0;
        }

        return this._value.hashCode();
    }

}

