package com.zb.kl.kldtskeleton.skeleton;

import com.google.common.collect.Maps;
import com.zb.kl.kldtcommons.common.Constant;
import com.zb.kl.kldtcommons.common.exceptions.StatusCode;
import com.zb.kl.kldtcommons.common.exceptions.StatusCodeException;
import com.zb.kl.kldtmetadata.metadata.*;
import com.zb.kl.kldtmetadata.metadata.annotations.KLPropertyDefinition;
import com.zb.kl.kldtmetadata.metadata.annotations.KLPropertyDefinitions;
import com.zb.kl.kldtmetadata.types.ModelType;
import com.zb.kl.kldtmetadata.types.TimeValue;
import com.zb.kl.kldtmetadata.types.basictypes.BasicString;
import com.zb.kl.kldtmetadata.types.basictypes.IBasicType;
import com.zb.kl.kldtmetadata.types.collections.KVCollection;
import com.zb.kl.kldtskeleton.handlers.IServiceHandler;
import com.zb.kl.kldtskeleton.service.IServiceProvider;
import com.zb.kl.kldtskeleton.skeleton.option.ModelOption;
import com.zb.kl.kldtskeleton.utils.IgniteCacheAble;
import com.zb.kl.kldtskeleton.utils.MinioAble;
import com.zb.kl.kldtskeleton.utils.SpringContextUtil;
import com.zb.kl.kldtskeleton.utils.ThreadLocalUtil;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @Author: wyt
 * @CreateTime: 2024-12-04  14:55
 * @Description: TODO
 */
@Slf4j
@Getter
@Setter
@KLPropertyDefinitions(properties = {
        @KLPropertyDefinition(code = "code", name = "name", description = "AspectModel name", dataType = "STRING", extraInfos = {"propertyType:Constant", "isReadOnly:true", "isBuiltIn:true"}),
        @KLPropertyDefinition(code = "name", name = "showName", description = "AspectModel show name", dataType = "STRING", extraInfos = {"propertyType:Constant", "isReadOnly:true", "isBuiltIn:true"}),
        @KLPropertyDefinition(code = "description", name = "description", description = "AspectModel description", dataType = "STRING", extraInfos = {"propertyType:Constant", "isReadOnly:true", "isBuiltIn:true"})
})
public abstract class BaseAspectModel extends BaseSkeleton implements IServiceProvider {

    private String category;
    protected static final String DESCRIPTION = "description";
    // 模型定义
    private BaseModelDefinition baseModelDef;
    // 孪生体
    private DigitalTwin digitalTwin;
    //被孪生体绑定时，孪生体的属性名称
    private String digitalTwinPropertyName;
    //被孪生体绑定时，孪生体的属性Id
    private String digitalTwinPropertyId;
    private final IgniteCacheAble igniteCacheAble = SpringContextUtil.getBean(IgniteCacheAble.class);
    private static final MinioAble minioComponent = SpringContextUtil.getBean(MinioAble.class);

    @Override
    public abstract void initializeEntity();

    @Override
    public abstract void cleanupEntity() throws Exception;

    @Override
    public abstract ModelType getModelType();

    protected abstract boolean isInnerProperty(String name);

    protected abstract Class<? extends BaseAspectModel> getModelSkeletonClass(BaseModelDefinition baseModelDefinition) throws ClassNotFoundException;


    /**
     * Execute service by name and parameters.
     *
     * @param serviceCode the service name
     * @param params      parameter list
     * @return The service result in <code>DataSet</code>
     * @throws Exception the given service name not exist or thing is not in start status.
     */
    @Override
    public Object executeService(String serviceCode, KVCollection params) throws Exception {
        ServiceDefinition serviceDefinition = getServiceDefinition(serviceCode);

        if (log.isDebugEnabled()) {
            StringBuilder sb = new StringBuilder();
            if (params != null) {

                Set<String> paramSet = params.keySet();
                for (String param : paramSet) {
                    sb.append(param).append("=").append(params.getStringValue(param)).append("; ");
                }
            }

            log.debug("[{}] Process service start: {}({})", getCode(), serviceCode, params == null ? "NULL..." : sb.toString());
        }

        if (null == serviceDefinition) {
            throw new StatusCodeException(StatusCode.E_NOT_IMPLEMENTED,
                    "AspectModel [" + getCode() + "] does not implement service [" + serviceCode + "]");
        }

        if (params == null) {
            params = new KVCollection();
        }

        for (FieldDefinition parameter : serviceDefinition.getParameters()) {
            if (!params.containsKey(parameter.getCode())) {
                IBasicType<?, ?> defaultValue = parameter.getDefaultValue();

                if (defaultValue != null) {
                    params.put(parameter.getCode(), defaultValue);
                }
            }
        }

        IServiceHandler handler = getServiceHandlerCollection(serviceCode);

        if (handler != null) {
            return handler.processService(this, params);
        }

        throw new StatusCodeException(StatusCode.E_NOT_IMPLEMENTED, "No service handler defined for service "
                + serviceCode + "] on thing [" + getCode() + "]");
    }

    protected void initializeProperties() {
       /* Map<String, PropertyDefinition> propertyDefinitions = getPropertyDefinitions();

        if (null == propertyDefinitions || propertyDefinitions.isEmpty()) {
            return;
        }

        LinkedHashMap<String, AspectProperty> default_test_properties = new LinkedHashMap<>(propertyDefinitions.size());

        for (PropertyDefinition propertyDefinition : propertyDefinitions.values()) {
            String propName = propertyDefinition.getCode();

            AspectProperty prop = new AspectProperty(getCode(), propertyDefinition);
            // get the binding information for property
            if (isInnerProperty(propName)) {
                TimeValue tv;
                switch (propName) {
                    case "code":
                        tv = new TimeValue(null, new BasicString(getCode()));
                        break;
                    case "name":
                        tv = new TimeValue(null, new BasicString(getName()));
                        break;
                    case DESCRIPTION:
                        tv = new TimeValue(null, new BasicString(getDescription()));
                        break;
                    default:
                        continue;
                }

                // inner property's value only saved in memory, and will save to RDB in batch for performance
                prop.setTimeValue(tv);
            }

            //todo need special handle, because everyone digital twin has this value
            default_test_properties.put(propName, prop);
        }
        getPropertyCollection().put("default_test_properties", default_test_properties);*/

        Map<String, PropertyDefinition> propertyDefinitions = getPropertyDefinitions();
        if (null == propertyDefinitions) {
            log.error("孪生体[孪生体编码={}]属性[属性编码={}]关联的数字模型字段值为空。", ThreadLocalUtil.getTwinCode(), getDigitalTwinPropertyName());
            return;
        }

        LinkedHashMap<String, AspectProperty> propertyLinkedHashMap = Maps.newLinkedHashMap();
        String hashKey;
        //初始化数字模型内置属性
        for (PropertyDefinition propertyDefinition : propertyDefinitions.values()) {
            String propName = propertyDefinition.getCode();

            AspectProperty prop = new AspectProperty(getCode(), propertyDefinition);
            // get the binding information for property
            if (isInnerProperty(propName)) {
                TimeValue tv;
                switch (propName) {
                    case "code":
                        tv = new TimeValue(null, new BasicString(getDigitalTwin().getCode()));
                        break;
                    case "name":
                        tv = new TimeValue(null, new BasicString(getDigitalTwin().getName()));
                        break;
                    case DESCRIPTION:
                        tv = new TimeValue(null, new BasicString(getDigitalTwin().getDescription()));
                        break;
                    default:
                        continue;
                }

                // inner property's value only saved in memory, and will save to RDB in batch for performance
                prop.setTimeValue(tv);

                hashKey = propName;
            } else if (propertyDefinition.getIsEntityKey()) {
                hashKey = getDigitalTwinPropertyName() + "_" + propName;

                TimeValue tv = new TimeValue(null, new BasicString(ThreadLocalUtil.getEntityDataId()));
                prop.setTimeValue(tv);
            } else {
                hashKey = getDigitalTwinPropertyName() + "_" + propName;
            }

            // 属性在内存中初始化
            propertyLinkedHashMap.put(getDigitalTwinPropertyName() + "#" + propName, prop);

            if (null != prop.getTimeValue() && null != prop.getTimeValue().getValue() && null == getIgniteCacheAble().getHashValue(getEntityDataKey(), hashKey)) {
                // 属性为内置或者主键时，将值存放到ignite中
                getIgniteCacheAble().addHashValue(getEntityDataKey(), hashKey, prop.getTimeValue().serialize());
            }
        }

        getPropertyCollection().put(ThreadLocalUtil.getEntityCode(), propertyLinkedHashMap);
    }

    private String getEntityDataKey() {
        return Constant.DIGITAL_TWIN_ENTITY_PRE + ThreadLocalUtil.getAbilityCode() + ":" + getDigitalTwin().getCode() + ":" + ThreadLocalUtil.getEntityDataId();
    }

    protected void initializeServiceHandlers() {
        try {
            Class<? extends BaseAspectModel> clazz = getModelSkeletonClass(baseModelDef);

            /* 1.initialize service handler*/
            if (null != getServiceHandlerCollection()) {
                log.warn("AspectModel [{}] [{}] service handler already initialized.", getCode(), getServiceHandlerCollection().size());
            } else {
                Map<String, IServiceHandler> serviceHandlerCollection = initializeHandlers(this, clazz, getServiceImplDefMap());
                options.option(ModelOption.serviceHandlerCollection, serviceHandlerCollection);
            }

        } catch (Exception ex) {
            log.error("AspectModel [{}] initialize failed.", getCode(), ex);
//            throw new RuntimeException(ex);
            throw new RuntimeException(String.format("AspectModel [%s] initialize failed.", getCode()));
        }
    }

    protected Map<String, IServiceHandler> getServiceHandlerCollection() {
        return options.option(ModelOption.serviceHandlerCollection);
    }

    public IServiceHandler getServiceHandlerCollection(String key) {
        Map<String, IServiceHandler> serviceHandlerCollection = getServiceHandlerCollection();
        if (serviceHandlerCollection == null || serviceHandlerCollection.isEmpty()) {
            return null;
        }
        return serviceHandlerCollection.get(key);
    }

    public IServiceHandler getServiceHandler(String serviceCode) {
        Map<String, IServiceHandler> serviceHandlerCollection = getServiceHandlerCollection();
        if (serviceHandlerCollection == null || serviceHandlerCollection.isEmpty()) {
            throw new RuntimeException("AspectModel[" + getCode() + "] service handler not initialize.");
        }
        return serviceHandlerCollection.get(serviceCode);
    }

    public void setModelBaseInfo(BaseAspectModel baseAspectModel, BaseModelDefinition baseModelDef) {
        baseAspectModel.setId(baseModelDef.getId());
        baseAspectModel.setCode(baseModelDef.getCode());
        baseAspectModel.setDescription(baseModelDef.getDescription());
        baseAspectModel.setBaseModelDef(baseModelDef);
        // 设置模型的属性定义
        Map<String, PropertyDefinition> propertyDefinitionMap = baseAspectModel.setPropertyDefinitionMap(baseModelDef.getProperties());
        if (propertyDefinitionMap != null && !propertyDefinitionMap.isEmpty()) {
            baseAspectModel.option(ModelOption.propertyDefinitionMap, propertyDefinitionMap);
        }
        if (ModelType.DataSchema.equals(baseAspectModel.getModelType())) {
            return;
        }
        // 设置模型的服务定义
        Map<String, ServiceDefinition> serviceDefinitionsMap = baseAspectModel.setServiceDefinitionsMap(baseModelDef.getServices());
        if (serviceDefinitionsMap != null && !serviceDefinitionsMap.isEmpty()) {
            baseAspectModel.option(ModelOption.serviceDefinitionsMap, serviceDefinitionsMap);
        }
        // 设置模型的服务实现定义
        Map<String, ServiceImplementationDefinition> serviceImplDefMap = baseAspectModel.setServiceImplDefMap(baseModelDef.getServiceImplementations());
        if (serviceImplDefMap != null && !serviceImplDefMap.isEmpty()) {
            baseAspectModel.option(ModelOption.serviceImplDefMap, serviceImplDefMap);
        }
    }

    /**
     * 通过属性code快速检索属性定义
     *
     * @param properties 属性定义列表如果列表为空或null，将返回null
     * @return 返回一个映射，其中键是属性代码，值是属性定义对象如果输入为空或null，则返回null
     */
    public Map<String, PropertyDefinition> setPropertyDefinitionMap(List<PropertyDefinition> properties) {
        if (null == properties || properties.isEmpty()) {
            return null;
        }
        return properties.stream().peek(propertyDefinition -> {
            //将dataSchema中DataType处理成全大写
            propertyDefinition.setDataType(propertyDefinition.getDataType().toUpperCase(Locale.ROOT));
        }).collect(Collectors.toMap(PropertyDefinition::getCode, p -> p));
    }

    protected Map<String, PropertyDefinition> getPropertyDefinitions() {
        return options.option(ModelOption.propertyDefinitionMap);
    }

    protected void clearPropertyDef() {
        Map<String, PropertyDefinition> map = options.option(ModelOption.propertyDefinitionMap);
        if (map == null || map.isEmpty()) {
            return;
        }
        map.clear();
    }

    public PropertyDefinition getPropertyDefinition(String propertyCode) {
        Map<String, PropertyDefinition> map = options.option(ModelOption.propertyDefinitionMap);
        if (map == null || map.isEmpty()) {
            return null;
        }
        return map.get(propertyCode);
    }

    public void setPropertyDefinitionMap(Map<String, PropertyDefinition> propertyDefinitionMap) {
        options.option(ModelOption.propertyDefinitionMap, propertyDefinitionMap);
    }

    /**
     * 通过服务code快速检索服务定义
     *
     * @param serviceDefinitions 服务定义列表，预期不为空且列表中的服务定义对象也不为空
     * @return 一个映射，键为服务代码，值为对应的服务定义对象如果输入列表为空或null，则返回null
     */
    public Map<String, ServiceDefinition> setServiceDefinitionsMap(List<ServiceDefinition> serviceDefinitions) {
        if (null == serviceDefinitions || serviceDefinitions.isEmpty()) {
            return null;
        }
        return serviceDefinitions.stream().collect(Collectors.toMap(ServiceDefinition::getCode, p -> p));
    }

    public void setServiceDefinitionsMap(Map<String, ServiceDefinition> serviceDefinitionsMap) {
        options.option(ModelOption.serviceDefinitionsMap, serviceDefinitionsMap);
    }

    @Override
    public ServiceDefinition getServiceDefinition(String serviceCode) {
        Map<String, ServiceDefinition> serviceDefinitionsMap = options.option(ModelOption.serviceDefinitionsMap);
        if (null == serviceDefinitionsMap || serviceDefinitionsMap.isEmpty()) {
            return null;
        }

        return serviceDefinitionsMap.get(serviceCode);
    }

    public void clearServiceDef() {
        Map<String, ServiceDefinition> serviceDefinitionsMap = options.option(ModelOption.serviceDefinitionsMap);
        if (null == serviceDefinitionsMap || serviceDefinitionsMap.isEmpty()) {
            return;
        }
        serviceDefinitionsMap.clear();
    }

    /**
     * 通过服务实现code快速检索服务实现定义
     */
    public Map<String, ServiceImplementationDefinition> setServiceImplDefMap(List<ServiceImplementationDefinition> serviceImplDef) {
        if (null == serviceImplDef || serviceImplDef.isEmpty()) {
            return null;
        }
        return serviceImplDef.stream().collect(Collectors.toMap(ServiceImplementationDefinition::getCode, p -> p));
    }

    public void setServiceImplementationDefinitionMap(Map<String, ServiceImplementationDefinition> serviceImplementationDefinitionMap) {
        options.option(ModelOption.serviceImplDefMap, serviceImplementationDefinitionMap);

    }

    public Map<String, ServiceImplementationDefinition> getServiceImplDefMap() {
        return options.option(ModelOption.serviceImplDefMap);
    }

    public void clearServiceImplDef() {
        Map<String, ServiceImplementationDefinition> serviceImplDefMap = options.option(ModelOption.serviceImplDefMap);
        if (null == serviceImplDefMap || serviceImplDefMap.isEmpty()) {
            return;
        }
        serviceImplDefMap.clear();
    }

    public void clearPropertyCollection() {
        Map<String, LinkedHashMap<String, AspectProperty>> map = options.option(ModelOption.propertyCollection);
        if (map == null || map.isEmpty()) {
            return;
        }
        map.clear();
    }

    public void clearServiceHandlerCollection() {
        Map<String, IServiceHandler> map = options.option(ModelOption.serviceHandlerCollection);
        if (map == null || map.isEmpty()) {
            return;
        }
        map.clear();
    }

    protected Map<String, LinkedHashMap<String, AspectProperty>> getPropertyCollection() {
        return options.option(ModelOption.propertyCollection);
    }
}
