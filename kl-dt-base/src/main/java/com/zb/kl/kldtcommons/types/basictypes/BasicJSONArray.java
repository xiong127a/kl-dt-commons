package com.zb.kl.kldtcommons.types.basictypes;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.zb.kl.kldtcommons.common.utils.JSONUtilities;
import com.zb.kl.kldtcommons.metadata.FieldDefinition;
import com.zb.kl.kldtcommons.types.DataSet;
import com.zb.kl.kldtcommons.types.DataType;
import com.zb.kl.kldtcommons.types.collections.KVCollection;
import org.apache.commons.lang3.StringUtils;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.Iterator;
import java.util.Map;

public final class BasicJSONArray implements IBasicType<BasicJSONArray, JSONArray>, Cloneable {

    private static final ObjectMapper MAPPER = new ObjectMapper();
    private transient JSONArray _values = JSONUtilities.createJSONArray();
    private transient JsonNode _node;

    public BasicJSONArray() {
    }

    public BasicJSONArray(JSONArray values) {
        this._values = values;
    }

    @Override
    public DataType getDataType() {
        return DataType.JSON_ARRAY;
    }

    @Override
    public void setSerializedValue(JSONArray var1) {
        this._values = var1;
    }

    @Override
    public JSONArray getValue() {
        return this._values;
    }

    @Override
    public void setValue(JSONArray value) {
        this._values = value;
        this._node = null;
    }

    public int compareTo(Object value) {
        return this.compare(this.getValue(), (JSONArray) value);
    }

    @Override
    public int compare(BasicJSONArray v1, BasicJSONArray v2) {
        return this.compare(v1.getValue(), v2.getValue());
    }

    public int compare(JSONArray v1, JSONArray v2) {
        int result = -1;
        if (v1 != null && v2 != null) {
            JsonNode tree2;
            JsonNode tree1 = JSONUtilities.convertJSONArray(v1);
            if (tree1.equals((tree2 = JSONUtilities.convertJSONArray(v2)))) {
                result = 0;
            }
        } else if (v1 == null && v2 == null) {
            result = 0;
        }
        return result;
    }

    public static BasicJSONArray convertFromObject(Object data) throws Exception {
        if (data instanceof JSONArray) {
            return new BasicJSONArray((JSONArray) data);
        }

        if (data instanceof DataSet) {
            DataSet it = (DataSet) data;
            JSONArray jsonArray = JSONUtilities.createJSONArray();
            if (it.getRowCount() > 0) {
                KVCollection values = it.getRow(0);

                for (FieldDefinition field : it.getDataSchema().getFields()) {
                    JSONObject jsonObject = JSONUtilities.createJSON();
                    String fieldName = field.getName();
                    Object value = values.getValue(fieldName);
                    if (null == value) {
                        continue;
                    }

                    jsonObject.put(fieldName, value);
                    jsonArray.put(jsonObject);
                }
            }
            return new BasicJSONArray(jsonArray);
        }
        if (data instanceof KVCollection) {
            JSONArray jsonArray = JSONUtilities.createJSONArray();

            KVCollection kvCollection = (KVCollection) data;
            for (Object key : kvCollection.keySet()) {
                JSONObject jsonObject = JSONUtilities.createJSON();
                if (!(key instanceof String)) {
                    continue;
                }
                String keyStr = (String) key;
                Object value = kvCollection.getValue(keyStr);
                if (null == value) {
                    continue;
                }

                jsonObject.put(keyStr, value);
                //jsonObject.put((String) key, KVCollection.toJSON((String) key, options));
                jsonArray.put(jsonObject);
            }
            return new BasicJSONArray(jsonArray);
        }
        if (data instanceof Map) {
            JSONArray jsonArray = JSONUtilities.createJSONArray();
            Map map = (Map) data;
            for (Object key : map.keySet()) {
                JSONObject jsonObject = JSONUtilities.createJSON();
                if (!(key instanceof String)) {
                    continue;
                }
                jsonObject.put((String) key, map.get(key));
                jsonArray.put(jsonObject);
            }
            return new BasicJSONArray(jsonArray);
        }
        if (data instanceof String) {
            if (StringUtils.isBlank((String) data)) {
                return new BasicJSONArray();
            }
            return new BasicJSONArray(JSONUtilities.readJSONArray((String) data));
        }

        DataType.generateConversionException(data, DataType.JSON_ARRAY);
        return null;
    }

    public BasicJSONArray clone() {
        try {
            return new BasicJSONArray(this._values != null ? BasicJSONArray.deepClone(this._values) : null);
        } catch (JSONException e) {
            return this;
        }
    }

    @Override
    public String getStringValue() {
        try {
            return this._values != null ? JSONUtilities.writeJSONArray(this._values) : "{}";
        } catch (Exception e) {
            return "{}";
        }
    }

    public String toString() {
        if (this._values == null) {
            return "{}";
        }
        return this._values.toString();
    }

    @Override
    public Object getSerializedValue() {
        return this.getStringValue();
    }

    public static JSONArray deepClone(JSONArray jsonArray) throws JSONException {
        return (JSONArray) BasicJSONArray.deepJsonClone(jsonArray);
    }

    private static Object deepJsonClone(Object object) throws JSONException {
        if (object instanceof JSONObject) {
            JSONObject origJsonObject = (JSONObject) object;
            JSONObject newJsonObject = new JSONObject();
            Iterator<String> keys = origJsonObject.keys();
            while (keys.hasNext()) {
                String key;
                Object value = origJsonObject.opt(key = keys.next());
                newJsonObject.put(key, value != null ? BasicJSONArray.deepJsonClone(value) : JSONObject.NULL);
            }
            return newJsonObject;
        }
        if (object instanceof JSONArray) {
            JSONArray origJsonArray = (JSONArray) object;
            JSONArray newJsonArray = new JSONArray();
            int length = origJsonArray.length();
            for (int ii = 0; ii < length; ++ii) {
                newJsonArray.put(BasicJSONArray.deepJsonClone(origJsonArray.opt(ii)));
            }
            return newJsonArray;
        }
        return object;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj instanceof BasicJSONArray) {
            BasicJSONArray that = (BasicJSONArray) obj;
            if (this._values == null && that._values == null) {
                return true;
            }
            if (this._values == null && that._values != null || this._values != null && that._values == null) {
                return false;
            }
            try {
                if (this._node == null) {
                    this._node = MAPPER.readTree(this._values.toString());
                }
                if (that._node == null) {
                    that._node = MAPPER.readTree(that._values.toString());
                }
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
            return this._node.equals(that._node);
        }
        return false;
    }

    public int hashCode() {
        if (this._values == null) {
            return 0;
        }
        return this._values.toString().hashCode();
    }

}

