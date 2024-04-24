package com.zb.kl.kldtcommons.parser;

import com.alibaba.fastjson.JSONObject;
import com.zb.kl.kldtcommons.metadata.*;
import com.zb.kl.kldtcommons.metadata.annotations.*;
import com.zb.kl.kldtcommons.skeleton.AspectModel;
import lombok.extern.slf4j.Slf4j;
import org.reflections.Reflections;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.util.*;

@Slf4j
@Component
public class AspectParser extends AnnotationParser<AspectModel, AspectDefinition> {
    public Map<String, AspectDefinition> aspectModelCache = new HashMap<>();


    private static AspectParser singleton;


    public static void main(String[] args) {
        AspectParser aspectParser = new AspectParser();
        aspectParser.init();
        System.out.println(JSONObject.toJSONString(aspectParser.aspectModelCache));

    }


    public static AspectParser getInstance() {
        if (singleton == null) {
            synchronized (AspectParser.class) {
                if (singleton == null) {
                    singleton = new AspectParser();
                }
            }
        }
        return singleton;
    }

    @PostConstruct
    public void init() {
        String packagePath = "com.zb.kl";
        Reflections reflections = new Reflections(packagePath);
        Set<Class<?>> set = reflections.getTypesAnnotatedWith(KLAspectModel.class, true);
        for (Class<?> clazz : set) {
            System.out.println("KLAspectModel annotation scanner => " + clazz.getName());
//            Class<AspectModel> aspectModel = (Class<AspectModel>) forClazz("com.zb.kl.kldtcommons.skeleton.AspectModel");
            createInternalShape((Class<AspectModel>) clazz);
        }

        // 初始化内置数字模型
        initBuild();

//        Class<AspectModel> aspectModel1 = (Class<AspectModel>) forClazz("com.zb.kldtdemo.common.skeleton.AspectModel1");
//        createInternalShape(aspectModel1);
    }

    @Override
    public Map<String, AspectDefinition> getCacheMap() {
        return aspectModelCache;
    }

    @Override
    public AspectDefinition getDocument() {
        return new AspectDefinition();
    }

    @Override
    public String getName(Class<? extends AspectModel> clazz) {
        KLAspectModel klAspectModel = clazz.getAnnotation(KLAspectModel.class);
        if (Objects.isNull(klAspectModel)) {
            return null;
        }
        return klAspectModel.name();
    }

    public void initBuild() {
        for (String key : getCacheMap().keySet()) {
            AspectDefinition aspectDefinition = getCacheMap().get(key);
            aspectDefinition = this.builtinBuild(aspectDefinition);
            getCacheMap().put(key, aspectDefinition);
        }
    }

    public AspectDefinition builtinBuild(AspectDefinition currentDefinition) {
        AspectDefinition baseDefinition = this.getCacheMap().get("AspectModel");
        return currentDefinition.build(baseDefinition);
    }

    @Override
    public void fillSubscriptionDefinition(AspectDefinition baseModelDocument, Class<? extends AspectModel> clazz) {
        KLSubscriptionDefinitions subscriptionDefinitions = clazz.getAnnotation(KLSubscriptionDefinitions.class);
        if (Objects.isNull(subscriptionDefinitions)) {
            return;
        }
        for (KLSubscriptionDefinition internalSubscriptionDefinition : subscriptionDefinitions.subscriptions()) {
            SubscriptionDefinition subscriptionDefinition = new SubscriptionDefinition();
            subscriptionDefinition.setName(internalSubscriptionDefinition.name());
            subscriptionDefinition.setDescription(internalSubscriptionDefinition.description());
            subscriptionDefinition.setSourceEntity(internalSubscriptionDefinition.sourceEntity());
            subscriptionDefinition.setSourceType(internalSubscriptionDefinition.sourceType());
            subscriptionDefinition.setEventName(internalSubscriptionDefinition.eventName());
            subscriptionDefinition.setHandler(internalSubscriptionDefinition.handler());
            baseModelDocument.getSubscriptions().add(subscriptionDefinition);
        }
    }
}
