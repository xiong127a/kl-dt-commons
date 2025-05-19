package com.zb.kl.kldtskeleton.parser.managers;

import com.zb.kl.kldtmetadata.metadata.DigitalSystemDefinition;
import com.zb.kl.kldtmetadata.metadata.annotations.KLDigitalSystem;
import com.zb.kl.kldtskeleton.parser.InternalDigitalSystemParser;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;
import java.util.List;

/**
 * 数字系统
 *
 * @author qianyue
 * @since 2024-04-15
 */
@Slf4j
@Component
public class InternalDigitalSystemManager extends InternalModelManager<String, DigitalSystemDefinition> {

    private static InternalDigitalSystemManager singleton;
    private final InternalDigitalSystemParser internalDigitalSystemParser;

    public InternalDigitalSystemManager(InternalDigitalSystemParser internalDigitalSystemParser) {
        this.internalDigitalSystemParser = internalDigitalSystemParser;
    }

    public static InternalDigitalSystemManager getInstance() {
        return getInstance(new InternalDigitalSystemParser());
    }

    public static synchronized InternalDigitalSystemManager getInstance(InternalDigitalSystemParser parser) {
        if (singleton == null) {
            singleton = new InternalDigitalSystemManager(parser);
            singleton.init();
        }
        return singleton;
    }

    @PostConstruct
    public void init() {
//        String packagePath = "com.zb.kl";
//        Reflections reflections = new Reflections(packagePath);
//        Set<Class<?>> set = reflections.getTypesAnnotatedWith(KLDigitalSystem.class, true);
//        for (Class<?> clazz : set) {
//            System.out.println("KLDigitalSystem annotation scanner => " + clazz.getName());
////            Class<AspectModel> aspectModel = (Class<AspectModel>) forClazz("com.zb.kl.kldtskeleton.skeleton.AspectModel");
//            DigitalSystemDefinition internalShape = parser.createInternalShape((Class<DigitalSystem>) clazz);
//            this.put(internalShape.getName(), internalShape);
//        }
        List<DigitalSystemDefinition> internalShapes = internalDigitalSystemParser.createInternalShapes(KLDigitalSystem.class);
        for (DigitalSystemDefinition def : internalShapes) {
            this.put(def.getCode(), def);
        }
    }


}
