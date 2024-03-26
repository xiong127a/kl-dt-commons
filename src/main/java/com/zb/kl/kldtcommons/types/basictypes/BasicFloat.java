package com.zb.kl.kldtcommons.types.basictypes;

import com.fasterxml.jackson.core.JsonGenerator;
import com.zb.kl.kldtcommons.types.DataType;

import java.math.BigDecimal;
import java.math.BigInteger;

public final class BasicFloat implements IBasicType<BasicFloat, Float>, Cloneable {

    private Float _value = Float.NaN;

    public BasicFloat() {
    }

    /**
     * @deprecated deprecated.
     */
    @Deprecated
    public BasicFloat(Integer value) {
        this((Number) value);
    }

    /**
     * @deprecated deprecated.
     */
    @Deprecated
    public BasicFloat(Long value) {
        this((Number) value);
    }

    public BasicFloat(Float value) {
        this((Number) value);
    }

    public BasicFloat(Number value) {
        if (value == null) {
            this.setValue(null);
        } else if (value instanceof Float) {
            this.setValue((Float) value);
        } else {
            this.setValue(value.floatValue());
        }
    }

    @Override
    public DataType getDataType() {
        return DataType.FLOAT;
    }

    @Override
    public void setSerializedValue(Float var1) {
        this._value = var1;
    }

    @Override
    public Float getValue() {
        return this._value;
    }

    @Override
    public void setValue(Float value) {
        this._value = value;
    }

    @Override
    public Object getSerializedValue() {
        return this._value;
    }

    public int compareTo(Object value) {
        return this.getValue().compareTo((Float) value);
    }

    @Override
    public int compare(BasicFloat v1, BasicFloat v2) {
        return v1.getValue().compareTo(v2.getValue());
    }

    public static BasicFloat convertFromObject(Object data) throws Exception {

        if (data instanceof Boolean) {
            return new BasicFloat((Boolean) data ? 1 : 0);
        }
        if (data instanceof Byte) {
            return new BasicFloat(((Byte) data).floatValue());
        }
        if (data instanceof Short) {
            return new BasicFloat(((Short) data).floatValue());
        }
        if (data instanceof Integer) {
            return new BasicFloat(((Integer) data).floatValue());
        }
        if (data instanceof Long) {
            return new BasicFloat(((Long) data).floatValue());
        }
        if (data instanceof Float) {
            if (!Float.isFinite((Float) data)) {
                throw new Exception("The value specified was out of range of the possible range of supported Float property values");
            }
            return new BasicFloat((Float) data);
        }
        if (data instanceof Double) {
            Double tdata = (Double) data;
            if (!Double.isFinite(tdata)) {
                throw new Exception("The value specified was out of range of the possible range of supported Float property values");
            }

            if (tdata > Float.MAX_VALUE || tdata < -Float.MAX_VALUE) {
                throw new Exception("The value specified was out of range of the possible range of valid Float property values");
            }
            return new BasicFloat(((Double) data).floatValue());
        }
        if (data instanceof BigInteger) {
            BigInteger tdata = (BigInteger) data;
            if (tdata.compareTo(new BigInteger(Float.toString(Float.MAX_VALUE))) > 0
                    || tdata.compareTo(new BigInteger(Float.toString(-Float.MAX_VALUE))) < 0) {
                throw new Exception("The value specified was out of range of the possible range of valid Float property values");
            }
            return new BasicFloat(tdata.floatValue());
        }
        if (data instanceof BigDecimal) {
            BigDecimal tdata = (BigDecimal) data;
            if (tdata.compareTo(new BigDecimal(Float.toString(Float.MAX_VALUE))) > 0
                    || tdata.compareTo(new BigDecimal(Float.toString(-Float.MAX_VALUE))) < 0) {
                throw new Exception("The value specified was out of range of the possible range of valid Float property values");
            }
            return new BasicFloat(tdata.floatValue());
        }
        if (data instanceof String) {
            if (data.equals("")) {
                return new BasicFloat(0);
            }

            double tdata = Double.parseDouble((String) data);
            if (!Double.isFinite(tdata)) {
                throw new Exception("The value specified was out of range of the possible range of supported Float property values");
            }

            if (tdata > Float.MAX_VALUE || tdata < -Float.MAX_VALUE) {
                throw new Exception("The value specified was out of range of the possible range of valid Float property values");
            }
            return new BasicFloat((float) tdata);
        }
        DataType.generateConversionException(data, DataType.FLOAT);
        return null;
    }

    public BasicFloat clone() {
        return new BasicFloat(this._value);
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
        if (obj instanceof BasicFloat) {
            BasicFloat that = (BasicFloat) obj;
            return this._value == null && that._value == null || this._value != null && this._value.equals(that._value);
        }
        return false;
    }

    public int hashCode() {
        if (this._value == null) {
            return 0;
        }
        long bits = Float.floatToIntBits(this._value);
        int hi = (int) (bits >>> 32);
        int lo = (int) (bits);
        return lo ^ Integer.reverse(hi);
    }

    public void writeToGenerator(JsonGenerator generator) throws Exception {
        generator.writeNumber(this.getValue());
    }
}

