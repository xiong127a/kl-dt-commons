package com.zb.kl.kldtcommons.types.basictypes;

import com.fasterxml.jackson.core.JsonGenerator;
import com.zb.kl.kldtcommons.types.DataType;

import java.math.BigDecimal;
import java.math.BigInteger;

public final class BasicShort implements IBasicType<BasicShort, Short>, Cloneable {

    private Short value;

    public BasicShort() {
    }

    public BasicShort(Byte value) {
        this((Number) value);
    }

    public BasicShort(Short value) {
        this((Number) value);
    }

    public BasicShort(Integer value) {
        this((Number) value);
    }

    public BasicShort(Long value) {
        this((Number) value);
    }

    public BasicShort(Float value) {
        if (value == null) {
            this.setValue(null);
        } else {
            this.setValue(value.shortValue());
        }
    }

    public BasicShort(Double value) {
        this((Number) value);
    }

    public BasicShort(Number value) {
        if (value == null) {
            this.setValue(null);
        } else {
            this.setValue(value.shortValue());
        }
    }

    @Override
    public DataType getDataType() {
        return DataType.SHORT;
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
    public int compare(BasicShort v1, BasicShort v2) {
        return v1.getValue().compareTo(v2.getValue());
    }

    public static BasicShort convertFromObject(Object data) throws Exception {

        if (data instanceof Boolean) {
            return new BasicShort((Boolean) data ? 1 : 0);
        }

        if (data instanceof Byte) {
            Short tdata = ((Byte) data).shortValue();
            return new BasicShort(tdata);
        }

        if (data instanceof Short) {
            return new BasicShort((Short) data);
        }

        if (data instanceof Long) {
            Long tdata = (Long) data;
            if (tdata > Short.MAX_VALUE || tdata < Short.MIN_VALUE) {
                throw new Exception("The value specified was out of range of the possible range of valid Integer property values");
            }
            return new BasicShort(tdata.shortValue());
        }

        if (data instanceof Float) {
            Float tdata = (Float) data;
            if (tdata > Short.MAX_VALUE || tdata < Short.MIN_VALUE) {
                throw new Exception("The value specified was out of range of the possible range of valid Integer property values");
            }
            return new BasicShort(tdata.shortValue());
        }

        if (data instanceof Double) {
            Double tdata = (Double) data;
            if (tdata > Short.MAX_VALUE || tdata < Short.MIN_VALUE) {
                throw new Exception("The value specified was out of range of the possible range of valid Integer property values");
            }
            return new BasicShort(tdata.shortValue());
        }

        if (data instanceof BigInteger) {
            BigInteger tdata = (BigInteger) data;
            return new BasicShort(tdata.shortValueExact());
        }

        if (data instanceof BigDecimal) {
            BigDecimal tdata = (BigDecimal) data;
            return new BasicShort(tdata.shortValueExact());
        }

        if (data instanceof Number) {
            return new BasicShort(((Number) data).shortValue());
        }

        if (data instanceof String) {
            if (data.equals("")) {
                return new BasicShort(0);
            }

            double tdata = Double.parseDouble((String) data);
            if (tdata > Short.MAX_VALUE || tdata < Short.MIN_VALUE) {
                throw new Exception("The value specified was out of range of the possible range of valid Integer property values");
            }

            return new BasicShort((short) tdata);
        }

        DataType.generateConversionException(data, DataType.SHORT);
        return null;
    }

    public BasicShort clone() {
        return new BasicShort(this.value);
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
        if (obj instanceof BasicShort) {
            BasicShort that = (BasicShort) obj;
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

