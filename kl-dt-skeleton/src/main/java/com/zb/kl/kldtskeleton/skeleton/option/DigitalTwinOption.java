package com.zb.kl.kldtskeleton.skeleton.option;

import com.zb.kl.kldtcommons.common.attr.AttrOption;
import com.zb.kl.kldtmetadata.metadata.EventDefinition;
import com.zb.kl.kldtskeleton.skeleton.BaseAspectModel;

import java.util.HashMap;
import java.util.Map;

public interface DigitalTwinOption {
    // 事件定义
    AttrOption<Map<String, EventDefinition>> EVENT_DEFINITION_MAP = AttrOption.valueOf("eventDefinitionMap");

    AttrOption<Map<String, BaseAspectModel>> baseAspectModelMAP = AttrOption.valueOf("BaseAspectModelMAP", new HashMap<>());

}
