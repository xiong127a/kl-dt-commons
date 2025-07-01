package com.zb.kl.kldtmetadata.types.collections;

import com.zb.kl.kldtmetadata.metadata.DataSchemaDefinition;
import com.zb.kl.kldtmetadata.metadata.FieldDefinition;
import com.zb.kl.kldtmetadata.types.DataSet;
import com.zb.kl.kldtmetadata.types.DataType;
import com.zb.kl.kldtmetadata.types.basictypes.IBasicType;
import com.zb.kl.kldtmetadata.utils.JSONUtilities;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.LinkedList;
import java.util.Map;

public class KVCollection extends HashMap<String, IBasicType> implements Cloneable {

    private static final long serialVersionUID = 1L;

    public KVCollection() {

    }

    public KVCollection(int initialCapacity) {
        super(initialCapacity);
    }

    public static KVCollection fromJSONTyped(JSONObject jsonRow, DataSchemaDefinition type) throws Exception {

        KVCollection values = new KVCollection();
        for (FieldDefinition field : type.getFields()) {

            Object oValue = jsonRow.opt(field.getCode());
            if (oValue != null && oValue != JSONObject.NULL) {

                IBasicType newValue = null;
                try {

                    newValue = DataType.convertToPrimitive(oValue, field.getDataType());
                    if (newValue == null) {

                        continue;
                    }
                    values.put(field.getCode(), newValue);
                } catch (Exception eConvert) {

                    if (field.getDefaultValue() == null) {
                        continue;
                    }

                    values.put(field.getCode(), field.getDefaultValue());
                }
                continue;
            }

            if (null == field.getDefaultValue()) {

                continue;
            }

            values.put(field.getCode(), field.getDefaultValue());
        }

        return values;
    }

    public Object getSerializedValue(String code) throws Exception {
        Object value = null;
        IBasicType primitiveType = this.get(code);
        if (null != primitiveType) {
            value = primitiveType.getSerializedValue();
        }
        return value;
    }

    public void setValue(String code, IBasicType value) throws Exception {
        this.put(code, value);
    }

    public void setValue(FieldDefinition field, Object value) throws Exception {
        this.put(field.getCode(), DataType.convertToPrimitive(value, field.getDataType()));
    }

    public void setValue(String code, Object value, DataType dataType) throws Exception {
        this.put(code, DataType.convertToPrimitive(value, dataType));
    }

    public void setBooleanValue(String code, Object value) throws Exception {
        this.setValue(code, value, DataType.BOOLEAN);
    }

    public void setNumberValue(String code, Object value) throws Exception {
        this.setValue(code, value, DataType.DOUBLE);
    }

    public void setIntegerValue(String code, Object value) throws Exception {
        this.setValue(code, value, DataType.INT);
    }

    public void setLongValue(String code, Object value) throws Exception {
        this.setValue(code, value, DataType.LONG);
    }

    public void setDataSetValue(String code, Object value) throws Exception {
        this.setValue(code, value, DataType.DATASET);
    }

    public void setDateTimeValue(String code, Object value) throws Exception {
        this.setValue(code, value, DataType.DATETIME);
    }

    public void setStringValue(String code, Object value) throws Exception {
        this.setValue(code, value, DataType.STRING);
    }

    public void setJSONValue(String code, Object value) throws Exception {
        this.setValue(code, value, DataType.JSON);
    }

    public Object getValue(String code) {
        if (this.containsKey(code)) {
            IBasicType value = this.get(code);
            if (value != null) {
                return value.getValue();
            }
            return null;
        }
        return null;
    }

    public String getStringValue(String code) {
        if (this.containsKey(code)) {
            IBasicType value = this.get(code);
            if (value != null) {
                return value.getStringValue();
            }
            return null;
        }
        return null;
    }

    public IBasicType getPrimitive(String code) {
        return this.get(code);
    }

    @Override
    public KVCollection clone() {
        KVCollection values = new KVCollection();
        for (Entry<String, IBasicType> entry : entrySet()) {
            IBasicType value = entry.getValue();
            values.put(entry.getKey(), (value != null ? value.clone() : null));
        }
        return values;
    }

    public boolean matches(KVCollection valuesToCompare) {
        for (String key : this.keySet()) {
            IBasicType myValue = this.getPrimitive(key);
            IBasicType otherValue = valuesToCompare.getPrimitive(key);
            if (myValue == null) {
                if (otherValue == null) {
                    continue;
                }
                return false;
            }
            if (otherValue == null) {
                return false;
            }
            try {
                if (myValue.compare(myValue, otherValue) == 0) {
                    continue;
                }
                return false;
            } catch (Exception eCompare) {
                return false;
            }
        }
        return true;
    }

    public boolean has(String key) {
        return this.containsKey(key);
    }

    public DataSet toDataSet() {
        DataSet dt = new DataSet();
        for (String column : this.keySet()) {
            IBasicType value = this.get(column);
            if (value == null) {
                continue;
            }
            dt.addField(new FieldDefinition(column, value.getDataType().name()));
        }

        dt.addRow(this);
        return dt;
    }

    public JSONObject toJSONTyped(DataSchemaDefinition dataSchemaDefinition) throws Exception {

        JSONObject row = new JSONObject();
        for (FieldDefinition field : dataSchemaDefinition.getFields()) {

            String fieldCode = field.getCode();

            Object value = getSerializedValue(fieldCode);
            if (value == null) {

                continue;
            }

            row.put(fieldCode, value);
        }
        return row;
    }

    public JSONObject toJSONTypedFormat(DataSchemaDefinition dataSchemaDefinition) throws Exception {
        JSONObject row = new JSONObject();
        for (FieldDefinition field : dataSchemaDefinition.getFields()) {

            String fieldCode = field.getCode();

            Object value = getValue(fieldCode);
            if (value == null) {
                continue;
            }

            if (value instanceof DataSet dataSet) {
                row.put(fieldCode, dataSet.toJSONFormatMap());
            } else if (value instanceof JSONObject jsonObject) {
                // Spring不知道该如何序列化 org.json.JSONObject对象
                row.put(fieldCode, jsonObject.toMap());
            } else if (value instanceof LinkedList<?> list) {
                // Spring不知道该如何序列化 org.json.JSONArray对象
                row.put(fieldCode, list);
            } else {
                row.put(fieldCode, value);
            }
        }
        return row;
    }

    public JSONObject toJSON() throws Exception {

        JSONObject row = JSONUtilities.createJSON();
        for (Map.Entry<String, IBasicType> entry : entrySet()) {

            String fieldName = entry.getKey();
            IBasicType origValue = entry.getValue();
            if (null == origValue) {

                continue;
            }

            Object value = origValue.getSerializedValue();
            if (value == null) {

                continue;
            }

            row.put(fieldName, value);
        }

        return row;
    }
}

