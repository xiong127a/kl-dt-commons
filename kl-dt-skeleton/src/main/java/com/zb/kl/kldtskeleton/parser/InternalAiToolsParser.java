package com.zb.kl.kldtskeleton.parser;

import com.zb.kl.kldtmetadata.metadata.AiToolsDefinition;
import com.zb.kl.kldtmetadata.metadata.annotations.KLAiTools;
import com.zb.kl.kldtskeleton.skeleton.AiToolsModel;
import lombok.extern.slf4j.Slf4j;
import org.reflections.Reflections;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * AI工具服务解析器
 */
@Slf4j
public class InternalAiToolsParser extends AnnotationParser<AiToolsModel, AiToolsDefinition> {

    private static InternalAiToolsParser singleton;

    public static synchronized InternalAiToolsParser getInstance() {
        if (singleton == null) {
            singleton = new InternalAiToolsParser();
        }
        return singleton;
    }

    @Override
    public AiToolsDefinition createInternalShape(Class<AiToolsModel> entityClass) {
        KLAiTools annotation = entityClass.getAnnotation(KLAiTools.class);
        if (annotation == null) {
            return null;
        }
        AiToolsDefinition def = super.createInternalShape(entityClass);
        def.setId(annotation.name());
        def.setName(annotation.name());
        def.setCode(annotation.name());
        def.setDescription(annotation.description());

        return def;
    }

    public List<AiToolsDefinition> createInternalShapes(Class<KLAiTools> annotationClass, String packagePath) {
        Reflections reflections = new Reflections(packagePath);
        Set<Class<?>> set = reflections.getTypesAnnotatedWith(annotationClass, true);
        List<AiToolsDefinition> list = new ArrayList<>();
        for (Class<?> clazz : set) {
            System.out.println("KLAiTools annotation scanner => " + clazz.getName());
            AiToolsDefinition internalShape = createInternalShape((Class<AiToolsModel>) clazz);
            list.add(internalShape);
        }
        return list;
    }

    public List<AiToolsDefinition> createInternalShapes(Class<KLAiTools> annotationClass) {
        return createInternalShapes(annotationClass, "com.zb.kl.kldtskeleton");
    }

    @Override
    public AiToolsDefinition getDefinition() {
        return new AiToolsDefinition();
    }


    @Override
    public String getName(Class<? extends AiToolsModel> clazz) {
        return clazz.getSimpleName();
    }


}
