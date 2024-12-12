package com.zb.kl.kldtskeleton.skeleton.option;

import com.zb.kl.kldtcommons.common.attr.AttrOption;
import com.zb.kl.kldtmetadata.metadata.PropertyDefinition;
import com.zb.kl.kldtmetadata.metadata.ServiceDefinition;
import com.zb.kl.kldtmetadata.metadata.ServiceImplementationDefinition;
import com.zb.kl.kldtskeleton.handlers.IServiceHandler;
import com.zb.kl.kldtskeleton.skeleton.AspectProperty;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @Author: wyt
 * @CreateTime: 2024-12-04  16:04
 * @Description: TODO
 */
public interface ModelOption {
    AttrOption<Map<String, PropertyDefinition>> propertyDefinitionMap = AttrOption.valueOf("propertyDefinitionMap");
    AttrOption<Map<String, ServiceDefinition>> serviceDefinitionsMap = AttrOption.valueOf("serviceDefinitionsMap");
    AttrOption<Map<String, ServiceImplementationDefinition>> serviceImplDefMap = AttrOption.valueOf("serviceImplDefMap");
    AttrOption<Map<String, LinkedHashMap<String, AspectProperty>>> propertyCollection = AttrOption.valueOf("propertyCollection", new ConcurrentHashMap<>());
    AttrOption<Map<String, IServiceHandler>> serviceHandlerCollection = AttrOption.valueOf("serviceHandlerCollection");
}
