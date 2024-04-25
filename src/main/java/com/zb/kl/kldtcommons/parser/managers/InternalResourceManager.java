package com.zb.kl.kldtcommons.parser.managers;

import com.zb.kl.kldtcommons.metadata.ResourceDefinition;
import com.zb.kl.kldtcommons.metadata.annotations.KLResources;
import com.zb.kl.kldtcommons.parser.InternalResourceParser;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;

@Slf4j
@Component
public class InternalResourceManager extends InternalModelManager<String, ResourceDefinition> {

    private final InternalResourceParser internalResourceParser;

    public InternalResourceManager(InternalResourceParser internalResourceParser) {
        this.internalResourceParser = internalResourceParser;
    }


    private static InternalResourceManager singleton;
    public static InternalResourceManager getInstance() {
        return getInstance(new InternalResourceParser());
    }

    public static InternalResourceManager getInstance(InternalResourceParser internalResourceParser) {
        if (singleton == null) {
            synchronized (InternalResourceManager.class) {
                if (singleton == null) {
                    singleton = new InternalResourceManager(internalResourceParser);
                    singleton.init();
                }
            }
        }
        return singleton;
    }

    public void init() {
//        Class<ResourceModel> resourceModel = (Class<ResourceModel>) forClazz("com.zb.kl.kldtcommons.skeleton.ResourceModel");
////        createInternalShape(resourceModel);
//        String packagePath = "com.zb.kl.kldtcommons.resource";
//        Reflections reflections = new Reflections(packagePath);
//        Set<Class<? extends ResourceModel>> subClasses = reflections.getSubTypesOf(resourceModel);
//        for (Class<? extends ResourceModel> clazz : subClasses) {
//            createInternalShape((Class<ResourceModel>) clazz);
//        }
//        System.out.println(resourceModelCache);

        List<ResourceDefinition> internalShapes = internalResourceParser.createInternalShapes(KLResources.class);
        for (ResourceDefinition def : internalShapes) {
            this.put(def.getName(), def);
        }
    }



}
