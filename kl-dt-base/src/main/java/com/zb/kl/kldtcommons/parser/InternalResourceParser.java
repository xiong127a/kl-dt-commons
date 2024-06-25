package com.zb.kl.kldtcommons.parser;

import com.zb.kl.kldtcommons.metadata.ResourceDefinition;
import com.zb.kl.kldtcommons.metadata.annotations.KLResources;
import com.zb.kl.kldtcommons.skeleton.ResourceModel;
import lombok.extern.slf4j.Slf4j;
import org.reflections.Reflections;

import java.util.*;

@Slf4j
public class InternalResourceParser extends AnnotationParser<ResourceModel, ResourceDefinition> {

    private static InternalResourceParser singleton;
    public static InternalResourceParser getInstance() {
        if (singleton == null) {
            synchronized (InternalResourceParser.class) {
                if (singleton == null) {
                    singleton = new InternalResourceParser();
                }
            }
        }
        return singleton;
    }

    @Override
    public ResourceDefinition createInternalShape(Class<ResourceModel> entityClass) {
        KLResources annotation = entityClass.getAnnotation(KLResources.class);
        if (annotation == null) {
            return null;
        }
        ResourceDefinition def = super.createInternalShape(entityClass);
        def.setId(annotation.name());
        def.setName(annotation.name());
        def.setCode(annotation.name());
        def.setDescription(annotation.description());

        return def;
    }

    public List<ResourceDefinition> createInternalShapes(Class<KLResources> annotationClass, String packagePath) {
        Reflections reflections = new Reflections(packagePath);
        Set<Class<?>> set = reflections.getTypesAnnotatedWith(annotationClass, true);
        List<ResourceDefinition> list = new ArrayList<>();
        for (Class<?> clazz : set) {
            System.out.println("KLResource annotation scanner => " + clazz.getName());
            ResourceDefinition internalShape = createInternalShape((Class<ResourceModel>) clazz);
            list.add(internalShape);
        }
        return list;
    }

    public List<ResourceDefinition> createInternalShapes(Class<KLResources> annotationClass) {
        return createInternalShapes(annotationClass, "com.zb.kl.kldtcommons");
    }

    @Override
    public ResourceDefinition getDefinition() {
        return new ResourceDefinition();
    }


    @Override
    public String getName(Class<? extends ResourceModel> clazz) {
        return clazz.getSimpleName();
    }


}
