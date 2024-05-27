package com.zb.kl.kldtcommons.types.basictypes;

import com.fasterxml.jackson.core.JsonGenerator;
import com.zb.kl.kldtcommons.types.DataType;

import java.math.BigDecimal;
import java.math.BigInteger;

public final class BasicChar implements IBasicType<BasicChar, String>, Cloneable {

    private String value = "";

    public BasicChar() {
    }

    public BasicChar(String value) {
        setValue(value);
    }

    public BasicChar(Byte value) {
        this((Number) value);
    }

    public BasicChar(Short value) {
        this((Number) value);
    }

    public BasicChar(Integer value) {
        this((Number) value);
    }

    public BasicChar(Long value) {
        this((Number) value);
    }

    public BasicChar(Float value) {
        if (value == null) {
            this.setValue(null);
        } else {
            this.setValue(value.byteValue());
        }
    }

    public BasicChar(Double value) {
        this((Number) value);
    }

    public BasicChar(Number value) {
        if (value == null) {
            this.setValue("");
        } else {
            this.setValue(value.byteValue());
        }
    }

    @Override
    public DataType getDataType() {
        return DataType.CHAR;
    }

    @Override
    public void setSerializedValue(String var1) {
        this.value = var1;
    }

    @Override
    public String getValue() {
        return this.value;
    }

    @Override
    public void setValue(String value) {
        if (value == null || value.equals("")) {
            this.value = "";
        } else {
            this.value = Character.toString(value.charAt(0));
        }
    }

    public void setValue(byte value) {
        this.value = Character.toString((char) value);
    }

    @Override
    public Object getSerializedValue() {
        return this.value;
    }

    public int compareTo(Object value) {
        return this.getValue().compareTo((String) value);
    }

    @Override
    public int compare(BasicChar v1, BasicChar v2) {
        return v1.getValue().compareTo(v2.getValue());
    }

    private static boolean isPrint(int c) {
        return c >= 0x20 && c <= 0x7e;
    }

    public static BasicChar convertFromObject(Object data) throws Exception {

        if (data instanceof Boolean) {
            return new BasicChar((Boolean) data ? "1" : "0");
        }

        if (data instanceof Byte) {
            Byte tdata = (Byte) data;
            if (isPrint(tdata)) {
                throw new Exception("The value specified was out of range of the possible range of valid Integer property values");
            }
            return new BasicChar(tdata);
        }

        if (data instanceof Short) {
            if (isPrint(((Short) data).intValue())) {
                throw new Exception("The value specified was out of range of the possible range of valid Integer property values");
            }

            return new BasicChar(((Short) data).byteValue());
        }

        if (data instanceof Long) {
            Long tdata = (Long) data;
            if (isPrint(tdata.intValue())) {
                throw new Exception("The value specified was out of range of the possible range of valid char property values");
            }
            return new BasicChar(tdata.byteValue());
        }

        if (data instanceof Float) {
            Float tdata = (Float) data;
            if (isPrint(tdata.intValue())) {
                throw new Exception("The value specified was out of range of the possible range of valid char property values");
            }
            return new BasicChar(tdata.byteValue());
        }

        if (data instanceof Double) {
            Double tdata = (Double) data;
            if (isPrint(tdata.intValue())) {
                throw new Exception("The value specified was out of range of the possible range of valid char property values");
            }
            return new BasicChar(tdata.byteValue());
        }

        if (data instanceof BigInteger) {
            BigInteger tdata = (BigInteger) data;
            if (tdata.compareTo(BigInteger.valueOf(0x20)) < 0 || tdata.compareTo(BigInteger.valueOf(0x7e)) > 0) {
                throw new Exception("The value specified was out of range of the possible range of valid char property values");
            }
            return new BasicChar(tdata.byteValue());
        }

        if (data instanceof BigDecimal) {
            BigDecimal tdata = (BigDecimal) data;
            return new BasicChar(tdata.byteValueExact());
        }

        if (data instanceof Number) {
            return new BasicChar(((Number) data).byteValue());
        }

        if (data instanceof String) {
            String tdata = (String) data;
            if (tdata.equals("")) {
                return new BasicChar("");
            }

            if (tdata.length() != 1) {
                throw new Exception("The value specified was out of range of the possible range of valid char property values");
            }

            return new BasicChar(tdata);
        }

        DataType.generateConversionException(data, DataType.CHAR);
        return null;
    }

    public BasicChar clone() {
        return new BasicChar(this.value);
    }

    @Override
    public String getStringValue() {
        return this.value;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj instanceof BasicChar) {
            BasicChar that = (BasicChar) obj;
            return this.value == null && that.value == null || this.value != null && this.value.equals(that.value);
        }
        return false;
    }

    public int hashCode() {
        if (this.value == null) {
            return 31;
        }
        return this.value.hashCode();
    }

    public void writeToGenerator(JsonGenerator generator) throws Exception {
        generator.writeString(this.getValue());
    }
}

