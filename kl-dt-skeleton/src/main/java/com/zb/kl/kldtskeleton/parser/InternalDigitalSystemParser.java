package com.zb.kl.kldtskeleton.parser;

import com.zb.kl.kldtmetadata.metadata.DigitalSystemDefinition;
import com.zb.kl.kldtmetadata.metadata.EventDefinition;
import com.zb.kl.kldtmetadata.metadata.annotations.KLDigitalSystem;
import com.zb.kl.kldtskeleton.digital_system.definition.DigitalSystem;
import lombok.extern.slf4j.Slf4j;
import org.reflections.Reflections;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 * 数字系统
 *
 * @author qianyue
 * @since 2024-04-15
 */
@Slf4j
@Component
public class InternalDigitalSystemParser extends AnnotationParser<DigitalSystem, DigitalSystemDefinition> {

    @Override
    public DigitalSystemDefinition createInternalShape(Class<DigitalSystem> entityClass) {
        KLDigitalSystem annotation = entityClass.getAnnotation(KLDigitalSystem.class);
        if (annotation == null) {
            return null;
        }
        DigitalSystemDefinition definition = super.createInternalShape(entityClass);
//        definition.setCode(definition.getId());
        return definition;
    }

    public List<DigitalSystemDefinition> createInternalShapes(Class<KLDigitalSystem> annotationClass, String packagePath) {
        Reflections reflections = new Reflections(packagePath);
        Set<Class<?>> set = reflections.getTypesAnnotatedWith(annotationClass, true);
        List<DigitalSystemDefinition> list = new ArrayList<>();
        for (Class<?> clazz : set) {
            System.out.println("KLDigitalSystem annotation scanner => " + clazz.getName());
            DigitalSystemDefinition internalShape = createInternalShape((Class<DigitalSystem>) clazz);
            list.add(internalShape);
        }
        return list;
    }

    public List<DigitalSystemDefinition> createInternalShapes(Class<KLDigitalSystem> annotationClass) {
        return createInternalShapes(annotationClass, "com.zb.kl.kldtconnector");
    }

    @Override
    public DigitalSystemDefinition getDefinition() {
        return new DigitalSystemDefinition();
    }

    @Override
    public String getName(Class<? extends DigitalSystem> clazz) {
        KLDigitalSystem klDigitalSystem = clazz.getAnnotation(KLDigitalSystem.class);
        if (Objects.isNull(klDigitalSystem)) {
            return null;
        }
        return klDigitalSystem.name();
    }

    @Override
    public String getCode(String code) {
        return "DS_" + code;
    }

    @Override
    public void fillEventDefinition(DigitalSystemDefinition baseModelDocument, Class<? extends DigitalSystem> clazz) {
        List<EventDefinition> eventDefinitionList = baseEventDefinition(clazz);
        if(eventDefinitionList == null){
            return;
        }
        if (baseModelDocument.getEvents() == null) {
            baseModelDocument.setEvents(new ArrayList<>());
        }
        baseModelDocument.setEvents(eventDefinitionList);
    }


}
