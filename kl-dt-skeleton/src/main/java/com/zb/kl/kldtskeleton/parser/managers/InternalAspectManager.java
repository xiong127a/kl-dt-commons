package com.zb.kl.kldtskeleton.parser.managers;

import com.zb.kl.kldtmetadata.metadata.AspectDefinition;
import com.zb.kl.kldtmetadata.metadata.annotations.KLAspectModel;
import com.zb.kl.kldtmetadata.types.AspectType;
import com.zb.kl.kldtmetadata.types.ModelType;
import com.zb.kl.kldtskeleton.parser.InternalAspectParser;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;
import java.util.List;

@Slf4j
@Component
public class InternalAspectManager extends InternalModelManager<String, AspectDefinition> {

    private static InternalAspectManager singleton;
    private final InternalAspectParser internalAspectParser;

    public InternalAspectManager(InternalAspectParser internalAspectParser) {
        this.internalAspectParser = internalAspectParser;
    }

    public static InternalAspectManager getInstance() {
        return getInstance(new InternalAspectParser());
    }

    public static synchronized InternalAspectManager getInstance(InternalAspectParser parser) {
        if (singleton == null) {
            singleton = new InternalAspectManager(parser);
            singleton.init();
        }
        return singleton;
    }

    @PostConstruct
    public void init() {
//        String packagePath = "com.zb.kl";
//        Reflections reflections = new Reflections(packagePath);
//        Set<Class<?>> set = reflections.getTypesAnnotatedWith(KLAspectModel.class, true);
//        for (Class<?> clazz : set) {
//            System.out.println("KLAspectModel annotation scanner => " + clazz.getName());
////            Class<AspectModel> aspectModel = (Class<AspectModel>) forClazz("com.zb.kl.kldtskeleton.skeleton.AspectModel");
//            AspectDefinition internalShape = parser.createInternalShape((Class<AspectModel>) clazz);
//            this.put(internalShape.getName(), internalShape);
//        }
        List<AspectDefinition> internalShapes = internalAspectParser.createInternalShapes(KLAspectModel.class);
        for (AspectDefinition def : internalShapes) {
            this.put(def.getCode(), def);
        }

        // 初始化内置数字模型
        initBuild();

//        Class<AspectModel> aspectModel1 = (Class<AspectModel>) forClazz("com.zb.kldtdemo.common.skeleton.AspectModel1");
//        createInternalShape(aspectModel1);
    }

    public void initBuild() {
        for (String key : this.keySet()) {
            AspectDefinition aspectDefinition = this.get(key);
            if (AspectType.isGeneral(aspectDefinition.getCategory()) && !ModelType.AspectModel.name().equals(key)) {
                aspectDefinition = this.builtinBuild(aspectDefinition);
                this.put(key, aspectDefinition);
            }
        }
    }

    public AspectDefinition builtinBuild(AspectDefinition currentDefinition) {
        AspectDefinition baseDefinition = this.get("AspectModel");
        return currentDefinition.build(baseDefinition);
    }
}
