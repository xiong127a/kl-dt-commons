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
import com.zb.kl.kldtskeleton.skeleton.DigitalTwin;
import lombok.extern.slf4j.Slf4j;
import org.reflections.Reflections;
import org.springframework.core.annotation.AnnotationUtils;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.*;

@Slf4j
@Component
public class InternalTwinningParser extends AnnotationParser<DigitalTwin, TwinningDefinition> {

    private static InternalTwinningParser singleton;

    public static void main(String[] args) {
//        TwinningParser twinningParser = new TwinningParser();
//        twinningParser.init();
//        System.out.println(JSONObject.toJSONString(twinningParser.twinningCache));

    }

    public static synchronized InternalTwinningParser getInstance() {
        if (singleton == null) {
            singleton = new InternalTwinningParser();
        }
        return singleton;
    }

    @Override
    public TwinningDefinition createInternalShape(Class<DigitalTwin> entityClass) {
        KLDigitalTwin annotation = entityClass.getAnnotation(KLDigitalTwin.class);
        if (annotation == null) {
            return null;
        }
        if (annotation.disable()) {
            return null;
        }
        return super.createInternalShape(entityClass);
    }

    public List<TwinningDefinition> createInternalShapes(Class<KLDigitalTwin> annotationClass, String packagePath) {
        Reflections reflections = new Reflections(packagePath);
        Set<Class<?>> set = reflections.getTypesAnnotatedWith(annotationClass, true);
        List<TwinningDefinition> list = new ArrayList<>();
        for (Class<?> clazz : set) {
            System.out.println("KLDigitalTwin annotation scanner => " + clazz.getName());
            if (!DigitalTwin.class.isAssignableFrom(clazz)) {
                log.warn("Class {} is not a subclass of DigitalTwin, skipping.", clazz.getName());
                continue;
            }
            TwinningDefinition internalShape = createInternalShape((Class<DigitalTwin>) clazz);
            if (internalShape != null) {
                list.add(internalShape);
            }
        }
        return list;
    }

    public List<TwinningDefinition> createInternalShapes(Class<KLDigitalTwin> annotationClass) {
        List<TwinningDefinition> internalShapes = createInternalShapes(annotationClass, "com.zb.kl.kldtskeleton");
        List<TwinningDefinition> internalShapes2 = createInternalShapes(annotationClass, "com.zb.kl.kldtconnector");
        internalShapes.addAll(internalShapes2);
        return internalShapes;

    }

    @Override
    public void fillBaseDefinition(TwinningDefinition twinningDocument, Class<? extends DigitalTwin> clazz) {
//        KLDigitalTwin annotation = clazz.getAnnotation(KLDigitalTwin.class);
        KLDigitalTwin annotation = AnnotationUtils.getAnnotation(clazz, KLDigitalTwin.class);
        if (annotation != null) {
            this.fillBaseFields(clazz,
                    twinningDocument,
                    annotation.code(),
                    annotation.name(),
                    annotation.description());
        }
    }

    @Override
    public void fillParentId(TwinningDefinition document, Class<? extends DigitalTwin> clazz) {
        Class<?> superclass = clazz.getSuperclass();

        KLDigitalTwin annotation = superclass.getAnnotation(KLDigitalTwin.class);
        if (null != annotation) {
            document.setParentId(StrUtil.isNotEmpty(annotation.id()) ? annotation.id() :
                    (StrUtil.isNotEmpty(annotation.code()) ? annotation.code() : annotation.name()));
        } else {
            log.error("内置孪生体类[{}]的父类[{}]未识别到孪生体定义标识[@KLDigitalTwin]！", document.getCode(), superclass.getSimpleName());
        }
        // 添加血缘
        if (ModelType.DigitalTwin.name().equalsIgnoreCase(document.getName())) {
            document.setLineages(ModelType.DigitalTwin.name());
            document.getEntityReferences().getLineages().add(ModelType.DigitalTwin.name());
        }
    }

    @Override
    public void fillConfigurationTableDefinition(TwinningDefinition baseModelDocument, Class<? extends DigitalTwin> clazz) {
        KLConfigurationTables configurationTables = clazz.getDeclaredAnnotation(KLConfigurationTables.class);
        if (Objects.isNull(configurationTables)) {
            return;
        }
        for (KLConfigurationTable configurationTable : configurationTables.definitions()) {

            ConfigurationTableDefinition document = new ConfigurationTableDefinition();
            document.setName(configurationTable.name());
            document.setCode(configurationTable.code());
            document.setDescription(configurationTable.description());
            document.setOrder(configurationTable.order());
            document.setHidden(configurationTable.hidden());
            document.setMultiRow(configurationTable.multiRow());
            document.setType(configurationTable.type());
            LocalDateTime installTime = InstallationUtil.getLastModified();
            document.setCreateTime(installTime);
            document.setUpdateTime(installTime);
            document.setSourceType(OriginType.Builtin.name());
            document.setSourceCode(baseModelDocument.getCode());
            List<FieldDefinition> fields = new ArrayList<>();
            for (KLFieldDefinition item : configurationTable.items()) {
                FieldDefinition fieldDefinition = new FieldDefinition();
                fieldDefinition.setName(item.name());
                fieldDefinition.setCode(item.code());
                fieldDefinition.setDescription(item.description());
                fieldDefinition.setDataType(item.dataType());
                fieldDefinition.setOrder(item.ordinal());
                try {
                    ExtraInfoCollection extraInfoCollection = ExtraInfoCollection.fromArray(item.extraInfos(), DataType.lookup(fieldDefinition.getDataType()));
                    Map<String, Object> extraInfos = new HashMap<>();
                    for (String key : extraInfoCollection.keySet()) {
                        IBasicType iBasicType = extraInfoCollection.get(key);
                        extraInfos.put(key, iBasicType.getValue());
                    }
                    fieldDefinition.setExtraInfos(extraInfos);
                } catch (Exception e) {
                    log.error("配置项参数的扩展信息错误！ -> " + e.getMessage());
                }
                fields.add(fieldDefinition);
            }
            document.setItems(fields);

            baseModelDocument.getConfigurationTables().add(document);
        }
    }

    @Override
    public TwinningDefinition getDefinition() {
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
            bindingDocument.setCode(binding.name());
            bindingDocument.setDescription(binding.description());
            bindingDocument.setAspectId(binding.aspectId());
            twinningDocument.getPropertyBindings().add(bindingDocument);
        }

    }

    @Override
    public void fillEventDefinition(TwinningDefinition twinningDocument, Class<? extends DigitalTwin> clazz) {
        List<EventDefinition> eventDefinitionList = baseEventDefinition(twinningDocument, clazz);
        if(eventDefinitionList == null){
            return;
        }
        if (twinningDocument.getEvents() == null) {
            twinningDocument.setEvents(new ArrayList<>());
        }
        twinningDocument.setEvents(eventDefinitionList);
    }

}
