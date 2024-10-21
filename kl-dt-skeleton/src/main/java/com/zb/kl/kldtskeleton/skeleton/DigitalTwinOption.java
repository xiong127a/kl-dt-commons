package com.zb.kl.kldtskeleton.skeleton;

import com.zb.kl.kldtcommons.common.attr.AttrOption;
import com.zb.kl.kldtmetadata.metadata.EventDefinition;

import java.util.HashMap;
import java.util.Map;

public interface DigitalTwinOption {
    // 事件定义
    AttrOption<Map<String, EventDefinition>> EVENT_DEFINITION_MAP = AttrOption.valueOf("eventDefinitionMap");
}
