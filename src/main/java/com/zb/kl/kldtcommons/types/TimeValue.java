package com.zb.kl.kldtcommons.types;

import com.zb.kl.kldtcommons.types.basictypes.IBasicType;
import lombok.Data;

@Data
public class TimeValue implements Cloneable {
    private IBasicType value;
    private Long timestamp;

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
