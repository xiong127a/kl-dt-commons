package com.zb.kl.kldtcommons.types.basictypes;

import com.fasterxml.jackson.core.JsonGenerator;
import com.zb.kl.kldtcommons.types.DataType;

import java.math.BigDecimal;
import java.math.BigInteger;

public final class BasicInteger implements IBasicType<BasicInteger, Integer>, Cloneable {

    private Integer _value;

    public BasicInteger() {
    }

    public BasicInteger(Byte value) {
        this((Number) value);
    }

    /**
     * @deprecated deprecated.
     */
    @Deprecated
    public BasicInteger(Short value) {
        this((Number) value);
    }

    public BasicInteger(Integer value) {
        this((Number) value);
    }

    /**
     * @deprecated deprecated.
     */
    @Deprecated
    public BasicInteger(Long value) {
        this((Number) value);
    }

    /**
     * @deprecated deprecated.
     */
    @Deprecated
    public BasicInteger(Double value) {
        this((Number) value);
    }

    public BasicInteger(Number value) {
        if (value == null) {
            this.setValue(null);
        } else {
            this.setValue(value.intValue());
        }
    }

    @Override
    public DataType getDataType() {
        return DataType.INT;
    }

    @Override
    public void setSerializedValue(Integer var1) {
        this._value = var1;
    }

    @Override
    public Integer getValue() {
        return this._value;
    }

    @Override
    public void setValue(Integer value) {
        this._value = value;
    }

    @Override
    public Object getSerializedValue() {
        return this._value;
    }

    public int compareTo(Object value) {
        return this.getValue().compareTo((Integer) value);
    }

    @Override
    public int compare(BasicInteger v1, BasicInteger v2) {
        return v1.getValue().compareTo(v2.getValue());
    }

    public static BasicInteger convertFromObject(Object data) throws Exception {

        if (data instanceof Boolean) {
            return new BasicInteger((Boolean) data ? 1 : 0);
        }
        if (data instanceof Byte) {
            return new BasicInteger((Byte) data);
        }
        if (data instanceof Short) {
            return new BasicInteger((Short) data);
        }
        if (data instanceof Integer) {
            return new BasicInteger(((Integer) data));
        }
        if (data instanceof Long) {
            Long tdata = (Long) data;
            if (tdata > Integer.MAX_VALUE || tdata < Integer.MIN_VALUE) {
                throw new Exception("The value specified was out of range of the possible range of valid Integer property values");
            }
            return new BasicInteger(tdata.intValue());
        }
        if (data instanceof Float) {
            Float tdata = (Float) data;
            if (tdata > Integer.MAX_VALUE || tdata < Integer.MIN_VALUE) {
                throw new Exception("The value specified was out of range of the possible range of valid Integer property values");
            }
            return new BasicInteger(tdata.intValue());
        }
        if (data instanceof Double) {
            Double tdata = (Double) data;
            if (tdata > Integer.MAX_VALUE || tdata < Integer.MIN_VALUE) {
                throw new Exception("The value specified was out of range of the possible range of valid Integer property values");
            }
            return new BasicInteger(tdata.intValue());
        }
        if (data instanceof BigInteger) {
            BigInteger tdata = (BigInteger) data;
            return new BasicInteger(tdata.intValueExact());
        }
        if (data instanceof BigDecimal) {
            BigDecimal tdata = (BigDecimal) data;
            return new BasicInteger(tdata.intValueExact());
        }
        if (data instanceof Number) {
            return new BasicInteger(((Number) data).intValue());
        }
        if (data instanceof String) {
            if (data.equals("")) {
                return new BasicInteger(0);
            }

            double tdata = Double.parseDouble((String) data);
            if (tdata > Integer.MAX_VALUE || tdata < Integer.MIN_VALUE) {
                throw new Exception("The value specified was out of range of the possible range of valid Integer property values");
            }
            return new BasicInteger((int) tdata);
        }
        DataType.generateConversionException(data, DataType.INT);
        return null;
    }

    public BasicInteger clone() {
        return new BasicInteger(this._value);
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
        if (obj instanceof BasicInteger) {
            BasicInteger that = (BasicInteger) obj;
            return this._value == null && that._value == null || this._value != null && this._value.equals(that._value);
        }
        return false;
    }

    public int hashCode() {
        if (this._value == null) {
            return Integer.MIN_VALUE;
        }
        return this._value.hashCode();
    }

    public void writeToGenerator(JsonGenerator generator) throws Exception {
        generator.writeNumber(this.getValue());
    }
}

