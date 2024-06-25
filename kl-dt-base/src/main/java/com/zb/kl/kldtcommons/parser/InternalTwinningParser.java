package com.zb.kl.kldtcommons.parser;

import com.zb.kl.kldtcommons.metadata.PropertyBindingDefinition;
import com.zb.kl.kldtcommons.metadata.TwinningDefinition;
import com.zb.kl.kldtcommons.metadata.annotations.KLDigitalTwin;
import com.zb.kl.kldtcommons.metadata.annotations.KLPropertyBinding;
import com.zb.kl.kldtcommons.metadata.annotations.KLPropertyBindings;
import com.zb.kl.kldtcommons.skeleton.DigitalTwin;
import com.zb.kl.kldtcommons.types.ModelType;
import lombok.extern.slf4j.Slf4j;
import org.reflections.Reflections;
import org.springframework.stereotype.Component;
import java.util.*;

@Slf4j
@Component
public class InternalTwinningParser extends AnnotationParser<DigitalTwin, TwinningDefinition> {

    private static InternalTwinningParser singleton;

    public static void main(String[] args) {
//        TwinningParser twinningParser = new TwinningParser();
//        twinningParser.init();
//        System.out.println(JSONObject.toJSONString(twinningParser.twinningCache));

    }

    public static InternalTwinningParser getInstance() {
        if (singleton == null) {
            synchronized (InternalTwinningParser.class) {
                if (singleton == null) {
                    singleton = new InternalTwinningParser();
                }
            }
        }
        return singleton;
    }

    @Override
    public TwinningDefinition createInternalShape(Class<DigitalTwin> entityClass) {
        KLDigitalTwin annotation = entityClass.getAnnotation(KLDigitalTwin.class);
        if (annotation == null) {
            return null;
        }
        return super.createInternalShape(entityClass);
    }

    public List<TwinningDefinition> createInternalShapes(Class<KLDigitalTwin> annotationClass, String packagePath) {
        Reflections reflections = new Reflections(packagePath);
        Set<Class<?>> set = reflections.getTypesAnnotatedWith(annotationClass, true);
        List<TwinningDefinition> list = new ArrayList<>();
        for (Class<?> clazz : set) {
            System.out.println("KLDigitalTwin annotation scanner => " + clazz.getName());
            TwinningDefinition internalShape = createInternalShape((Class<DigitalTwin>) clazz);
            list.add(internalShape);
        }
        return list;
    }

    public List<TwinningDefinition> createInternalShapes(Class<KLDigitalTwin> annotationClass) {
        return createInternalShapes(annotationClass, "com.zb.kl.kldtcommons");
    }

    @Override
    public void fillParentId(TwinningDefinition document, Class<? extends DigitalTwin> clazz) {
        Class<?> superclass = clazz.getSuperclass();

        KLDigitalTwin annotation = superclass.getAnnotation(KLDigitalTwin.class);
        if (null != annotation) {
            document.setParentId(annotation.name());
        } else {
            log.error("内置孪生体类的父类不是孪生体定义！");
        }
        // 添加血缘
        if (ModelType.DigitalTwin.name().equalsIgnoreCase(document.getName())) {
            document.setLineages(ModelType.DigitalTwin.name());
            document.getEntityReferences().getLineages().add(ModelType.DigitalTwin.name());
        }
    }

    @Override
    public TwinningDefinition getDefinition() {
        return new TwinningDefinition();
    }

    /**
     * 填充属性绑定信息
     *
     * @param twinningDocument document
     * @param clazz            类class
     */
    @Override
    public void fillPropertyBinding(TwinningDefinition twinningDocument, Class<? extends DigitalTwin> clazz) {

        KLPropertyBindings bindingDefinitions = clazz.getAnnotation(KLPropertyBindings.class);
        if (Objects.isNull(bindingDefinitions)) {
            return;
        }
        for (KLPropertyBinding binding : bindingDefinitions.properties()) {

            PropertyBindingDefinition bindingDocument = new PropertyBindingDefinition();
            bindingDocument.setName(binding.name());
            bindingDocument.setCode(binding.name());
            bindingDocument.setDescription(binding.description());
            bindingDocument.setAspectId(binding.aspectID());
            twinningDocument.getPropertyBindings().add(bindingDocument);
        }

    }

    @Override
    public String getName(Class<? extends DigitalTwin> clazz) {
        KLDigitalTwin klAspectModel = clazz.getAnnotation(KLDigitalTwin.class);
        if (Objects.isNull(klAspectModel)) {
            return null;
        }
        return klAspectModel.name();
    }

}
