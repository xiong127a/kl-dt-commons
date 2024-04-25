package com.zb.kl.kldtcommons.parser.managers;

import com.zb.kl.kldtcommons.metadata.*;
import com.zb.kl.kldtcommons.metadata.annotations.*;
import com.zb.kl.kldtcommons.parser.InternalDigitalSystemParser;
import lombok.extern.slf4j.Slf4j;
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
public class InternalDigitalSystemManager extends InternalModelManager<String, DigitalSystemDefinition> {

    private final InternalDigitalSystemParser internalDigitalSystemParser;

    public InternalDigitalSystemManager(InternalDigitalSystemParser internalDigitalSystemParser) {
        this.internalDigitalSystemParser = internalDigitalSystemParser;
    }

    @PostConstruct
    public void init() {
//        String packagePath = "com.zb.kl";
//        Reflections reflections = new Reflections(packagePath);
//        Set<Class<?>> set = reflections.getTypesAnnotatedWith(KLDigitalSystem.class, true);
//        for (Class<?> clazz : set) {
//            System.out.println("KLDigitalSystem annotation scanner => " + clazz.getName());
////            Class<AspectModel> aspectModel = (Class<AspectModel>) forClazz("com.zb.kl.kldtcommons.skeleton.AspectModel");
//            DigitalSystemDefinition internalShape = parser.createInternalShape((Class<DigitalSystem>) clazz);
//            this.put(internalShape.getName(), internalShape);
//        }
        List<DigitalSystemDefinition> internalShapes = internalDigitalSystemParser.createInternalShapes(KLDigitalSystem.class);
        for (DigitalSystemDefinition def : internalShapes) {
            this.put(def.getName(), def);
        }
    }




}
