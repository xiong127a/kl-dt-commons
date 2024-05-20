package com.zb.kl.kldtcommons.types.basictypes;

import com.zb.kl.kldtcommons.types.DataType;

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


    @Override
    public DataType getDataType() {
        return DataType.TIMESTAMP;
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
        this._value = value != null ? value : ZonedDateTime.now().toInstant().toEpochMilli();
    }


    @Override
    public Object getSerializedValue() {
        return this._value;
    }


    public int compareTo(Object value) {
        return this.getValue().compareTo((Long) value);
    }


    @Override
    public int compare(BasicTimestamp v1, BasicTimestamp v2) {
        return v1.getValue().compareTo(v2.getValue());
    }

/*  public static BasicTimestamp convertFromObject(Object data) throws Exception {
    return BasicTimestamp.convertFromObject(data);
  }*/

    public static BasicTimestamp convertFromObject(Object data) {
        if (data instanceof Long) {
            return new BasicTimestamp((Long) data);
        }

        return null;
    }


    public BasicTimestamp clone() {
        return new BasicTimestamp(this._value);
    }


    @Override
    public String getStringValue() {
        return this._value != null ? this._value.toString() : null;
    }

  /*public static BasicTimestamp convertFromXML(Element content, SerializationOptions options) throws Exception {
    return new BasicTimestamp(Long.parseLong(XMLUtilities.getNodeValue(content)));
  }

  public static BasicTimestamp readFromStream(EnhancedDataInputStream dis, SerializationOptions options) throws Exception {
    return new BasicTimestamp(dis.readLong());
  }*/

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof BasicTimestamp)) {
            return false;
        }
        BasicTimestamp that = (BasicTimestamp) obj;
        return this._value == null && that._value == null || this._value != null && this._value.equals(that._value);
    }

    public int hashCode() {
        if (this._value == null) {
            return Integer.MIN_VALUE;
        }
        int hi = (int) (this._value >>> 32);
        int lo = (int) (this._value & -1L);
        return lo ^ Integer.reverse(hi);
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
  }*/

 /* public void writeToStream(EnhancedDataOutputStream dos, SerializationOptions options) throws Exception {
    ArgumentValidator.validateNotNull(dos, "Argument [dos] can not be null.");
    ArgumentValidator.validateNotNull(options, "Argument [options] can not be null.");
    dos.writeLong(this.getValue());
  }

  @Override
  public void writeToGenerator(JsonGenerator generator, SerializationOptions options) throws Exception {
    ArgumentValidator.validateNotNull(generator, "Argument [generator] can not be null.");
    ArgumentValidator.validateNotNull(options, "Argument [options] can not be null.");
    generator.writeNumber(this.getValue().longValue());
  }*/
}

