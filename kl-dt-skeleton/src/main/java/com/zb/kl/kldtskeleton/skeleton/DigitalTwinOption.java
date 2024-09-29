package com.zb.kl.kldtskeleton.skeleton;

import com.zb.kl.kldtcommons.common.attr.AttrOption;
import com.zb.kl.kldtmetadata.metadata.EventDefinition;
import com.zb.kl.kldtskeleton.event.IEventProvider;

import java.util.HashMap;
import java.util.Map;

public interface DigitalTwinOption {
    // 事件定义
    AttrOption<Map<String, EventDefinition>> EVENT_DEFINITION_MAP = AttrOption.valueOf("eventDefinitionMap");
    // 事件接口
    AttrOption<Map<String, IEventProvider>> EVENT_OPTION = AttrOption.valueOf("eventOption", new HashMap<>());
}
