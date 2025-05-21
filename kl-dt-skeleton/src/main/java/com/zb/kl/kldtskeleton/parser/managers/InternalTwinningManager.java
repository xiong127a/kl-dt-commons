package com.zb.kl.kldtskeleton.parser.managers;

import cn.hutool.core.util.StrUtil;
import com.zb.kl.kldtmetadata.metadata.TwinningDefinition;
import com.zb.kl.kldtmetadata.metadata.annotations.KLDigitalTwin;
import com.zb.kl.kldtmetadata.types.ModelType;
import com.zb.kl.kldtskeleton.parser.InternalTwinningParser;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 内置孪生体模型定义管理
 */
@Slf4j
@Component
public class InternalTwinningManager extends InternalModelManager<String, TwinningDefinition> {

    private static InternalTwinningManager singleton;
    private final InternalTwinningParser internalTwinningParser;

    public InternalTwinningManager(InternalTwinningParser internalTwinningParser) {
        this.internalTwinningParser = internalTwinningParser;
    }

    public static InternalTwinningManager getInstance() {
        return getInstance(new InternalTwinningParser());
    }

    public static synchronized InternalTwinningManager getInstance(InternalTwinningParser parser) {
        if (singleton == null) {
            singleton = new InternalTwinningManager(parser);
            singleton.init();
        }
        return singleton;
    }

    public static void main(String[] args) {
        InternalTwinningManager manager = InternalTwinningManager.getInstance();
        System.out.println(manager.getCacheMap());
    }


    @PostConstruct
    public void init() {
//        String packagePath = "com.zb.kl";
//        Reflections reflections = new Reflections(packagePath);
//        Set<Class<?>> set = reflections.getTypesAnnotatedWith(KLDigitalTwin.class, true);
//        for (Class<?> clazz : set) {
//            System.out.println("KLDigitalTwin annotation scanner => " + clazz.getName());
//            TwinningDefinition internalShape = parser.createInternalShape((Class<DigitalTwin>) clazz);
//            this.put(internalShape.getName(), internalShape);
//        }
        List<TwinningDefinition> internalShapes = internalTwinningParser.createInternalShapes(KLDigitalTwin.class);
        for (TwinningDefinition def : internalShapes) {
            this.put(def.getCode(), def);
            this.put(def.getId(), def);
        }
        // 内置孪生体模型全部构建并缓存
        Map<String, TwinningDefinition> postBuildMap = new HashMap<>();
        postBuildMap.put(ModelType.DigitalTwin.name(), internalCache.get(ModelType.DigitalTwin.name()));
        initBuild(internalCache, postBuildMap);
        internalCache = postBuildMap;
        System.out.println("-----------------------------------123456");

//        Class<DigitalTwin> twinningModel = (Class<DigitalTwin>) forClazz("com.zb.kl.kldtskeleton.skeleton.DigitalTwin");
//        createInternalShape(twinningModel);
//        Class<DigitalTwin> aspectModel1 = (Class<DigitalTwin>) forClazz("com.zb.kl.kldtskeleton.skeleton.DigitalTwin1");
//        createInternalShape(aspectModel1);
    }

    public void initBuild(Map<String, TwinningDefinition> notBuildMap, Map<String, TwinningDefinition> postBuildMap) {
        if (notBuildMap.isEmpty()) {
            return;
        }
        Map<String, TwinningDefinition> notBuildMapTemp = new HashMap<>();
        for (String key : notBuildMap.keySet()) {
            if (ModelType.DigitalTwin.name().equalsIgnoreCase(key)) {
                continue;
            }
            TwinningDefinition twinningDefinition = notBuildMap.get(key);
            if ("AIAgent".equals(twinningDefinition.getCode())) {
                System.out.println(twinningDefinition.getCode());
            }
            TwinningDefinition postBuildDefinition = postBuildMap.get(twinningDefinition.getParentId());
            if (postBuildDefinition == null) {
                notBuildMapTemp.put(key, twinningDefinition);
            } else {
                postBuildMap.put(key, this.builtinBuild(twinningDefinition));
                internalCache = postBuildMap;
            }
        }
        initBuild(notBuildMapTemp, postBuildMap);
    }

    /**
     * 内置孪生体模型构建
     * @param currentDefinition 当前孪生体模型
     * @return 构建后的孪生体模型
     */
    public TwinningDefinition builtinBuild(TwinningDefinition currentDefinition) {
        String parentId = currentDefinition.getParentId();
        if (StrUtil.isEmpty(parentId)) {
            log.error("内置孪生体模型父id不存在！[" + currentDefinition.getId() + "]");
            return null;
        }
        TwinningDefinition twinningDefinition = this.get(parentId);
        if ("AIAgent".equals(parentId)) {
            System.out.println("AIAgent");
        }
        return currentDefinition.build(twinningDefinition);
    }

    public Map<String, TwinningDefinition> getCacheMap() {
        return internalCache;
    }


}
