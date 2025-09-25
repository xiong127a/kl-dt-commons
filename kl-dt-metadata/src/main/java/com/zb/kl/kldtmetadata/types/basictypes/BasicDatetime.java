package com.zb.kl.kldtmetadata.types.basictypes;


import cn.hutool.core.date.DateUtil;
import com.zb.kl.kldtmetadata.types.DataType;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;
import org.joda.time.format.DateTimeFormatter;
import org.joda.time.format.ISODateTimeFormat;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.sql.Date;
import java.sql.Timestamp;


public final class BasicDatetime implements IBasicType<BasicDatetime, DateTime>, Cloneable {

    private DateTime _value;

    public BasicDatetime() {
        this._value = new DateTime();
    }

    public BasicDatetime(Long value) {
        this.setValue(new DateTime(value));
    }

    public BasicDatetime(DateTime value) {
        this.setValue(value);
    }

    public static void main(String[] args) throws Exception {
        //System.out.println(convertFromObject("2022-01-01 12:00:00"));
        System.out.println(convertFromObject("1758712433000"));
        System.out.println(convertFromObject("2022-01-01T00:00:00.000Z"));
        System.out.println(convertFromObject("2022-01-01 18:25:20"));
    }

    public static BasicDatetime convertFromObject(Object data) throws Exception {
//    return BasicDatetime.convertFromObject(data, new SerializationOptions(new SerializationOption[0]));
//  }
//
//  public static BasicDatetime convertFromObject(Object data, SerializationOptions options) throws Exception {
        if (data instanceof DateTime) {
            return new BasicDatetime((DateTime) data);
        }
        if (data instanceof java.util.Date) {
            return new BasicDatetime(((java.util.Date) data).getTime());
        }
        if (data instanceof Date) {
            return new BasicDatetime(((Date) data).getTime());
        }
        if (data instanceof Timestamp) {
            return new BasicDatetime(((Timestamp) data).getTime());
        }
        if (data instanceof Boolean) {
            return new BasicDatetime((long) (((Boolean) data) ? 1 : 0));
        }
        if (data instanceof Byte) {
            return new BasicDatetime(((Byte) data).longValue());
        }
        if (data instanceof Short) {
            return new BasicDatetime(((Short) data).longValue());
        }
        if (data instanceof Integer) {
            return new BasicDatetime(((Integer) data).longValue());
        }
        if (data instanceof Long) {
            return new BasicDatetime((Long) data);
        }
        if (data instanceof Float tdata) {
            if (tdata > 9.223372E18f || tdata < -9.223372E18f) {
                throw new Exception("The value specified was out of range of the possible range of valid Long property values");
            }
            return new BasicDatetime(tdata.longValue());
        }
        if (data instanceof Double tdata) {
            if (tdata > 9.223372036854776E18 || tdata < -9.223372036854776E18) {
                throw new Exception("The value specified was out of range of the possible range of valid Long property values");
            }
            return new BasicDatetime(tdata.longValue());
        }
        if (data instanceof BigInteger tdata) {
            return new BasicDatetime(tdata.longValueExact());
        }
        if (data instanceof BigDecimal tdata) {
            return new BasicDatetime(tdata.longValueExact());
        }
        if (data instanceof String) {
            if (StringUtils.isEmpty((String) data)) {
                return null;
            }

            try {
                long longValue = Long.parseLong((String) data);
                return new BasicDatetime(longValue);
            } catch (Exception e1) {
                // continue
            }

            try {
                // ISO 8601 标准的 UTC 时间字符串格式：2022-01-01T00:00:00.000Z
                DateTimeFormatter fmtParse = ISODateTimeFormat.dateTimeParser();
                return new BasicDatetime(fmtParse.parseDateTime((String) data));
            } catch (Exception e) {
                try {
                    //如果转换报错,再用htutool转一次
                    cn.hutool.core.date.DateTime dateTime = DateUtil.parse((String) data);
                    return new BasicDatetime(dateTime.getTime());
                } catch (Exception ex) {
                    throw new Exception(e);
                }
            }
        }
        DataType.generateConversionException(data, DataType.DATETIME);
        return null;
    }

    @Override
    public DataType getDataType() {
        return DataType.DATETIME;
    }

    @Override
    public DateTime getValue() {
        return this._value;
    }

    @Override
    public void setValue(DateTime value) {
        this._value = value;
    }

    @Override
    public Object getSerializedValue() {
        return this._value != null ? Long.valueOf(this._value.getMillis()) : null;
    }

    @Override
    public void setSerializedValue(DateTime var1) {
        this._value = var1;
    }

    @Override
    public int compareTo(Object value) {
        return this.getValue().compareTo(((BasicDatetime) value).getValue());
    }

    @Override
    public int compare(BasicDatetime v1, BasicDatetime v2) {
        return v1.getValue().compareTo(v2.getValue());
    }

    @Override
    public String getStringValue() {
        DateTimeFormatter fmtPrint = ISODateTimeFormat.dateTime();
        return this._value != null ? fmtPrint.print(this._value) : null;
    }

    @Override
    public BasicDatetime clone() {
        return new BasicDatetime(this._value);
    }


    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj instanceof BasicDatetime that) {
            return this._value == null && that._value == null || this._value != null && this._value.equals(that._value);
        }
        return false;
    }

    @Override
    public int hashCode() {
        if (this._value == null) {
            return 1168133;
        }
        return this._value.hashCode();
    }

  /*@Override
  public Object toJSON(SerializationOptions options) throws Exception {
    ArgumentValidator.validateNotNull(options, "Argument [options] can not be null.");
    return this.getSerializedValue();
  }

  @Override
  public Node toXML(Element element, SerializationOptions options) throws Exception {
    ArgumentValidator.validateNotNull(element, "Argument [element] can not be null.");
    ArgumentValidator.validateNotNull(options, "Argument [options] can not be null.");
    return element.getOwnerDocument().createTextNode(this.getStringValue());
  }

  @Override
  public void writeToStream(EnhancedDataOutputStream dos, SerializationOptions options) throws Exception {
    ArgumentValidator.validateNotNull(dos, "Argument [dos] can not be null.");
    ArgumentValidator.validateNotNull(options, "Argument [options] can not be null.");
    dos.writeLong(this.getValue().getMillis());
  } */

}

