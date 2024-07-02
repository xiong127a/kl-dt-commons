package com.zb.kl.kldtcommons.types.basictypes;

import com.fasterxml.jackson.core.JsonGenerator;
import com.zb.kl.kldtcommons.types.DataType;

import java.math.BigDecimal;
import java.math.BigInteger;

public final class BasicLong implements IBasicType<BasicLong, Long>, Cloneable {

    private Long _value;

    public BasicLong() {
    }

    public BasicLong(Long value) {
        this((Number) value);
    }

    public BasicLong(Integer value) {
        this((Number) value);
    }

    public BasicLong(Double value) {
        this((Number) value);
    }

    public BasicLong(Number value) {
        if (value == null) {
            this.setValue(null);
        } else {
            this.setValue(value.longValue());
        }
    }

    @Override
    public DataType getDataType() {
        return DataType.LONG;
    }

    @Override
    public void setSerializedValue(Long var1) {
        this._value = var1;
    }

    @Override
    public Long getValue() {
        return this._value;
    }

    @Override
    public void setValue(Long value) {
        this._value = value;
    }

    @Override
    public Object getSerializedValue() {
        return this._value;
    }

    public int compareTo(Object value) {
        return this.getValue().compareTo((Long) value);
    }

    @Override
    public int compare(BasicLong v1, BasicLong v2) {
        return v1.getValue().compareTo(v2.getValue());
    }

    public static BasicLong convertFromObject(Object data) throws Exception {

        if (data instanceof Boolean) {
            return new BasicLong((Boolean) data ? 1L : 0L);
        }
        if (data instanceof Byte) {
            return new BasicLong(((Byte) data).longValue());
        }
        if (data instanceof Short) {
            return new BasicLong(((Short) data).longValue());
        }
        if (data instanceof Integer) {
            return new BasicLong(((Integer) data).longValue());
        }
        if (data instanceof Long) {
            return new BasicLong((Long) data);
        }
        if (data instanceof Float) {
            Float tdata = (Float) data;
            if (tdata > Long.MAX_VALUE || tdata < Long.MIN_VALUE) {
                throw new Exception("The value specified was out of range of the possible range of valid Long property values");
            }
            return new BasicLong(tdata.longValue());
        }
        if (data instanceof Double) {
            Double tdata = (Double) data;
            if (tdata > Long.MAX_VALUE || tdata < Long.MIN_VALUE) {
                throw new Exception("The value specified was out of range of the possible range of valid Long property values");
            }
            return new BasicLong(tdata.longValue());
        }
        if (data instanceof BigInteger) {
            BigInteger tdata = (BigInteger) data;
            return new BasicLong(tdata.longValueExact());
        }
        if (data instanceof BigDecimal) {
            BigDecimal tdata = (BigDecimal) data;
            return new BasicLong(tdata.longValueExact());
        }
        if (data instanceof String) {
            if (data.equals("")) {
                return new BasicLong(0L);
            }

      /*
      BigDecimal bigDecimal = new BigDecimal((String) data);
      if (bigDecimal.compareTo(new BigDecimal(Long.MAX_VALUE)) > 0 || bigDecimal.compareTo(new BigDecimal(Long.MIN_VALUE)) < 0) {
        throw new Exception("The value specified was out of range of the possible range of valid Long property values");
      }
      return new BasicLong(bigDecimal.longValueExact()); */

            Long longValue = Long.parseLong((String) data);
            return new BasicLong(longValue);
        }
        com.zb.kl.kldtcommons.types.DataType.generateConversionException(data, com.zb.kl.kldtcommons.types.DataType.LONG);
        return null;
    }

    public BasicLong clone() {
        return new BasicLong(this._value);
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
        if (!(obj instanceof BasicLong)) {
            return false;
        }
        BasicLong that = (BasicLong) obj;
        return this._value == null && that._value == null || this._value != null && this._value.equals(that._value);
    }

    public int hashCode() {
        if (this._value == null) {
            return Integer.MIN_VALUE;
        }
        int hi = (int) (this._value >>> 32);
        int lo = Integer.parseInt(this._value.toString());
        return lo ^ Integer.reverse(hi);
    }

    public void writeToGenerator(JsonGenerator generator) throws Exception {
        generator.writeNumber(this.getValue().longValue());
    }
}

