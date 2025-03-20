package com.zb.kl.kldtskeleton.parser;

import com.alibaba.fastjson.JSON;
import com.zb.kl.kldtmetadata.metadata.AiToolsDefinition;
import com.zb.kl.kldtmetadata.metadata.annotations.KLAiToolDefinition;
import com.zb.kl.kldtmetadata.metadata.annotations.KLAiTools;
import com.zb.kl.kldtmetadata.metadata.annotations.KLServiceParameter;
import com.zb.kl.kldtskeleton.managers.AiToolsManager;
import com.zb.kl.kldtskeleton.skeleton.AiToolsModel;
import lombok.extern.slf4j.Slf4j;
import org.reflections.Reflections;

import java.lang.annotation.Annotation;
import java.lang.reflect.Method;
import java.util.*;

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

        //生成工具定义
        for (Method m : entityClass.getMethods()) {
            generateFunctionTool(m);
        }
        log.info("生成的大模型function call工具定义为:{}", AiToolsManager.aiToolDefinitions);

        return def;
    }

    /**
     * 生成调用大模型的tool定义
     * @param method
     * 会放到AiToolsManager.aiToolDefinitions中:{"terminate":{"type":"function","function":{"name":"terminate工具","description":"End the current interaction when the task is complete or when you need additional information from the user. Use this tool to signal that you've finished addressing the user's request or need clarification before proceeding further.","parameters":{"properties":{"status":{"type":"string","description":"状态：成功-success"}},"required":["status"]}}},"browserUse":{"type":"function","function":{"name":"browserUse工具","description":"Open, browse, and use web browsers.If you open a local HTML file, you must provide the absolute path to the file","parameters":{"properties":{"baseUrl":{"type":"string","description":"大模型地址,如:http://192.168.20.67:3000/v1"},"model":{"type":"string","description":"模型名称,如：deepseek-r1-distill-qwen"},"task":{"type":"string","description":"去12306官网，帮我订一张今天北京到天津的车票"},"browserUseUrl":{"type":"string","description":"如:http://localhost:5001/browserUse"},"browserUseMethod":{"type":"string","description":"执行-run;停止-stop"},"apiKey":{"type":"string","description":"大模型密钥,如:sk-f11Yuhk0kymwzVBy15Ba991b77A343B684744c4d775e0d95"}},"required":["browserUseUrl","browserUseMethod","baseUrl","model","task"]}}}}
     */
    private void generateFunctionTool(Method method) {
        KLAiToolDefinition aiToolDefinition = method.getAnnotation(KLAiToolDefinition.class);
        //visibleFlag为false时不解析
        if (aiToolDefinition != null && aiToolDefinition.visibleFlag()) {
            Map<String, Object> functionMap = new HashMap<>();
            Map<String, Object> parametersMap = new HashMap<>();
            Map<String, Object> propertiesMap = new HashMap<>();
            List<String> requiredParameters = new ArrayList<>();

            functionMap.put("name", aiToolDefinition.name());
            functionMap.put("description", aiToolDefinition.description());

            Annotation[][] parameterAnnotations = method.getParameterAnnotations();
            Class<?>[] parameterTypes = method.getParameterTypes();

            for (int i = 0; i < parameterAnnotations.length; i++) {
                for (Annotation annotation : parameterAnnotations[i]) {
                    if (annotation instanceof KLServiceParameter paramAnnotation) {
                        String parameterCode = paramAnnotation.code();
                        int finalI = i;
                        propertiesMap.put(parameterCode, new HashMap<String, String>() {{
                            put("type", parameterTypes[finalI].getSimpleName().toLowerCase());
                            put("description", paramAnnotation.description());
                        }});

                        // 检查 extraInfos 中是否包含 isRequired: true
                        for (String extraInfo : paramAnnotation.extraInfos()) {
                            if ("isRequired: true".equals(extraInfo)) {
                                requiredParameters.add(parameterCode);
                            }
                        }
                    }
                }
            }

            parametersMap.put("properties", propertiesMap);
            parametersMap.put("required", requiredParameters);

            functionMap.put("parameters", parametersMap);

            Map<String, Object> toolDefinitionMap = new HashMap<>();
            toolDefinitionMap.put("type", "function");
            toolDefinitionMap.put("function", functionMap);

            AiToolsManager.aiToolDefinitions.put(aiToolDefinition.code(), toolDefinitionMap);
        }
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
