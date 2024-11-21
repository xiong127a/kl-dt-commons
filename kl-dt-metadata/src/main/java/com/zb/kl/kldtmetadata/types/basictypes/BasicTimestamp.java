package com.zb.kl.kldtmetadata.types.basictypes;

import cn.hutool.core.util.NumberUtil;
import com.zb.kl.kldtmetadata.types.DataType;

import java.time.ZonedDateTime;

public final class BasicTimestamp implements IBasicType<BasicTimestamp, Long>, Cloneable {

    private Long _value;


    public BasicTimestamp() {
        this._value = ZonedDateTime.now().toInstant().toEpochMilli();
    }


    public BasicTimestamp(Long value) {
        this((Number) value);
    }


    public BasicTimestamp(Integer value) {
        this((Number) value);
    }


    public BasicTimestamp(Double value) {
        this((Number) value);
    }


    public BasicTimestamp(Number value) {
        if (value == null) {
            this.setValue(null);
        } else {
            this.setValue(value.longValue());
        }
    }

    public static BasicTimestamp convertFromObject(Object data) {
        if (data instanceof Long) {
            return new BasicTimestamp((Long) data);
        }else if (data instanceof String str && NumberUtil.isNumber(str)){
            return new BasicTimestamp(Long.parseLong(str));
        }

        return null;
    }

    @Override
    public DataType getDataType() {
        return DataType.TIMESTAMP;
    }

    @Override
    public Long getValue() {
        return this._value;
    }


    @Override
    public void setValue(Long value) {
        this._value = value != null ? value : ZonedDateTime.now().toInstant().toEpochMilli();
    }


    @Override
    public Object getSerializedValue() {
        return this._value;
    }

    @Override
    public void setSerializedValue(Long var1) {
        this._value = var1;
    }

    public int compareTo(Object value) {
        return this.getValue().compareTo((Long) value);
    }

/*  public static BasicTimestamp convertFromObject(Object data) throws Exception {
    return BasicTimestamp.convertFromObject(data);
  }*/

    @Override
    public int compare(BasicTimestamp v1, BasicTimestamp v2) {
        return v1.getValue().compareTo(v2.getValue());
    }

    public BasicTimestamp clone() {
        return new BasicTimestamp(this._value);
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
        if (!(obj instanceof BasicTimestamp that)) {
            return false;
        }
        return this._value == null && that._value == null || this._value != null && this._value.equals(that._value);
    }

    public int hashCode() {
        if (this._value == null) {
            return Integer.MIN_VALUE;
        }
        int hi = (int) (this._value >>> 32);
        int lo = (int) Long.parseLong(this._value.toString());
        return lo ^ Integer.reverse(hi);
    }

}

