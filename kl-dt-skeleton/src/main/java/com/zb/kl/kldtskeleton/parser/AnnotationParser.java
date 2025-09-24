package com.zb.kl.kldtskeleton.parser;

import cn.hutool.core.util.StrUtil;
import com.zb.kl.kldtcommons.utils.InstallationUtil;
import com.zb.kl.kldtmetadata.metadata.*;
import com.zb.kl.kldtmetadata.metadata.annotations.*;
import com.zb.kl.kldtmetadata.types.DataType;
import com.zb.kl.kldtmetadata.types.ModelType;
import com.zb.kl.kldtmetadata.types.OriginType;
import com.zb.kl.kldtmetadata.types.basictypes.IBasicType;
import com.zb.kl.kldtmetadata.types.collections.ExtraInfoCollection;
import com.zb.kl.kldtskeleton.skeleton.BaseSkeleton;
import lombok.extern.slf4j.Slf4j;
import org.jetbrains.annotations.NotNull;
import org.springframework.core.annotation.AnnotatedElementUtils;

import java.lang.annotation.Annotation;
import java.lang.reflect.Method;
import java.time.LocalDateTime;
import java.util.*;

@Slf4j
public abstract class AnnotationParser<T extends BaseSkeleton, D extends BaseModelDefinition> {
    private ClassLoader classLoader = null;

    public Class<? extends T> forClazz(String className) {
        try {
            if (this.classLoader == null) {
                classLoader = this.getClass().getClassLoader();
            }
            return (Class<? extends T>) Class.forName(className, true, this.classLoader);
        } catch (Exception e) {
            log.error("生成class失败" + className);
            throw new RuntimeException("生成class失败");
        }
    }

    public D createInternalShape(Class<T> entityClass) {
        try {
            if (entityClass == null) {
                return null;
            }
            D baseModelDocument = createInternalShape(entityClass, false);
            baseModelDocument.setSkeleton(getSkeleton(entityClass));
            baseModelDocument.setClassLoader(entityClass.getClassLoader());
            return baseModelDocument;
        } catch (Exception e) {
            log.error("生成document文件失败" + entityClass.getName(), e);
            throw new RuntimeException("生成document文件失败");
        }
    }


//    public void removeInternalShape(String entityClassName) {
//        if (entityClassName == null) {
//            return;
//        }
//        Map<String, D> baseModelCache = getCacheMap();
//        D baseModelDocument = baseModelCache.get(entityClassName);
//        if (baseModelDocument == null) {
//            return;
//        }
//
//        synchronized (baseModelCache) {
//            baseModelDocument = baseModelCache.get(entityClassName);
//            if (baseModelDocument != null) {
//                baseModelCache.remove(entityClassName);
//            }
//        }
//    }

    public D createInternalShape(Class<? extends T> clazz, boolean includeSuperClasses) {
        D baseModelDefinition = getDefinition();

        while (clazz != null) {

            //添加基础定义
//            fillBaseDefinition(baseModelDefinition, clazz);
            fillBaseDefinition2(baseModelDefinition, clazz);
            // 添加来源类型
            baseModelDefinition.setOriginType(OriginType.Builtin);

            //添加父节点
            fillParentId(baseModelDefinition, clazz);

            //添加属性
            fillPropertyDefinition(baseModelDefinition, clazz);

            //添加属性绑定信息
            fillPropertyBinding(baseModelDefinition, clazz);

            //添加服务
            fillServiceDefinition(baseModelDefinition, clazz);

            // 添加事件
            fillEventDefinition(baseModelDefinition, clazz);
            // 添加订阅
            fillSubscriptionDefinition(baseModelDefinition, clazz);
            // 添加关系
            fillRelationDefinition(baseModelDefinition, clazz);
            // 添加配置
            fillConfigurationTableDefinition(baseModelDefinition, clazz);

            //TODO:
            if (includeSuperClasses) {
                //clazz = clazz.getSuperclass();
                //continue;
            }
            clazz = null;
        }

        return baseModelDefinition;
    }

    public abstract D getDefinition();

    // 新增父类公共方法
    protected void fillBaseFields(Class<? extends BaseSkeleton> clazz, BaseModelDefinition definition,
                                  String codeFromAnnotation,
                                  String nameFromAnnotation,
                                  String descriptionFromAnnotation) {
        // 处理code默认值逻辑
        String code = StrUtil.isNotEmpty(codeFromAnnotation) ? codeFromAnnotation : clazz.getSimpleName();

        // 公共字段赋值
        definition.setCode(code);
        definition.setName(StrUtil.isNotEmpty(nameFromAnnotation) ? nameFromAnnotation : code);
        definition.setDescription(descriptionFromAnnotation);
        definition.setId(code);
    }


    public abstract void fillBaseDefinition(D baseModelDefinition, Class<? extends T> clazz);

    public void fillBaseDefinition2(D baseModelDefinition, Class<? extends T> clazz) {
//        KLDigitalTwin annotation = clazz.getAnnotation(KLDigitalTwin.class);
        KLModel annotation = AnnotatedElementUtils.getMergedAnnotation(clazz, KLModel.class);
        if (annotation != null) {
            // 处理code默认值逻辑
            String code = StrUtil.isNotEmpty(annotation.code()) ? annotation.code() : clazz.getSimpleName();

            // 公共字段赋值
            baseModelDefinition.setCode(code);
            baseModelDefinition.setName(StrUtil.isNotEmpty(annotation.name()) ? annotation.name() : code);
            baseModelDefinition.setDescription(annotation.description());
            baseModelDefinition.setId(StrUtil.isNotEmpty(annotation.id()) ? annotation.id() : code);

            KLAspectModel aspect = clazz.getAnnotation(KLAspectModel.class);
            if (aspect != null) {
                baseModelDefinition.setCategory(aspect.category().getName());
            }
        }
    }

    public void fillConfigurationTableDefinition(D baseModelDocument, Class<? extends T> clazz) {
    }

    public void fillParentId(D baseModelDocument, Class<? extends T> clazz) {
    }

    public String getSkeleton(Class<? extends T> clazz) {
        return clazz.getName();
    }

    /**
     * 填充属性信息
     *
     * @param baseModelDocument document
     * @param clazz             类class
     */
    public void fillPropertyDefinition(D baseModelDocument, Class<? extends T> clazz) {
        KLPropertyDefinitions propertyDefinitions = clazz.getDeclaredAnnotation(KLPropertyDefinitions.class);
        if (Objects.isNull(propertyDefinitions)) {
            return;
        }
        for (KLPropertyDefinition internalPropertyDefinition : propertyDefinitions.properties()) {

            PropertyDefinition propertyDocument = new PropertyDefinition();
            propertyDocument.setName(internalPropertyDefinition.name());
            propertyDocument.setCode(internalPropertyDefinition.code());
            propertyDocument.setDescription(internalPropertyDefinition.description());
            propertyDocument.setDataType(internalPropertyDefinition.dataType());
            propertyDocument.setSourceType(OriginType.Builtin.name());
            propertyDocument.setSourceCode(baseModelDocument.getCode());
            propertyDocument.setSourceName(baseModelDocument.getName());

            baseModelDocument.getProperties().add(propertyDocument);
        }

    }

    public void fillEventDefinition(D baseModelDocument, Class<? extends T> clazz) {

    }

    public void fillSubscriptionDefinition(D baseModelDocument, Class<? extends T> clazz) {

    }

    /**
     * 填充属性绑定信息
     *
     * @param baseModelDocument document
     * @param clazz             类class
     */
    public void fillPropertyBinding(D baseModelDocument, Class<? extends T> clazz) {

    }

    /**
     * 获取服务相关信息
     *
     * @param baseModelDocument document
     * @param clazz             类class
     */
    public void fillServiceDefinition(D baseModelDocument, Class<? extends T> clazz) {
        for (Method m : clazz.getMethods()) {
            if (m.getDeclaringClass().getName().equals(clazz.getName())) {
                fillServiceDefinition(baseModelDocument, m);
            }
        }
    }

    /**
     * 获取服务相关信息
     *
     * @param baseModelDocument document
     * @param m                 方法
     */
    public void fillServiceDefinition(D baseModelDocument, Method m) {

        KLServiceDefinition internalServiceDefinition = m.getAnnotation(KLServiceDefinition.class);
        if (internalServiceDefinition != null) {

            ServiceDefinition serviceDocument = new ServiceDefinition();

            serviceDocument.setName(internalServiceDefinition.name());
            serviceDocument.setCode(internalServiceDefinition.code());
            serviceDocument.setDescription(internalServiceDefinition.description());
            serviceDocument.setCategory(internalServiceDefinition.category());
            serviceDocument.setIsAllowOverride(internalServiceDefinition.isAllowOverride());
            LocalDateTime installTime = InstallationUtil.getLastModified();
            serviceDocument.setCreateTime(installTime);
            serviceDocument.setUpdateTime(installTime);
            serviceDocument.setSourceType(ModelType.DigitalTwin.name().equals(baseModelDocument.getCode()) ? OriginType.General.name() : OriginType.Builtin.name());
            serviceDocument.setSourceCode(baseModelDocument.getCode());
            Annotation[][] parameterAnnotations = m.getParameterAnnotations();

            int ordinal = 0;
            for (Annotation[] annotations : parameterAnnotations) {
                for (Annotation annotation : annotations) {
                    if (annotation instanceof KLServiceParameter paramAnnotation) {

                        FieldDefinition field = new FieldDefinition(paramAnnotation.code(), paramAnnotation.name(), paramAnnotation.description(), DataType.lookup(paramAnnotation.dataType()));
                        try {
                            ExtraInfoCollection extraInfoCollection = ExtraInfoCollection.fromArray(paramAnnotation.extraInfos(), DataType.lookup(field.getDataType()));
                            Map<String, Object> extraInfos = new HashMap<>();
                            for (String key : extraInfoCollection.keySet()) {
                                IBasicType iBasicType = extraInfoCollection.get(key);
                                extraInfos.put(key, iBasicType.getValue());
                            }
                            field.setExtraInfos(extraInfos);
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                        field.setOrder(Integer.valueOf(ordinal));

                        serviceDocument.getParameters().add(field);
                        ordinal++;
                    }
                }
            }

            KLServiceResult internalResultDefinition = m.getAnnotation(KLServiceResult.class);
            if (internalResultDefinition != null) {

                FieldDefinition result = new FieldDefinition(internalResultDefinition.code(), internalResultDefinition.name(), internalResultDefinition.description(), DataType.lookup(internalResultDefinition.dataType()));

                serviceDocument.setResult(result);
            }

            baseModelDocument.getServices().add(serviceDocument);

            ServiceImplementationDefinition serviceImplementation = new ServiceImplementationDefinition();
            serviceImplementation.setCode(serviceDocument.getCode());
            serviceImplementation.setName(serviceDocument.getName());
            serviceImplementation.setDescription(serviceDocument.getDescription());
            serviceImplementation.setProcessType("java");

            baseModelDocument.getServiceImplementations().add(serviceImplementation);

        }
    }

    /**
     * 添加AI工具信息
     * @param baseModelDocument
     * @param m
     */
    public void fillAiToolsDefinition(D baseModelDocument, Method m) {

        KLAiToolDefinition internalAiToolDefinition = m.getAnnotation(KLAiToolDefinition.class);
        if (internalAiToolDefinition != null) {

            ServiceDefinition serviceDocument = new ServiceDefinition();

            serviceDocument.setName(internalAiToolDefinition.name());
            serviceDocument.setCode(internalAiToolDefinition.code());
            serviceDocument.setDescription(internalAiToolDefinition.description());
            //serviceDocument.setParameters(internalAiToolDefinition.parameters());
            LocalDateTime installTime = InstallationUtil.getLastModified();
            serviceDocument.setCreateTime(installTime);
            serviceDocument.setUpdateTime(installTime);
            serviceDocument.setSourceType(OriginType.Builtin.name());
            serviceDocument.setSourceCode(baseModelDocument.getCode());
            Annotation[][] parameterAnnotations = m.getParameterAnnotations();

            int ordinal = 0;
            for (Annotation[] annotations : parameterAnnotations) {
                for (Annotation annotation : annotations) {
                    if (annotation instanceof KLServiceParameter paramAnnotation) {

                        FieldDefinition field = new FieldDefinition(paramAnnotation.code(), paramAnnotation.name(), paramAnnotation.description(), DataType.lookup(paramAnnotation.dataType()));
                        try {
                            ExtraInfoCollection extraInfoCollection = ExtraInfoCollection.fromArray(paramAnnotation.extraInfos(), DataType.lookup(field.getDataType()));
                            Map<String, Object> extraInfos = new HashMap<>();
                            for (String key : extraInfoCollection.keySet()) {
                                IBasicType iBasicType = extraInfoCollection.get(key);
                                extraInfos.put(key, iBasicType.getValue());
                            }
                            field.setExtraInfos(extraInfos);
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                        field.setOrder(Integer.valueOf(ordinal));

                        serviceDocument.getParameters().add(field);
                        ordinal++;
                    }
                }
            }

            KLServiceResult internalResultDefinition = m.getAnnotation(KLServiceResult.class);
            if (internalResultDefinition != null) {

                FieldDefinition result = new FieldDefinition(internalResultDefinition.code(), internalResultDefinition.name(), internalResultDefinition.description(), DataType.lookup(internalResultDefinition.dataType()));

                serviceDocument.setResult(result);
            }

            baseModelDocument.getServices().add(serviceDocument);

            ServiceImplementationDefinition serviceImplementation = new ServiceImplementationDefinition();
            serviceImplementation.setCode(serviceDocument.getCode());
            serviceImplementation.setName(serviceDocument.getName());
            serviceImplementation.setDescription(serviceDocument.getDescription());
            serviceImplementation.setProcessType("java");

            baseModelDocument.getServiceImplementations().add(serviceImplementation);

        }
    }

    public List<EventDefinition> baseEventDefinition(BaseModelDefinition baseModelDefinition, Class<? extends T> clazz) {
        KLEventDefinitions eventDefinitions = clazz.getAnnotation(KLEventDefinitions.class);
        if (Objects.isNull(eventDefinitions)) {
            return null;
        }
        List<EventDefinition> eventDefinitionsList = new ArrayList<>();
        for (KLEventDefinition internalEventDefinition : eventDefinitions.events()) {
            EventDefinition eventDefinition = new EventDefinition();
            eventDefinition.setName(internalEventDefinition.name());
            eventDefinition.setCode(internalEventDefinition.code());
            eventDefinition.setDescription(internalEventDefinition.description());
            eventDefinition.setCategory(internalEventDefinition.category());
            eventDefinition.setEventType(internalEventDefinition.eventType());
            eventDefinition.setOriginType(internalEventDefinition.originType());
            eventDefinition.setSourceType(OriginType.Builtin.name());
            eventDefinition.setSourceCode(baseModelDefinition.getCode());
            LocalDateTime installTime = InstallationUtil.getLastModified();
            eventDefinition.setCreateTime(installTime);
            eventDefinition.setUpdateTime(installTime);

            List<FieldDefinition> fields = getFieldDefinitions(internalEventDefinition);
            eventDefinition.setFields(fields);
            eventDefinitionsList.add(eventDefinition);
        }
        return eventDefinitionsList;
    }

    @NotNull
    private static List<FieldDefinition> getFieldDefinitions(KLEventDefinition internalEventDefinition) {
        List<FieldDefinition> fields = new ArrayList<>();
        for (KLFieldDefinition internalFieldDefinition : internalEventDefinition.fields()) {
            FieldDefinition fieldDefinition = new FieldDefinition();
            fieldDefinition.setName(internalFieldDefinition.name());
            fieldDefinition.setCode(internalFieldDefinition.code());
            fieldDefinition.setDescription(internalFieldDefinition.description());
            fieldDefinition.setDataType(internalFieldDefinition.dataType());
            // TODO 扩展信息
            fieldDefinition.setOrder(internalFieldDefinition.ordinal());
            fields.add(fieldDefinition);
        }
        return fields;
    }

    public void fillRelationDefinition(D baseModelDocument, Class<? extends T> clazz){
        KLRelationDefinitions relationDefinitions = clazz.getAnnotation(KLRelationDefinitions.class);
        if (Objects.isNull(relationDefinitions)) {
            return;
        }
        for (KLRelationDefinition relationDefinition : relationDefinitions.relations()) {
            RelationshipDefinition relDef = new RelationshipDefinition();
            relDef.setId(relationDefinition.id());
            relDef.setCode(relationDefinition.code());
            relDef.setName(relationDefinition.name());
            relDef.setDescription(relationDefinition.description());
            relDef.setLinkType(relationDefinition.linkType());
            relDef.setModelId(relationDefinition.modelId());
            relDef.setModelCode(relationDefinition.modelCode());
            relDef.setModelName(relationDefinition.modelName());
            relDef.setModelType(relationDefinition.modelType());
            relDef.setMemberType(relationDefinition.memberType());
            relDef.setMemberName(relationDefinition.memberName());
            relDef.setRelationshipType(relationDefinition.relationshipType());
            relDef.setSourceType(relationDefinition.sourceType().name());
            relDef.setSourceCode(relationDefinition.sourceCode());
            LocalDateTime installTime = InstallationUtil.getLastModified();
            relDef.setCreateTime(installTime);
            relDef.setUpdateTime(installTime);
            baseModelDocument.getEntityReferences().getReferences().add(relDef);
        }
    }

}
