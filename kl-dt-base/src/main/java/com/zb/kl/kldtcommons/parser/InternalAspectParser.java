package com.zb.kl.kldtcommons.parser;

import com.zb.kl.kldtcommons.metadata.*;
import com.zb.kl.kldtcommons.metadata.annotations.*;
import com.zb.kl.kldtcommons.skeleton.AspectModel;
import lombok.extern.slf4j.Slf4j;
import org.reflections.Reflections;
import org.springframework.stereotype.Component;

import java.util.*;

@Slf4j
@Component
public class InternalAspectParser extends AnnotationParser<AspectModel, AspectDefinition> {
    public Map<String, AspectDefinition> aspectModelCache = new HashMap<>();


    private static InternalAspectParser singleton;

    public static InternalAspectParser getInstance() {
        if (singleton == null) {
            synchronized (InternalAspectParser.class) {
                if (singleton == null) {
                    singleton = new InternalAspectParser();
                }
            }
        }
        return singleton;
    }

    @Override
    public AspectDefinition createInternalShape(Class<AspectModel> entityClass) {
        KLAspectModel annotation = entityClass.getAnnotation(KLAspectModel.class);
        if (annotation == null) {
            return null;
        }
        return super.createInternalShape(entityClass);
    }

    public List<AspectDefinition> createInternalShapes(Class<KLAspectModel> annotationClass, String packagePath) {
        Reflections reflections = new Reflections(packagePath);
        Set<Class<?>> set = reflections.getTypesAnnotatedWith(annotationClass, true);
        List<AspectDefinition> list = new ArrayList<>();
        for (Class<?> clazz : set) {
            System.out.println("KLAspectModel annotation scanner => " + clazz.getName());
            AspectDefinition internalShape = createInternalShape((Class<AspectModel>) clazz);
            list.add(internalShape);
        }
        return list;
    }

    public List<AspectDefinition> createInternalShapes(Class<KLAspectModel> annotationClass) {
        return createInternalShapes(annotationClass, "com.zb.kl");
    }

    @Override
    public AspectDefinition getDefinition() {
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

    @Override
    public void fillSubscriptionDefinition(AspectDefinition baseModelDocument, Class<? extends AspectModel> clazz) {
        KLSubscriptionDefinitions subscriptionDefinitions = clazz.getAnnotation(KLSubscriptionDefinitions.class);
        if (Objects.isNull(subscriptionDefinitions)) {
            return;
        }
        for (KLSubscriptionDefinition internalSubscriptionDefinition : subscriptionDefinitions.subscriptions()) {
            SubscriptionDefinition subscriptionDefinition = new SubscriptionDefinition();
            subscriptionDefinition.setName(internalSubscriptionDefinition.name());
            subscriptionDefinition.setCode(internalSubscriptionDefinition.name());
            subscriptionDefinition.setDescription(internalSubscriptionDefinition.description());
            subscriptionDefinition.setSourceEntity(internalSubscriptionDefinition.sourceEntity());
            subscriptionDefinition.setSourceType(internalSubscriptionDefinition.sourceType());
            subscriptionDefinition.setEventName(internalSubscriptionDefinition.eventName());
            subscriptionDefinition.setHandler(internalSubscriptionDefinition.handler());
            baseModelDocument.getSubscriptions().add(subscriptionDefinition);
        }
    }
}
