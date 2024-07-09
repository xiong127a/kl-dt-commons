package com.zb.kl.kldtmetadata.types.basictypes;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.zb.kl.kldtmetadata.metadata.FieldDefinition;
import com.zb.kl.kldtmetadata.types.DataSet;
import com.zb.kl.kldtmetadata.types.DataType;
import com.zb.kl.kldtmetadata.types.collections.KVCollection;
import com.zb.kl.kldtmetadata.utils.JSONUtilities;
import org.apache.commons.lang3.StringUtils;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.Iterator;
import java.util.Map;

public final class BasicJSON implements IBasicType<BasicJSON, JSONObject>, Cloneable {

    private static final ObjectMapper MAPPER = new ObjectMapper();
    private transient JSONObject _values = JSONUtilities.createJSON();
    private transient JsonNode _node;

    public BasicJSON() {
    }

    public BasicJSON(JSONObject values) {
        this._values = values;
    }

    public static BasicJSON convertFromObject(Object data) throws Exception {
        if (data instanceof JSONObject) {
            return new BasicJSON((JSONObject) data);
        }
        if (data instanceof JSONArray) {
            return new BasicJSON(JSONUtilities.wrapJSONArray((JSONArray) data));
        }
        if (data instanceof DataSet it) {
            JSONObject jsonObject = JSONUtilities.createJSON();
            if (it.getRowCount() > 0) {
                KVCollection values = it.getRow(0);

                for (FieldDefinition field : it.getDataSchema().getFields()) {

                    String fieldName = field.getName();
                    Object value = values.getValue(fieldName);
                    if (null == value) {
                        continue;
                    }

                    jsonObject.put(fieldName, value);
                }
            }
            return new BasicJSON(jsonObject);
        }
        if (data instanceof KVCollection kvCollection) {
            JSONObject jsonObject = JSONUtilities.createJSON();
            for (Object key : kvCollection.keySet()) {
                if (!(key instanceof String keyStr)) {
                    continue;
                }
                Object value = kvCollection.getValue(keyStr);
                if (null == value) {
                    continue;
                }

                jsonObject.put(keyStr, value);
                //jsonObject.put((String) key, KVCollection.toJSON((String) key, options));
            }
            return new BasicJSON(jsonObject);
        }
        if (data instanceof Map map) {
            JSONObject jsonObject = JSONUtilities.createJSON();
            for (Object key : map.keySet()) {
                if (!(key instanceof String)) {
                    continue;
                }
                jsonObject.put((String) key, map.get(key));
            }
            return new BasicJSON(jsonObject);
        }
        if (data instanceof String) {
            if (StringUtils.isBlank((String) data)) {
                return new BasicJSON();
            }
            return new BasicJSON(JSONUtilities.readJSON((String) data));
        }

        DataType.generateConversionException(data, DataType.JSON);
        return null;
    }

    public static JSONObject deepClone(JSONObject jsonObject) throws JSONException {
        return (JSONObject) BasicJSON.deepJsonClone(jsonObject);
    }

    private static Object deepJsonClone(Object object) throws JSONException {
        if (object instanceof JSONObject origJsonObject) {
            JSONObject newJsonObject = new JSONObject();
            Iterator<String> keys = origJsonObject.keys();
            while (keys.hasNext()) {
                String key;
                Object value = origJsonObject.opt(key = keys.next());
                newJsonObject.put(key, value != null ? BasicJSON.deepJsonClone(value) : JSONObject.NULL);
            }
            return newJsonObject;
        }
        if (object instanceof JSONArray origJsonArray) {
            JSONArray newJsonArray = new JSONArray();
            int length = origJsonArray.length();
            for (int ii = 0; ii < length; ++ii) {
                newJsonArray.put(BasicJSON.deepJsonClone(origJsonArray.opt(ii)));
            }
            return newJsonArray;
        }
        return object;
    }

    @Override
    public DataType getDataType() {
        return DataType.JSON;
    }

    @Override
    public JSONObject getValue() {
        return this._values;
    }

    @Override
    public void setValue(JSONObject value) {
        this._values = value;
        this._node = null;
    }

    public int compareTo(Object value) {
        return this.compare(this.getValue(), (JSONObject) value);
    }

    @Override
    public int compare(BasicJSON v1, BasicJSON v2) {
        return this.compare(v1.getValue(), v2.getValue());
    }

    public int compare(JSONObject v1, JSONObject v2) {
        int result = -1;
        if (v1 != null && v2 != null) {
            JsonNode tree2;
            JsonNode tree1 = JSONUtilities.convertJSONObject(v1);
            if (tree1.equals((tree2 = JSONUtilities.convertJSONObject(v2)))) {
                result = 0;
            }
        } else if (v1 == null && v2 == null) {
            result = 0;
        }
        return result;
    }

    public BasicJSON clone() {
        try {
            return new BasicJSON(this._values != null ? BasicJSON.deepClone(this._values) : null);
        } catch (JSONException e) {
            return this;
        }
    }

    @Override
    public String getStringValue() {
        try {
            return this._values != null ? JSONUtilities.writeJSON(this._values) : "{}";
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

    @Override
    public void setSerializedValue(JSONObject var1) {
        this._values = var1;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj instanceof BasicJSON that) {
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

