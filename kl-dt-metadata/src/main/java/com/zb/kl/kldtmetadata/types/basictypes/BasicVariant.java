package com.zb.kl.kldtmetadata.types.basictypes;

import java.util.HashMap;

//import com.fasterxml.jackson.core.JsonGenerator;
import org.joda.time.DateTime;
import org.json.JSONObject;

import com.zb.kl.kldtmetadata.types.DataSet;
import com.zb.kl.kldtmetadata.types.DataType;

public final class BasicVariant implements IBasicType<BasicVariant, IBasicType>, Cloneable {

  private IBasicType value;

  public BasicVariant() {

    value = new BasicString();
  }

  public BasicVariant(IBasicType value) {

    this.value = value != null ? value : new BasicString();
  }

  @Override
  public DataType getDataType() {

    return DataType.VARIANT;
  }

  @Override
  public Object getSerializedValue() throws Exception {

    return value != null ? value.getSerializedValue() : null;
  }

  @Override
    public void setSerializedValue(IBasicType value) {
        this.value = value;
    }

  @Override
  public IBasicType getValue() {

    return value;
  }

  public int compareTo(Object value) {
    
    if (value instanceof IBasicType) {
      
      return this.value.compareTo(((IBasicType) value).getValue());
    }

    return this.value.compareTo(value);
  }

  @Override
  public int compare(BasicVariant v1, BasicVariant v2) {

    if (v1 == null && v2 == null) {

      return 1;
    }

    if (v1 == null || v2 == null) {

      return 0;
    }

    return v1.getValue().compare(v1.getValue().getValue(), v2.getValue().getValue());
  }

  public String toString() {

    return value.toString();
  }

  public BasicVariant clone() {

    return new BasicVariant(value != null ? value.clone() : null);
  }

  public static BasicVariant convertFromObject(Object data) throws Exception {
    
    if (data instanceof IBasicType) {

      return new BasicVariant((IBasicType) data);
    }

    if (data instanceof String) {

      return new BasicVariant(new BasicString((String) data));
    }

    if (data instanceof Number) {

      return new BasicVariant(new BasicDouble(((Number) data).doubleValue()));
    }

    if (data instanceof Boolean) {

      return new BasicVariant(new BasicBoolean((Boolean) data));
    }

    if (data instanceof DataSet) {

      return new BasicVariant(new BasicDataSet((DataSet) data));
    }

    if (data instanceof DateTime) {

      return new BasicVariant(new BasicDatetime((DateTime) data));
    }

    if (data instanceof JSONObject) {

      JSONObject jsonObject = (JSONObject) data;
      if (jsonObject.has("dataType")) {

        DataType dataType = DataType.valueOf(jsonObject.getString("dataType"));
        Object value = jsonObject.get("value");
        return new BasicVariant(DataType.convertToPrimitive(value, dataType));
      }

      return new BasicVariant(new BasicJSON((JSONObject) data));
    }
    
    if (data instanceof HashMap) {

      return new BasicVariant(BasicJSON.convertFromObject(data));
    }

    DataType.generateConversionException(data, DataType.VARIANT);
    return null;
  }

  @Override
  public String getStringValue() {

    return value != null ? value.getStringValue() : null;
  }

  @Override
  public void setValue(IBasicType value) {

    this.value = value;
  }

  @Override
  public boolean equals(Object obj) {

    if (this == obj) {

      return true;
    }

    if (obj instanceof BasicVariant) {

      BasicVariant that = (BasicVariant) obj;
      return value == null && that.value == null || value != null && value.equals(that.value);
    }

    return false;
  }

  public int hashCode() {

    if (value == null) {

      return Integer.MIN_VALUE;
    }

    return value.hashCode() ^ value.getDataType().hashCode();
  }

  /**public void writeToGenerator(JsonGenerator generator) throws Exception {

    IBasicType value = getValue();

    generator.writeStartObject();
    generator.writeFieldName("dataType");
    generator.writeString(value.getDataType().name());
    generator.writeFieldName("value");

    value.writeToGenerator(generator);
    generator.writeEndObject();
  }*/
}

