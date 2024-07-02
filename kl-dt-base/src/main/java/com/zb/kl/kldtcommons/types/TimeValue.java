package com.zb.kl.kldtcommons.types;

import com.zb.kl.kldtcommons.common.utils.JSONUtilities;
import com.zb.kl.kldtcommons.types.basictypes.IBasicType;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;
import org.json.JSONObject;

@Data
public class TimeValue implements Cloneable {
    private IBasicType value;
    private Long timestamp;
    private static final String TIMESTAMP_FILED= "timestamp";

    public TimeValue() {
    }

    public TimeValue(Long timestamp, IBasicType value) {
        this.timestamp = timestamp;
        this.value = value;
    }

    public String getStringTime() {
        return timestamp == null ? null : String.valueOf(timestamp);
    }

    public String getStringValue() {
        return value == null || value.getValue() == null ? null : value.getStringValue();
    }

    public String serialize() {
        JSONObject val = new JSONObject();
        val.put("value", getStringValue());
        val.put(TIMESTAMP_FILED, getStringTime());

        return JSONUtilities.writeJSON(val);
    }

    public static TimeValue deserialize(String jsonStr, String valType) throws Exception {

        if (StringUtils.isBlank(valType)) {

            return deserialize(jsonStr, DataType.STRING);
        }

        return deserialize(jsonStr, DataType.lookup(valType));
    }


    public static TimeValue deserialize(String jsonStr, DataType valType) throws Exception {

        TimeValue result = new TimeValue();
        if (StringUtils.isBlank(jsonStr)) {
            return result;
        }

        JSONObject jsonObject = JSONUtilities.readJSON(jsonStr);
        if (!jsonObject.isEmpty()) {
            Object value = jsonObject.get("value");
            result.value = DataType.convertToPrimitive(value, valType);

            if (jsonObject.has(TIMESTAMP_FILED)) {
                result.timestamp = Long.parseLong(jsonObject.getString(TIMESTAMP_FILED));
            }
        }

        return result;
    }

    @Override
    public TimeValue clone() {
        TimeValue clone;

        try {
            clone = (TimeValue) super.clone();
        } catch (Exception ex) {
            clone = new TimeValue();
        }

        clone.setTimestamp(this.timestamp);
        if (this.value != null) {
            clone.setValue(this.value.clone());
        }

        return clone;
    }

    @Override
    public String toString() {
        return "timestamp: " + (timestamp == null ? "NULL" : timestamp)
                + "; value: " + (value == null ? "NULL" : value.toString());
    }
}
