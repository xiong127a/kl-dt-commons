package com.zb.kl.kldtcommons.metadata;

import com.zb.kl.kldtcommons.types.BaseObject;
import com.zb.kl.kldtcommons.types.EventType;

import java.util.ArrayList;
import java.util.List;

/**
 * 事件定义
 *
 * @author qianyue
 * @since 2024-04-15
 */
public class EventDefinition extends BaseObject {

    private EventType eventType = EventType.UNKNOWN;

    private List<FieldDefinition> fields;

    public EventType getEventType() {
        return eventType;
    }

    public void setEventType(EventType eventType) {
        this.eventType = eventType;
    }

    public List<FieldDefinition> getFields() {
        return fields;
    }

    public void setFields(List<FieldDefinition> fields) {
        this.fields = fields;
    }
}
