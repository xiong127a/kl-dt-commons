package com.zb.kl.kldtskeleton.parser.managers;

import com.zb.kl.kldtmetadata.metadata.ResourceDefinition;
import com.zb.kl.kldtmetadata.metadata.annotations.KLResources;
import com.zb.kl.kldtskeleton.parser.InternalResourceParser;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

@Slf4j
public class InternalResourceManager extends InternalModelManager<String, ResourceDefinition> {

    private static InternalResourceManager singleton;
    private final InternalResourceParser internalResourceParser;


    public InternalResourceManager(InternalResourceParser internalResourceParser) {
        this.internalResourceParser = internalResourceParser;
    }

    public static InternalResourceManager getInstance() {
        return getInstance(new InternalResourceParser());
    }

    public static synchronized InternalResourceManager getInstance(InternalResourceParser internalResourceParser) {
        if (singleton == null) {
            singleton = new InternalResourceManager(internalResourceParser);
            singleton.init();
        }
        return singleton;
    }

    public void init() {
//        Class<ResourceModel> resourceModel = (Class<ResourceModel>) forClazz("com.zb.kl.kldtskeleton.skeleton.ResourceModel");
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

//    public static void main(String[] args) {
//        InternalResourceManager internalResourceManager = InternalResourceManager.getInstance();
//        internalResourceManager.init();
//    }


}
