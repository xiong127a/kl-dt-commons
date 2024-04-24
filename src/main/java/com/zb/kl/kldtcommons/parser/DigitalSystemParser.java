package com.zb.kl.kldtcommons.parser;

import com.zb.kl.kldtcommons.digital_system.definition.DigitalSystem;
import com.zb.kl.kldtcommons.metadata.*;
import com.zb.kl.kldtcommons.metadata.annotations.*;
import lombok.extern.slf4j.Slf4j;
import org.reflections.Reflections;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.util.*;

/**
 * 数字系统
 *
 * @author qianyue
 * @since 2024-04-15
 */
@Slf4j
@Component
public class DigitalSystemParser extends AnnotationParser<DigitalSystem, DigitalSystemDefinition> {

    public Map<String, DigitalSystemDefinition> cache = new HashMap<>();

    @Override
    public Map<String, DigitalSystemDefinition> getCacheMap() {
        return cache;
    }

    @Override
    public DigitalSystemDefinition getDocument() {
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

    @PostConstruct
    public void init() {
        String packagePath = "com.zb.kl";
        Reflections reflections = new Reflections(packagePath);
        Set<Class<?>> set = reflections.getTypesAnnotatedWith(KLDigitalSystem.class, true);
        for (Class<?> clazz : set) {
            System.out.println("KLDigitalSystem annotation scanner => " + clazz.getName());
//            Class<AspectModel> aspectModel = (Class<AspectModel>) forClazz("com.zb.kl.kldtcommons.skeleton.AspectModel");
            createInternalShape((Class<DigitalSystem>) clazz);
        }
    }

    @Override
    public void fillEventDefinition(DigitalSystemDefinition baseModelDocument, Class<? extends DigitalSystem> clazz) {
        KLEventDefinitions eventDefinitions = clazz.getAnnotation(KLEventDefinitions.class);
        if (Objects.isNull(eventDefinitions)) {
            return;
        }
        for (KLEventDefinition internalEventDefinition : eventDefinitions.events()) {

            EventDefinition eventDefinition = new EventDefinition();
            eventDefinition.setName(internalEventDefinition.name());
            eventDefinition.setDescription(internalEventDefinition.description());
            List<FieldDefinition> fields = new ArrayList<>();
            for (KLFieldDefinition internalFieldDefinition : internalEventDefinition.fields()) {
                FieldDefinition fieldDefinition = new FieldDefinition();
                fieldDefinition.setName(internalFieldDefinition.name());
                fieldDefinition.setDescription(internalFieldDefinition.description());
                fieldDefinition.setDataType(internalFieldDefinition.dataType());
                // TODO 扩展信息
                fieldDefinition.setOrder(internalFieldDefinition.ordinal());
                fields.add(fieldDefinition);
            }
            eventDefinition.setFields(fields);
            if (baseModelDocument.getEvents() == null) {
                baseModelDocument.setEvents(new ArrayList<>());
            }
            baseModelDocument.getEvents().add(eventDefinition);
        }
    }


}
