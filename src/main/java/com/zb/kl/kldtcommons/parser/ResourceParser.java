package com.zb.kl.kldtcommons.parser;

import com.alibaba.fastjson.JSONObject;
import com.zb.kl.kldtcommons.metadata.ResourceDefinition;
import com.zb.kl.kldtcommons.skeleton.ResourceModel;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

@Slf4j
@Component
public class ResourceParser extends AnnotationParser<ResourceModel, ResourceDefinition> {
    public Map<String, ResourceDefinition> resourceModelCache = new HashMap<>();


    private static ResourceParser singleton;


    public static void main(String[] args) {
        ResourceParser resourceParser = new ResourceParser();
        resourceParser.init();
        System.out.println(JSONObject.toJSONString(resourceParser.resourceModelCache));

    }


    public static ResourceParser getInstance() {
        if (singleton == null) {
            synchronized (ResourceParser.class) {
                if (singleton == null) {
                    singleton = new ResourceParser();
                }
            }
        }
        return singleton;
    }

    public void init() {
        Class<ResourceModel> resourceModel = (Class<ResourceModel>) forClazz("com.zb.kl.kldtcommons.resource.DataSetUtils");
        createInternalShape(resourceModel);
//        Class<AspectModel> aspectModel1 = (Class<AspectModel>) forClazz("com.zb.kldtdemo.common.skeleton.AspectModel1");
//        createInternalShape(aspectModel1);
    }

    @Override
    public Map<String, ResourceDefinition> getCacheMap() {
        return resourceModelCache;
    }

    @Override
    public ResourceDefinition getDocument() {
        return new ResourceDefinition();
    }


    @Override
    public String getName(Class<? extends ResourceModel> clazz) {
        return clazz.getName();
    }


}
