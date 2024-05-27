package com.zb.kl.kldtcommons.types.basictypes;

import com.zb.kl.kldtcommons.types.DataType;

import java.math.BigDecimal;
import java.math.BigInteger;

public final class BasicDouble implements IBasicType<BasicDouble, Double>, Cloneable {

    private Double _value = Double.NaN;

    public BasicDouble() {
    }

    public BasicDouble(Integer value) {
        this((Number) value);
    }

    public BasicDouble(Long value) {
        this((Number) value);
    }

    public BasicDouble(Double value) {
        this((Number) value);
    }

    public BasicDouble(Number value) {
        if (value == null) {
            this.setValue(null);
        } else if (value instanceof Double) {
            this.setValue((Double) value);
        } else {
            this.setValue(value.doubleValue());
        }
    }

    @Override
    public DataType getDataType() {
        return DataType.DOUBLE;
    }

    @Override
    public void setSerializedValue(Double var1) {
        this._value = var1;
    }

    @Override
    public Double getValue() {
        return this._value;
    }

    @Override
    public void setValue(Double value) {
        this._value = value;
    }

    @Override
    public Object getSerializedValue() {
        return this._value;
    }

    public int compareTo(Object value) {
        return this.getValue().compareTo((Double) value);
    }

    @Override
    public int compare(BasicDouble v1, BasicDouble v2) {
        return v1.getValue().compareTo(v2.getValue());
    }

    public static BasicDouble convertFromObject(Object data) throws Exception {
        if (data instanceof Boolean) {
            return new BasicDouble((Boolean) data ? 1 : 0);
        }
        if (data instanceof Byte) {
            return new BasicDouble(((Byte) data).doubleValue());
        }
        if (data instanceof Short) {
            return new BasicDouble(((Short) data).doubleValue());
        }
        if (data instanceof Integer) {
            return new BasicDouble(((Integer) data).doubleValue());
        }
        if (data instanceof Long) {
            return new BasicDouble(((Long) data).doubleValue());
        }
        if (data instanceof Float) {
            if (!Float.isFinite((Float) data)) {
                throw new Exception("The value specified was out of range of the possible range of supported Double property values");
            }

            return new BasicDouble(((Float) data).doubleValue());
        }
        if (data instanceof Double) {
            if (!Double.isFinite((Double) data)) {
                throw new Exception("The value specified was out of range of the possible range of supported Double property values");
            }

            return new BasicDouble((Double) data);
        }

        if (data instanceof BigInteger) {
            BigInteger tdata = (BigInteger) data;
            if (tdata.compareTo(new BigInteger(Double.toString(Double.MAX_VALUE))) > 0
                    || tdata.compareTo(new BigInteger(Double.toString(-Double.MAX_VALUE))) < 0) {
                throw new Exception("The value specified was out of range of the possible range of valid Double property values");
            }
            return new BasicDouble(tdata.doubleValue());
        }
        if (data instanceof BigDecimal) {
            BigDecimal tdata = (BigDecimal) data;
            if (tdata.compareTo(new BigDecimal(Double.toString(Double.MAX_VALUE))) > 0
                    || tdata.compareTo(new BigDecimal(Double.toString(-Double.MAX_VALUE))) < 0) {
                throw new Exception("The value specified was out of range of the possible range of valid Double property values");
            }
            return new BasicDouble(tdata.doubleValue());
        }
        if (data instanceof String) {
            if (data.equals("")) {
                return new BasicDouble(0);
            }

            double tdata = Double.parseDouble((String) data);
            if (!Double.isFinite(tdata)) {
                throw new Exception("The value specified was out of range of the possible range of supported Double property values");
            }

            return new BasicDouble((double) tdata);
        }
        DataType.generateConversionException(data, DataType.DOUBLE);
        return null;
    }

    public BasicDouble clone() {
        return new BasicDouble(this._value);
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
        if (obj instanceof BasicDouble) {
            BasicDouble that = (BasicDouble) obj;
            return this._value == null && that._value == null || this._value != null && this._value.equals(that._value);
        }
        return false;
    }

    public int hashCode() {
        if (this._value == null) {
            return 0;
        }
        long bits = Double.doubleToLongBits(this._value);
        int hi = (int) (bits >>> 32);
        int lo = (int) (bits & -1L);
        return lo ^ Integer.reverse(hi);
    }

}

