package com.zb.kl.kldtcommons.parser;

import cn.hutool.core.util.StrUtil;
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

import javax.annotation.PostConstruct;
import java.util.*;

@Slf4j
@Component
public class TwinningParser extends AnnotationParser<DigitalTwin, TwinningDefinition> {
    public Map<String, TwinningDefinition> twinningCache = new HashMap<>();

    private static TwinningParser singleton;

    public static void main(String[] args) {
//        TwinningParser twinningParser = new TwinningParser();
//        twinningParser.init();
//        System.out.println(JSONObject.toJSONString(twinningParser.twinningCache));

    }

    public static TwinningParser getInstance() {
        if (singleton == null) {
            synchronized (TwinningParser.class) {
                if (singleton == null) {
                    singleton = new TwinningParser();
                }
            }
        }
        return singleton;
    }

    @PostConstruct
    public void init() {
        String packagePath = "com.zb.kl";
        Reflections reflections = new Reflections(packagePath);
        Set<Class<?>> set = reflections.getTypesAnnotatedWith(KLDigitalTwin.class, true);
        for (Class<?> clazz : set) {
            System.out.println("KLDigitalTwin annotation scanner => " + clazz.getName());
            createInternalShape((Class<DigitalTwin>) clazz);
        }
        // 内置孪生体模型全部构建并缓存
        Map<String, TwinningDefinition> postBuildMap = new HashMap<>();
        postBuildMap.put(ModelType.DigitalTwin.name(), twinningCache.get(ModelType.DigitalTwin.name()));
        initBuild(twinningCache, postBuildMap);
        twinningCache = postBuildMap;
        System.out.println("-----------------------------------123456");

//        Class<DigitalTwin> twinningModel = (Class<DigitalTwin>) forClazz("com.zb.kl.kldtcommons.skeleton.DigitalTwin");
//        createInternalShape(twinningModel);
//        Class<DigitalTwin> aspectModel1 = (Class<DigitalTwin>) forClazz("com.zb.kl.kldtcommons.skeleton.DigitalTwin1");
//        createInternalShape(aspectModel1);
    }

    public void initBuild(Map<String, TwinningDefinition> notBuildMap, Map<String, TwinningDefinition> postBuildMap) {
        if (notBuildMap.size() == 0) {
            return;
        }
        Map<String, TwinningDefinition> notBuildMapTemp = new HashMap<>();
        for (String key : notBuildMap.keySet()) {
            if (ModelType.DigitalTwin.name().equalsIgnoreCase(key)) {
                continue;
            }
            TwinningDefinition twinningDefinition = notBuildMap.get(key);
            TwinningDefinition postBuildDefinition = postBuildMap.get(twinningDefinition.getParentId());
            if (postBuildDefinition == null) {
                notBuildMapTemp.put(key, twinningDefinition);
            } else {
                postBuildMap.put(key, this.builtinBuild(twinningDefinition));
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
        TwinningDefinition twinningDefinition = twinningCache.get(parentId);
        return currentDefinition.build(twinningDefinition);
    }

    @Override
    public Map<String, TwinningDefinition> getCacheMap() {
        return twinningCache;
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
    public TwinningDefinition getDocument() {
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
