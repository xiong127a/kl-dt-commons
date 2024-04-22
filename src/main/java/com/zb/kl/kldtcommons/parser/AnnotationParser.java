package com.zb.kl.kldtcommons.parser;

import cn.hutool.core.date.DateUtil;
import com.zb.kl.kldtcommons.metadata.*;
import com.zb.kl.kldtcommons.metadata.annotations.*;
import com.zb.kl.kldtcommons.skeleton.BaseSkeleton;
import com.zb.kl.kldtcommons.types.DataType;
import com.zb.kl.kldtcommons.types.OriginType;
import com.zb.kl.kldtcommons.types.basictypes.IBasicType;
import com.zb.kl.kldtcommons.types.collections.ExtraInfoCollection;
import lombok.extern.slf4j.Slf4j;

import java.lang.annotation.Annotation;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

@Slf4j
public abstract class AnnotationParser<T extends BaseSkeleton, D extends BaseModelDefinition> {
    private ClassLoader classLoader = null;

    public abstract Map<String, D> getCacheMap();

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
            Map<String, D> baseModelDocumentMap = getCacheMap();
            String entityClassName = entityClass.getName();
            D baseModelDocument = baseModelDocumentMap.get(entityClassName);
            if (baseModelDocument == null) {
                synchronized (baseModelDocumentMap) {
                    baseModelDocument = baseModelDocumentMap.get(entityClassName);
                    if (baseModelDocument == null) {
                        baseModelDocument = createInternalShape(entityClass, false);
                        baseModelDocument.setSkeleton(entityClass.getName());
                        baseModelDocumentMap.put(baseModelDocument.getName(), baseModelDocument);
                    }
                }
            }
            return baseModelDocument;
        } catch (Exception e) {
            log.error("生成document文件失败" + entityClass.getName(), e);
            throw new RuntimeException("生成document文件失败");
        }
    }


    public void removeInternalShape(String entityClassName) {
        if (entityClassName == null) {
            return;
        }
        Map<String, D> baseModelCache = getCacheMap();
        D baseModelDocument = baseModelCache.get(entityClassName);
        if (baseModelDocument == null) {
            return;
        }

        synchronized (baseModelCache) {
            baseModelDocument = baseModelCache.get(entityClassName);
            if (baseModelDocument != null) {
                baseModelCache.remove(entityClassName);
            }
        }
    }

    public D createInternalShape(Class<? extends T> clazz, boolean includeSuperClasses) {
        D baseModelDocument = getDocument();

        while (clazz != null) {

            //添加名称
            baseModelDocument.setName(getName(clazz));
            baseModelDocument.setId(baseModelDocument.getName());
            baseModelDocument.setShowName(baseModelDocument.getName());
            // 添加来源类型
            baseModelDocument.setOriginType(OriginType.Builtin);

            //添加父节点
            fillParentId(baseModelDocument, clazz);

            //添加属性
            fillPropertyDefinition(baseModelDocument, clazz);

            //添加属性绑定信息
            fillPropertyBinding(baseModelDocument, clazz);

            //添加服务
            fillServiceDefinition(baseModelDocument, clazz);

            // 添加事件
            fillEventDefinition(baseModelDocument, clazz);
            // 添加订阅
            fillSubscriptionDefinition(baseModelDocument, clazz);

            //TODO:
            if (includeSuperClasses) {
                //clazz = clazz.getSuperclass();
                //continue;
            }
            clazz = null;
        }

        return baseModelDocument;
    }

    public void fillParentId(D baseModelDocument, Class<? extends T> clazz) {
    }

    public abstract D getDocument();


    public abstract String getName(Class<? extends T> clazz);

    /**
     * 填充属性信息
     *
     * @param baseModelDocument document
     * @param clazz             类class
     */
    public void fillPropertyDefinition(D baseModelDocument, Class<? extends T> clazz) {
        KLPropertyDefinitions propertyDefinitions = clazz.getAnnotation(KLPropertyDefinitions.class);
        if (Objects.isNull(propertyDefinitions)) {
            return;
        }
        for (KLPropertyDefinition internalPropertyDefinition : propertyDefinitions.properties()) {

            PropertyDefinition propertyDocument = new PropertyDefinition();
            propertyDocument.setName(internalPropertyDefinition.name());
            propertyDocument.setDescription(internalPropertyDefinition.description());
            propertyDocument.setDataType(internalPropertyDefinition.dataType());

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
            serviceDocument.setShowName(internalServiceDefinition.name());
            serviceDocument.setDescription(internalServiceDefinition.description());
            serviceDocument.setTimestamp(DateUtil.current());

            Annotation[][] parameterAnnotations = m.getParameterAnnotations();

            int ordinal = 0;
            for (Annotation[] annotations : parameterAnnotations) {
                for (Annotation annotation : annotations) {
                    if (annotation instanceof KLServiceParameter) {
                        KLServiceParameter paramAnnotation = (KLServiceParameter) annotation;

                        FieldDefinition field = new FieldDefinition(paramAnnotation.name(), paramAnnotation.description(), DataType.valueOf(paramAnnotation.dataType()));
                        try {
                            ExtraInfoCollection extraInfoCollection = ExtraInfoCollection.fromArray(paramAnnotation.extraInfos(), DataType.valueOf(field.getDataType()));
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

                FieldDefinition result = new FieldDefinition(internalResultDefinition.name(), internalResultDefinition.description(), internalResultDefinition.dataType());

                serviceDocument.setResults(result);
            }

            baseModelDocument.getServices().add(serviceDocument);

            ServiceImplementationDefinition serviceImplementation = new ServiceImplementationDefinition();
            serviceImplementation.setName(serviceDocument.getName());
            serviceImplementation.setDescription(serviceDocument.getDescription());
            serviceImplementation.setProcessType("java");

            baseModelDocument.getServiceImplementations().add(serviceImplementation);

        }
    }

}
