package com.zb.kl.kldtmetadata.types.collections;

import com.zb.kl.kldtmetadata.metadata.DataSchemaDefinition;
import com.zb.kl.kldtmetadata.metadata.FieldDefinition;
import com.zb.kl.kldtmetadata.types.DataSet;
import com.zb.kl.kldtmetadata.types.DataType;
import com.zb.kl.kldtmetadata.types.basictypes.IBasicType;
import com.zb.kl.kldtmetadata.utils.JSONUtilities;
import org.json.JSONObject;

import java.util.HashMap;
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

            Object oValue = jsonRow.opt(field.getName());
            if (oValue != null && oValue != JSONObject.NULL) {

                IBasicType newValue = null;
                try {

                    newValue = DataType.convertToPrimitive(oValue, field.getDataType());
                    if (newValue == null) {

                        continue;
                    }
                    values.put(field.getName(), newValue);
                } catch (Exception eConvert) {

                    if (field.getDefaultValue() == null) {
                        continue;
                    }

                    values.put(field.getName(), field.getDefaultValue());
                }
                continue;
            }

            if (null == field.getDefaultValue()) {

                continue;
            }

            values.put(field.getName(), field.getDefaultValue());
        }

        return values;
    }

    public Object getSerializedValue(String name) throws Exception {
        Object value = null;
        IBasicType primitiveType = this.get(name);
        if (null != primitiveType) {
            value = primitiveType.getSerializedValue();
        }
        return value;
    }

    public void setValue(String name, IBasicType value) throws Exception {
        this.put(name, value);
    }

    public void setValue(FieldDefinition field, Object value) throws Exception {
        this.put(field.getName(), DataType.convertToPrimitive(value, field.getDataType()));
    }

    public void setValue(String name, Object value, DataType dataType) throws Exception {
        this.put(name, DataType.convertToPrimitive(value, dataType));
    }

    public void setBooleanValue(String name, Object value) throws Exception {
        this.setValue(name, value, DataType.BOOLEAN);
    }

    public void setNumberValue(String name, Object value) throws Exception {
        this.setValue(name, value, DataType.DOUBLE);
    }

    public void setIntegerValue(String name, Object value) throws Exception {
        this.setValue(name, value, DataType.INT);
    }

    public void setLongValue(String name, Object value) throws Exception {
        this.setValue(name, value, DataType.LONG);
    }

    public void setDataSetValue(String name, Object value) throws Exception {
        this.setValue(name, value, DataType.DATASET);
    }

    public void setDateTimeValue(String name, Object value) throws Exception {
        this.setValue(name, value, DataType.DATETIME);
    }

    public void setStringValue(String name, Object value) throws Exception {
        this.setValue(name, value, DataType.STRING);
    }

    public void setJSONValue(String name, Object value) throws Exception {
        this.setValue(name, value, DataType.JSON);
    }

    public Object getValue(String name) {
        if (this.containsKey(name)) {
            IBasicType value = this.get(name);
            if (value != null) {
                return value.getValue();
            }
            return null;
        }
        return null;
    }

    public String getStringValue(String name) {
        if (this.containsKey(name)) {
            IBasicType value = this.get(name);
            if (value != null) {
                return value.getStringValue();
            }
            return null;
        }
        return null;
    }

    public IBasicType getPrimitive(String name) {
        return this.get(name);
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

    public boolean has(String name) {
        return this.containsKey(name);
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

