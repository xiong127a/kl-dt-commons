package com.zb.kl.kldtskeleton.skeleton;

import cn.hutool.core.convert.Convert;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import com.zb.kl.kldtcommons.common.Constant;
import com.zb.kl.kldtcommons.common.exceptions.CommonException;
import com.zb.kl.kldtcommons.common.exceptions.StatusCode;
import com.zb.kl.kldtcommons.common.exceptions.StatusCodeException;
import com.zb.kl.kldtmetadata.metadata.*;
import com.zb.kl.kldtmetadata.metadata.annotations.*;
import com.zb.kl.kldtmetadata.types.DataSet;
import com.zb.kl.kldtmetadata.types.DataType;
import com.zb.kl.kldtmetadata.types.ModelType;
import com.zb.kl.kldtmetadata.types.TimeValue;
import com.zb.kl.kldtmetadata.types.basictypes.BasicString;
import com.zb.kl.kldtmetadata.types.basictypes.IBasicType;
import com.zb.kl.kldtmetadata.types.collections.KVCollection;
import com.zb.kl.kldtmetadata.utils.EntityUtilities;
import com.zb.kl.kldtppp.entity.dto.TSDBSaveDto;
import com.zb.kl.kldtppp.entity.dto.TSDBSingleAspectQueryDto;
import com.zb.kl.kldtppp.tsdb.TSDBPersistence;
import com.zb.kl.kldtskeleton.digital_system.definition.AbstractDigitalSystemAdapterProvider;
import com.zb.kl.kldtskeleton.entity.DtEvent;
import com.zb.kl.kldtskeleton.entity.LocalStoreInfo;
import com.zb.kl.kldtskeleton.eventrouting.EventRouter;
import com.zb.kl.kldtskeleton.eventrouting.PublisherReference;
import com.zb.kl.kldtskeleton.eventrouting.SubscriberReference;
import com.zb.kl.kldtskeleton.handlers.IServiceHandler;
import com.zb.kl.kldtskeleton.managers.DigitalSystemManager;
import com.zb.kl.kldtskeleton.parser.managers.InternalDigitalSystemManager;
import com.zb.kl.kldtskeleton.service.IEventObserver;
import com.zb.kl.kldtskeleton.service.IEventProvider;
import com.zb.kl.kldtskeleton.service.IPropertyProvider;
import com.zb.kl.kldtskeleton.service.IServiceProvider;
import com.zb.kl.kldtskeleton.utils.*;
import lombok.Getter;
import lombok.Setter;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;


@Setter
@Getter
@KLPropertyDefinitions(properties = {
        @KLPropertyDefinition(code = "name", name = "name", description = "AspectModel name", dataType = "STRING", extraInfos = {"propertyType:Constant", "isReadOnly:true", "isBuiltIn:true"}),
        @KLPropertyDefinition(code = "showName", name = "showName", description = "AspectModel show name", dataType = "STRING", extraInfos = {"propertyType:Constant", "isReadOnly:true", "isBuiltIn:true"}),
        @KLPropertyDefinition(code = "description", name = "description", description = "AspectModel description", dataType = "STRING", extraInfos = {"propertyType:Constant", "isReadOnly:true", "isBuiltIn:true"})
})
@KLAspectModel(name = "AspectModel")
public class AspectModel extends BaseSkeleton implements IServiceProvider, IPropertyProvider, IEventObserver {
    private static final Logger LOG = LoggerFactory.getLogger(AspectModel.class);
    private static final String INIT_PROP_FLAG = "init_prop_flag";
    private static final String DESCRIPTION = "description";
    private static final Set<String> INNER_PROPERTIES;
    private static final EventRouter EVENT_ROUTER;
    //Map<EntityId,Map<PropertyName,AspectProperty>>
    private final Map<String, LinkedHashMap<String, AspectProperty>> propertyCollection = new ConcurrentHashMap<>();
    protected AbstractDigitalSystemAdapterProvider provider;
    private AspectDefinition aspectDefinition;
    private Map<String, PropertyDefinition> propertyDefinitionMap;
    private Map<String, ServiceDefinition> serviceDefinitionsMap;
    private Map<String, ServiceImplementationDefinition> serviceImplementationDefinitionMap;
    private Map<String, SubscriptionDefinition> subscriptionDefinitionMap;
    /*Handler collection*/
    @JsonIgnore
    private Map<String, IServiceHandler> serviceHandlerCollection;
    @JsonIgnore
    /*Event handler collection. EventUid->Handler*/
    private Map<String, List<IServiceHandler>> eventHandlerCollection;
    //被哪个孪生体持有
    @JsonIgnore
    private DigitalTwin digitalTwin;
    //被孪生体绑定时，孪生体的属性名称
    private String digitalTwinPropertyName;
    //被孪生体绑定时，孪生体的属性Id
    private String digitalTwinPropertyId;
    //数字系统id
    private String digitalSystemID;
    private final IgniteCacheAble igniteCacheAble = SpringContextUtil.getBean(IgniteCacheAble.class);
    private final TSDBPersistence tsdbPersistence = SpringContextUtil.getBean(TSDBPersistence.class);
    private static final MinioAble minioComponent = SpringContextUtil.getBean(MinioAble.class);
    //unstructured type
    private final List<String> structuredTypes = Lists.newArrayList(DataType.FILE.name(), DataType.IMAGE.name(), DataType.AUDIO.name(), DataType.VIDEO.name());

    static {
        INNER_PROPERTIES = new HashSet<>(3);
        INNER_PROPERTIES.add("code");
        INNER_PROPERTIES.add("name");
        INNER_PROPERTIES.add(DESCRIPTION);

        EVENT_ROUTER = EventRouter.getInstance();
    }

    public AspectModel() {
    }

    public static AspectModel fromDocument(final AspectDefinition document) throws Exception {
        if (null == document) {
            throw new StatusCodeException(StatusCode.E_BAD_REQUEST, "Cannot create AspectModel due to Document is NULL");
        }

        EntityUtilities.validateEntityName(document.getCode());

        AspectModel entity;
        if (ModelType.DataSchema.equals(document.getModelType())) {
            entity = createDataSchemaModelInstance(document);
        } else {
            entity = createAspectModelInstance(document);
        }

        if (entity == null) {
            throw new StatusCodeException(StatusCode.E_BAD_REQUEST, "Cannot create AspectModel due to skeleton not exists.");
        }

        entity.setId(document.getId());
        entity.setCode(document.getCode());
        entity.setDescription(document.getDescription());
        entity.setAspectDefinition(document);
        entity.setPropertyDefinitionMap(document.getProperties());

        if (ModelType.DataSchema.equals(document.getModelType())) {
            return entity;
        }

        entity.setServiceDefinitionsMap(document.getServices());
        entity.setServiceImplementationDefinitionMap(document.getServiceImplementations());
        entity.setSubscriptionDefinitionsMap(document.getSubscriptions());

        return entity;
    }

    private static AspectModel createDataSchemaModelInstance(AspectDefinition document) throws Exception {
        Class<? extends AspectModel> skeleton = getDataSchemaSkeletonClass(document);

        if (null == skeleton) {
            return null;
        }

        return skeleton.getDeclaredConstructor().newInstance();
    }

    private static Class<? extends AspectModel> getDataSchemaSkeletonClass(AspectDefinition document) throws Exception {
        if (null == document) {
            return null;
        }

        if (null == document.getSkeleton()) {
            //use the aspectModel info if not transfer skeleton info
            return Class.forName(DataSchemaModel.class.getName()).asSubclass(DataSchemaModel.class);
        }

        return Class.forName(document.getSkeleton(), true, DataSchemaModel.class.getClassLoader()).asSubclass(DataSchemaModel.class);
    }

    private static AspectModel createAspectModelInstance(AspectDefinition document) throws Exception {
        Class<? extends AspectModel> skeleton = getSkeletonClass(document);

        if (null == skeleton) {
            return null;
        }

        return skeleton.getDeclaredConstructor().newInstance();
    }

    private static Class<? extends AspectModel> getSkeletonClass(AspectDefinition document) throws ClassNotFoundException {
        if (null == document) {
            return null;
        }

        if (null == document.getSkeleton()) {
            //use the aspectModel info if not transfer skeleton info
            return Class.forName(AspectModel.class.getName()).asSubclass(AspectModel.class);
        }

        return Class.forName(document.getSkeleton(), true, AspectModel.class.getClassLoader()).asSubclass(AspectModel.class);
    }

    public static boolean isInnerProperty(String name) {
        return INNER_PROPERTIES.contains(name);
    }

    @Override
    public final ModelType getModelType() {
        return ModelType.AspectModel;
    }

    /**
     * API for lifecycle
     */
    @Override
    public void initializeEntity() {
        initializeProperties();

        initializeServiceHandlers();
    }

    @Override
    public void cleanupEntity() {
        this.aspectDefinition = null;
        this.propertyDefinitionMap = null;
        this.serviceDefinitionsMap = null;
        this.serviceImplementationDefinitionMap = null;
        this.serviceHandlerCollection = null;
        this.subscriptionDefinitionMap = null;
        this.eventHandlerCollection = null;
    }

    private void initializeServiceHandlers() {

        try {
            Class<? extends AspectModel> clazz = getSkeletonClass(aspectDefinition);

            /* 1.initialize service handler*/
            if (null != serviceHandlerCollection) {
                LOG.warn("AspectModel [{}] [{}] service handler already initialized.", getCode(), serviceHandlerCollection.size());
            } else {
                serviceHandlerCollection = initializeHandlers(this, clazz, serviceImplementationDefinitionMap);
            }

        } catch (Exception ex) {
            LOG.error("AspectModel [{}] initialize failed.", getCode(), ex);

//            throw new RuntimeException(ex);
            throw new RuntimeException(String.format("AspectModel [%s] initialize failed.", getCode()));
        }
    }

    private void initializeSubscriptions() {
        try {
            //孪生体绑定的属性
            Class<? extends AspectModel> clazz = getSkeletonClass(aspectDefinition);
            if (null != eventHandlerCollection) {
                LOG.warn("AspectModel [{}] [{}] event handler already initialized.", getCode(), eventHandlerCollection.size());
                return;
            }

            eventHandlerCollection = new HashMap<>();
            if (null == subscriptionDefinitionMap || subscriptionDefinitionMap.isEmpty()) {
                LOG.warn("AspectModel [{}] none event handler need initialize.", getCode());
                return;
            }

          /*  if (null == provider) {
                LOG.warn("AspectModel [{}]: DigitalSystem not instanceof IEventProvider, initialize subscription will be ignore.", getCode());
                return;
            }*/

            subscriptionDefinitionMap.values().forEach(subscript -> {
                if (!subscript.isEnabled()) {
                    LOG.warn("AspectModel [{}]'s Subscription[{}] disabled, initialize will be ignore.", getCode(), subscript.getCode());
                    return;
                }

                try {
                    //数字系统id
                    String sourceEntityCode = this.getDigitalSystemID();
                    //TODO:
                    IEventProvider eventProvider = DigitalSystemManager.getInstance().getEntity(sourceEntityCode);
                    if (null == eventProvider) {

                        DigitalSystemDefinition systemDefinition = InternalDigitalSystemManager.getInstance().get(sourceEntityCode);
                        if (null == systemDefinition) {
                            throw new RuntimeException("Unknown digital system,digitalSystemId:" + sourceEntityCode);
                        }

                        eventProvider = DigitalSystemManager.getInstance().fromDocument(systemDefinition);

                    }

                    //DigitalSystem#KAFKA#20#KafkaMessageReceivedEvent
                    String eventUid = subscript.generateEventUid(sourceEntityCode);//DigitalSystem#KAFKA#37#dy1

                    IServiceHandler eventHandler = createEventHandler(subscript, eventProvider, clazz, new ObjectMapper());

                    List<IServiceHandler> handlers = getEventHandlers(eventUid);
                    if (null == handlers) {
                        handlers = new ArrayList<>();
                        eventHandlerCollection.put(eventUid, handlers);
                    }

                    handlers.add(eventHandler);

                    //register to EventRouter
                    EVENT_ROUTER.subscribe(new PublisherReference(subscript.getSourceEntity(), sourceEntityCode, subscript.getSourceModelType(), eventProvider),
                            new SubscriberReference(getCode(), getModelType(), this),
                            eventUid,
                            subscript.getEventName());

//                    EVENT_ROUTER.receiveEvent(new SubscriberReference(this), eventUid);
                } catch (Exception e) {
                    LOG.error("Can't create event handler for AspectModel [{}] [errorMsg={}]", getCode(), e.getMessage());

                    throw CommonException.error(String.format("Can't create event handler for AspectModel [%s] [errorMsg=%s] ", getCode(), e.getMessage()));
                }
            });
        } catch (Throwable ex) {
            LOG.error("AspectModel [{}] initialize failed.", getCode());
            throw new RuntimeException(ex);
        }
    }

    protected void initializeProperties() {
        Map<String, PropertyDefinition> propertyDefinitions = getPropertyDefinitionMap();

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
        propertyCollection.put("default_test_properties", default_test_properties);
    }

    /**
     * Get the property value by property name.
     *
     * @param propertyName property name
     * @return The value of the property
     * @throws Exception when the given propertyName is not exists
     */
    @Override
    public IBasicType getPropertyValue(String propertyName) throws Exception {
        if ("code".equals(propertyName)) {
            return new BasicString(getCode());
        } else if ("name".equals(propertyName)) {
            return new BasicString(getName());
        } else if (DESCRIPTION.equals(propertyName)) {
            return new BasicString(getDescription());
        }

        PropertyDefinition definition = propertyDefinitionMap.get(propertyName);

        if (null == definition) {

            LOG.warn("Aspect property [{}] not found in {} [{}] .", propertyName, getDigitalTwin().getCode(), getDigitalTwinPropertyName());
            return null;
        }

        if (null == ThreadLocalUtil.getEntityCode()) {

            Object propValJsonStr = igniteCacheAble.getHashValue(getEntityDataKey(), digitalTwinPropertyName + "_" + propertyName);
            if (ObjectUtil.isNotEmpty(propValJsonStr)) {

                DataType defDataType = DataType.lookup(definition.getDataType());
                TimeValue val = TimeValue.deserialize(Convert.toStr(propValJsonStr), defDataType);

                return val.getValue();
            }

            return null;
        }

        return getPropertyTimeValue(propertyName).getValue();
    }

    public TimeValue getPropertyTimeValue(String propertyName) throws Exception {
        AspectProperty prop = internalGetProperty(propertyName);

        if (null == prop) {
            throw new StatusCodeException(StatusCode.E_NOT_FOUND, "Property [" + propertyName + "] not found in [" + getCode() + "]");
        }

        return prop.getTimeValue();
    }

    /**
     * Set the property value to a property
     * Attention: the setting will be ignored if the thing is not in the running status
     *
     * @param propertyName  property name to be set
     * @param propertyValue property value to be set
     * @throws Exception when the give propertyName is not exists or propertyValue is invalid
     *                   or it is  a readonly property.
     */
    @Override
    public void setPropertyValue(String propertyName, IBasicType propertyValue) throws Exception {
        if (null == propertyValue) {
            LOG.error("Aspect code [{}] propertyName [{}] propertyValue is null, So ignore it.", getCode(), propertyName);

            return;
        }

        PropertyDefinition definition = propertyDefinitionMap.get(propertyName);

        if (null == definition) {

            LOG.warn("Aspect property [{}] not found in {} [{}].", propertyName, getDigitalTwin().getCode(), getDigitalTwinPropertyName());
            return;
        }

        if (null == ThreadLocalUtil.getEntityCode()) { //从事件中获取的推送数据，无法判定当前实体，因此只需在redis中按entityDataId做分组存储即可

            DataType defDataType = DataType.lookup(definition.getDataType());
            if (LOG.isDebugEnabled()) {
                LOG.debug("Set property. {}#{} = {}", getCode(), propertyName,
                        propertyValue == null || propertyValue.getValue() == null ? "null" : propertyValue.getValue());
            }

            IBasicType newValue;
            if (propertyValue != null && propertyValue.getDataType() != defDataType) {
                newValue = DataType.convertToPrimitive(propertyValue.getValue(), defDataType);
            } else {
                newValue = propertyValue;
            }

            TimeValue newTimeValue = new TimeValue(System.currentTimeMillis(), newValue);
            igniteCacheAble.addHashValue(getEntityDataKey(), digitalTwinPropertyName + "_" + propertyName, newTimeValue.serialize());

            return;
        } else if (definition.getIsEntityKey()) {
            LOG.warn("Aspect property [{}] is entity data key in {}[{}], set value will be ignore.", propertyName, getDigitalTwin().getCode(), getDigitalTwinPropertyName());
            return;
        }

        setPropertyValue(propertyName, propertyValue, System.currentTimeMillis());
    }

    /**
     * Set the property value to a property
     * Attention: the setting will be ignored if the thing is not in the running status
     *
     * @param propertyName  property name to be set
     * @param propertyValue property value to be set
     * @param utcMillis timestamp of property value
     * @throws Exception when the give propertyName is not exists or propertyValue is invalid
     *                   or it is  a readonly property.
     */
    public void setPropertyValue(String propertyName, IBasicType propertyValue, long utcMillis) throws Exception {
        if (propertyValue == null || propertyValue.getValue() == null) {
            throw new StatusCodeException(StatusCode.E_BAD_REQUEST, "Property [" + propertyName + "] in [" + getCode() + "] can not set to null");
        }

        initBuildInProperties();

        AspectProperty property = propertyCollection.get(ThreadLocalUtil.getEntityCode()).get(propertyName);
        if (null == property) {
            throw new StatusCodeException(StatusCode.E_NOT_FOUND, "Property [" + propertyName + "] not found in AspectModel[" + getCode() + "]");
        }

        PropertyDefinition definition = propertyDefinitionMap.get(propertyName);

        internalSetProperty(property, propertyValue, utcMillis);

        if ((definition.getIsLogged() || this.digitalTwin.getPropertyDefinition(digitalTwinPropertyName).getIsLogged())) {
            try {
                tsdbPersistence.save(TSDBSaveDto.builder()
                        .abilityCode(ThreadLocalUtil.getAbilityCode())
                        .entityCode(ThreadLocalUtil.getEntityCode())
                        .entityPropCode(getDigitalTwinPropertyName())
                        .aspectAttrCode(propertyName)
                        .propertyValue(propertyValue)
                        .millis(utcMillis).build());
            } catch (Exception e) {
                LOG.error("The entity[entityCode={} entityPropCode={} aspectAttrCode={}] failed to save time series data.",
                        ThreadLocalUtil.getEntityCode(), getDigitalTwinPropertyName(), propertyName);
            }
        }
    }

    /**
     * 获取孪生体实体往redis存储时的key
     * @return
     */
    private String getEntityDataKey() {
        return Constant.DIGITAL_TWIN_ENTITY_PRE + ThreadLocalUtil.getAbilityCode() + ":" + getDigitalTwin().getCode() + ":" + ThreadLocalUtil.getEntityDataId();
    }

    public void initBuildInProperties() {
        Map<String, PropertyDefinition> propertyDefinitions = getPropertyDefinitionMap();

        Map<String, AspectProperty> propertyLinkedHashMap = propertyCollection.computeIfAbsent(ThreadLocalUtil.getEntityCode(), k -> Maps.newLinkedHashMap());

        //Aim at entity data already deleted, but memory data not deleted.
        if (propertyDefinitions.size() != propertyLinkedHashMap.size() || !igniteCacheAble.hasHashKey(getEntityDataKey(), digitalTwinPropertyName + INIT_PROP_FLAG)) {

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
                    hashKey = digitalTwinPropertyName + "_" + propName;

                    TimeValue tv = new TimeValue(null, new BasicString(ThreadLocalUtil.getEntityDataId()));
                    prop.setTimeValue(tv);
                } else {
                    hashKey = digitalTwinPropertyName + "_" + propName;
                }

                propertyLinkedHashMap.put(propName, prop);

                if (!igniteCacheAble.hasHashKey(getEntityDataKey(), digitalTwinPropertyName + INIT_PROP_FLAG) && null != prop.getTimeValue()) {
                    if (null != prop.getTimeValue().getValue() && null == igniteCacheAble.getHashValue(getEntityDataKey(), hashKey)) {
                        //Not need set if already has value, aim at data-driven
                        igniteCacheAble.addHashValue(getEntityDataKey(), hashKey, prop.getTimeValue().serialize());
                    }
                }

            }

            igniteCacheAble.addHashValue(getEntityDataKey(), digitalTwinPropertyName + INIT_PROP_FLAG, INIT_PROP_FLAG);
        }
    }

    private AspectProperty internalGetProperty(String propertyName) throws Exception {
        initBuildInProperties();

        AspectProperty aspectProperty = propertyCollection.get(ThreadLocalUtil.getEntityCode()).get(propertyName);

        Object propValJsonStr = igniteCacheAble.getHashValue(getEntityDataKey(), digitalTwinPropertyName + "_" + propertyName);

        if (ObjectUtil.isNotEmpty(propValJsonStr)) {

            TimeValue val = TimeValue.deserialize(Convert.toStr(propValJsonStr), aspectProperty.getPropertyDefinition().getDataType());

            aspectProperty.setTimeValue(val);
        }

        return aspectProperty;
    }

    private Object getPropertyValue(String propertyName, DataType type) throws Exception {
        IBasicType<?, ?> stringPrimitive = getPropertyValue(propertyName);
        if (stringPrimitive == null) {
            return null;
        }

        try {
            IBasicType<?, ?> basicValue = DataType.convertToPrimitive(stringPrimitive, type);
            return basicValue == null ? null : basicValue.getValue();
        } catch (Exception ex) {
            throw new StatusCodeException(StatusCode.E_DATA_CONVERT, StatusCode.E_DATA_CONVERT.getMessage()
                    + ": Get property [" + getCode() + "#" + propertyName + "] error.", ex);
        }
    }

    /**
     * Get the property definition list, include those defined in parent template.
     *
     * @return The collection of the property definitions
     */
    public Map<String, PropertyDefinition> getPropertyDefinitions() {
        return propertyDefinitionMap;
    }

    /**
     * Get the property's definition by property name, include the one defined in parent template.
     *
     * @param propertyName The property name
     * @return Definition of the property
     */

    public PropertyDefinition getPropertyDefinition(String propertyName) {
        return propertyDefinitionMap.get(propertyName);
    }

    /**
     * Whether the property name is exists, include the existence in parent template.
     *
     * @param propertyName The property name
     * @return true: exists; false: not exists
     */
    @Override
    public boolean hasProperty(String propertyName) {
        if (INNER_PROPERTIES.contains(propertyName)) {
            return true;
        }

        //return igniteCacheAble.hasHashKey(getEntityDataKey(), digitalTwinPropertyName + "_" + propertyName);

        if (null == getPropertyDefinitions() || getPropertyDefinitions().isEmpty()) {
            return false;
        }

        return getPropertyDefinitions().containsKey(propertyName);
    }

    /**
     * Get the property type of a property, and include the one in parent template.
     *
     * @param propertyName The property name
     * @return The type of the property.
     */
    @Override
    public DataType getPropertyType(String propertyName) {
        AspectProperty aspectProperty = propertyCollection.get(ThreadLocalUtil.getEntityCode()).get(propertyName);

        return DataType.lookup(aspectProperty.getPropertyDefinition().getDataType());
    }

    protected void internalSetProperty(AspectProperty property, IBasicType value, long utcMillis) throws Exception {
        PropertyDefinition definition = property.getPropertyDefinition();
        String propertyName = definition.getCode();

        if (definition.getIsEntityKey()) {

            LOG.warn("Aspect property [{}] is entity data key in {}[{}], set value will be ignore.", propertyName, getDigitalTwin().getCode(), getDigitalTwinPropertyName());
            return;
        }
        DataType defDataType = DataType.lookup(definition.getDataType());
        if (LOG.isDebugEnabled()) {
            LOG.debug("Set property. {}#{} = {}", getCode(), propertyName,
                    value == null || value.getValue() == null ? "null" : value.getValue());
        }

        IBasicType newValue;
        if (value != null && value.getDataType() != defDataType) {
            newValue = DataType.convertToPrimitive(value.getValue(), defDataType);
        } else {
            newValue = value;
        }

        // Set value if it is timestamp is same or new
        TimeValue newTimeValue = new TimeValue(utcMillis, newValue);

        TimeValue oldTimeValue = property.getTimeValue();
        long oldTimestamp = oldTimeValue == null || oldTimeValue.getTimestamp() == null ? 0 : oldTimeValue.getTimestamp();

        if (utcMillis >= oldTimestamp) {
            property.setTimeValue(newTimeValue);

            if (definition.getIsPersistent()) {
                igniteCacheAble.addHashValue(getEntityDataKey(), digitalTwinPropertyName + "_" + propertyName, newTimeValue.serialize());
            }
        } else {
            String oldStrValue = oldTimeValue == null || oldTimeValue.getValue() == null ? "NULL" : oldTimeValue.getStringValue();
            String newStrValue = value == null || value.getValue() == null ? "null" : value.getStringValue();

            LOG.warn("Property persistence ignore because timestamp is earlier than the latest. {}#{}. latest: {}#{}, current: {}#{}",
                    getCode(), propertyName,
                    oldTimestamp, oldStrValue, utcMillis, newStrValue);
        }

    }

    /**
     * Execute service by name and parameters.
     *
     * @param serviceCode the service name
     * @param params      parameter list
     * @return The service result in <code>DataSet</code>
     * @throws Exception the given service name not exist or thing is not in start status.
     */
    @Override
    public DataSet executeService(String serviceCode, KVCollection params) throws Exception {
        ServiceDefinition serviceDefinition = getServiceDefinition(serviceCode);

        if (LOG.isDebugEnabled()) {
            StringBuilder sb = new StringBuilder();
            if (params != null) {

                Set<String> paramSet = params.keySet();
                for (String param : paramSet) {
                    sb.append(param).append("=").append(params.getStringValue(param)).append("; ");
                }
            }

            LOG.debug("[{}] Process service start: {}({})", getCode(), serviceCode, params == null ? "NULL..." : sb.toString());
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

        IServiceHandler handler = serviceHandlerCollection.get(serviceCode);

        if (handler != null) {
            return handler.processService(this, params);
        }

        throw new StatusCodeException(StatusCode.E_NOT_IMPLEMENTED, "No service handler defined for service "
                + serviceCode + "] on thing [" + getCode() + "]");
    }

    /**
     * Get the service definition by service name, include the one defined in parent template.
     *
     * @param serviceCode The service name
     * @return Definition of the service
     */
    @Override
    public ServiceDefinition getServiceDefinition(String serviceCode) {
        if (null == serviceDefinitionsMap || serviceDefinitionsMap.isEmpty()) {
            return null;
        }

        return serviceDefinitionsMap.get(serviceCode);
    }

    public IServiceHandler getServiceHandler(String serviceCode) {
        if (null == serviceHandlerCollection) {
            throw new RuntimeException("AspectModel[" + getCode() + "] service handler not initialize.");
        }

        return serviceHandlerCollection.get(serviceCode);
    }

    public void setPropertyDefinitionMap(Map<String, PropertyDefinition> propertyDefinitionMap) {
        this.propertyDefinitionMap = propertyDefinitionMap;
    }

    public void setPropertyDefinitionMap(List<PropertyDefinition> properties) {
        if (null == properties || properties.isEmpty()) {
            return;
        }

        propertyDefinitionMap = properties.stream().peek(propertyDefinition -> {
            //将dataSchema中DataType处理成全大写
            propertyDefinition.setDataType(propertyDefinition.getDataType().toUpperCase(Locale.ROOT));

        }).collect(Collectors.toMap(PropertyDefinition::getCode, p -> p));
    }

    public void setServiceDefinitionsMap(Map<String, ServiceDefinition> serviceDefinitionsMap) {
        this.serviceDefinitionsMap = serviceDefinitionsMap;
    }

    public void setServiceDefinitionsMap(List<ServiceDefinition> serviceDefinitions) {
        if (null == serviceDefinitions || serviceDefinitions.isEmpty()) {
            return;
        }

        serviceDefinitionsMap = serviceDefinitions.stream().collect(Collectors.toMap(ServiceDefinition::getCode, p -> p));
    }


    public void setServiceImplementationDefinitionMap(Map<String, ServiceImplementationDefinition> serviceImplementationDefinitionMap) {
        this.serviceImplementationDefinitionMap = serviceImplementationDefinitionMap;
    }

    public void setServiceImplementationDefinitionMap(List<ServiceImplementationDefinition> serviceImplementationDefinitions) {
        if (null == serviceImplementationDefinitions || serviceImplementationDefinitions.isEmpty()) {
            return;
        }

        serviceImplementationDefinitionMap = serviceImplementationDefinitions.stream().collect(Collectors.toMap(ServiceImplementationDefinition::getCode, p -> p));
    }

    public void callBack(DataSet dataSet, String entityCodeColumnName) {
        setPropertyValue(dataSet, entityCodeColumnName);
    }

    /**
     * 使用dataSet构建aspectModel对象
     *
     * @param dataSet
     */
    public void setPropertyValue(DataSet dataSet) {
        try {
            Integer rowCount = dataSet.rowCount();

            if (!rowCount.equals(1)) {
                LOG.warn("Transfer rowCount must be 1 !");

                return;
            }
        } catch (Exception e) {
            LOG.error("Get dataSet rowCount error !", e);

            throw CommonException.error("Get dataSet rowCount error !");
        }

        List<FieldDefinition> fields = dataSet.getSchema().getFields();
        KVCollection firstRow = dataSet.getFirstRow();

        String name;
        for (FieldDefinition field : fields) {

            if (!firstRow.containsKey(name = field.getCode())) {
                LOG.warn("DataSet don't contains current field [{}] !", name);

                continue;
            }

            try {
                setPropertyValue(name, firstRow.get(name));
            } catch (Exception e) {
                LOG.error("SetPropertyValue error ! name = [{}], value = [{}]", name, firstRow.get(name), e);
            }
        }
    }

    public void setPropertyValue(DataSet dataSet, String entityCodeColumnName) {

        setPropertyValue(dataSet);
    }

    protected void setSubscriptionDefinitionsMap(List<SubscriptionDefinition> subscriptDefins) {
        if (null == subscriptDefins || subscriptDefins.isEmpty()) {
            return;
        }

        subscriptionDefinitionMap = subscriptDefins.stream().collect(Collectors.toMap(SubscriptionDefinition::getCode, sub -> sub));
    }

    @Override
    public void processEvent(DtEvent dtEvent) throws Exception {
        /*LOG.warn("start process Event !");

        if (null == dtEvent) {
            return;
        }

        String eventUid = dtEvent.getEventUid(false);
        List<IServiceHandler> eventHandlers = getEventHandlers(eventUid);
        if (CollUtil.isEmpty(eventHandlers)) {
            LOG.warn("AspectMode[{}] none handler for Event[{}]!", getCode(), eventUid);
            return;
        }

        ThreadLocalUtil.setLocalStoreInfo(LocalStoreInfo.builder()
                .abilityCode(ThreadLocalUtil.getAbilityCode())
                .twinCode(getDigitalTwin().getCode()).build());

        KVCollection payLoad = dtEvent.getPayload();

        for (IServiceHandler handler : eventHandlers) {

            DataSet resultDataSet;
            try {
                resultDataSet = handler.processService(this, payLoad);
            } catch (Exception e) {
                LOG.error("AspectMode[" + getCode() + "] handler Event[" + eventUid + "] failed!", e);
                continue;
            }

            final DataSet dataSet = resultDataSet;
            if (null != dataSet) {
                //数据中有指定唯一标识列则更新该数字模型关联的孪生体
                dataSet.getSchema().getFields().stream().filter(fieldDefinition -> {

                    PropertyDefinition propDef = getPropertyDefinition(fieldDefinition.getCode());
                    if (null == propDef) {
                        return false;
                    }

                    return propDef.getIsEntityKey();
                }).findAny().ifPresent(fieldDefinition -> {
                    String entityDataId = dataSet.getFirstRow().getStringValue(fieldDefinition.getCode());

                    if (StrUtil.isBlank(entityDataId)) {
                        return;
                    }

                    ThreadLocalUtil.setEntityDataId(entityDataId);

                    try {
                        setPropertyValue(dataSet, fieldDefinition.getCode());
                    } finally {
                        ThreadLocalUtil.clear();
                    }
                });
            }
        }

        LOG.warn("Process Event completed!");*/
    }

    @Override
    public Map<String, SubscriptionDefinition> getSubscriptionDefinitions() {

        return subscriptionDefinitionMap;
    }

    protected List<IServiceHandler> getEventHandlers(String eventUid) {

        return eventHandlerCollection.get(eventUid);
    }

    public DataSet getAspectPropertiesValueHis(String aspectPropertyCodes, TSDBSingleAspectQueryDto tsdbSingleAspectQueryDto) {
        List<PropertyDefinition> propertyList = Lists.newArrayList();
        if (StrUtil.isNotBlank(aspectPropertyCodes)) {
            List<String> aspectPropertyCodeList = Arrays.stream(aspectPropertyCodes.split(",")).toList();

            for (String aspectPropertyCode : aspectPropertyCodeList) {
                propertyList.add(propertyDefinitionMap.get(aspectPropertyCode));
            }
        } else {
            propertyList.addAll(aspectDefinition.getProperties());
        }

        tsdbSingleAspectQueryDto.setPropertyDefinitions(propertyList);

        return tsdbPersistence.get(tsdbSingleAspectQueryDto);
    }

    protected DataSet getPropertyValues(Set<String> propertyNames) throws Exception {
        DataSet result = new DataSet();

        KVCollection values = new KVCollection();
        if (null != propertyNames && !propertyNames.isEmpty()) {
            for (String propertyName : propertyNames) {
                if (StringUtils.isBlank(propertyName)) {
                    continue;
                }
                AspectProperty prop = internalGetProperty(propertyName);

                if (prop == null) {
                    throw new StatusCodeException(StatusCode.E_NOT_FOUND, "Property [" + propertyName + "] not found in DigitalModel[" + getCode() + "]");
                }

                result.addField(prop.getPropertyDefinition());
                values.put(propertyName, prop.getTimeValue().getValue());
            }
        } else {
            for (PropertyDefinition propertyDefinition : propertyDefinitionMap.values()) {
                if (INIT_PROP_FLAG.equalsIgnoreCase(propertyDefinition.getCode())) {
                    //not need handle if it's INIT_PROP_FLAG
                    continue;
                }

                if (INNER_PROPERTIES.contains(propertyDefinition.getCode()) || "showName".equals(propertyDefinition.getCode())) {
                    continue;
                }

                AspectProperty prop = internalGetProperty(propertyDefinition.getCode());

                result.addField(propertyDefinition);
                values.put(propertyDefinition.getCode(), prop.getTimeValue().getValue());
            }
        }

        result.addRow(values);

        return result;
    }

    /**
     * Get STRING value for the specified property
     * @param propertyName property name
     * @return the value
     * @throws Exception the give property is not exist or internal error
     */
    @KLServiceDefinition(code = "GetStringPropertyValue", name = "获取数字模型指定字段值", description = "获取数字模型指定字段值")
    @KLServiceResult(code = "result", name = "数字模型指定字段值", description = "数字模型指定字段值", dataType = "STRING")
    public String GetStringPropertyValue(
            @KLServiceParameter(code = "propertyName", name = "数字模型字段名称", description = "数字模型字段名称", dataType = "STRING", extraInfos = {"isRequired:true"}) String propertyName,
            @KLServiceParameter(code = "entityDataId", name = "实体数据id", description = "实体数据id", dataType = "STRING", extraInfos = {"isRequired:false"}) String entityDataId) throws Exception {
        if (!hasProperty(propertyName)) {

            LOG.warn("Property [{}] doesn't exist in aspect[{}]!", propertyName, getCode());

            throw StatusCodeException.error(StatusCode.E_BAD_REQUEST, String.format("Property[%s] doesn't exist in Aspect[%s]", propertyName, getCode()));
        }

        boolean chgToOtherDataGroup = StringUtils.isNotBlank(entityDataId);
        if (chgToOtherDataGroup) {

            LocalStoreInfo newStoreInfo = ThreadLocalUtil.getLocalStoreInfo().clone();
            newStoreInfo.setEntityDataId(entityDataId);

            try (DigitalEntityReserver reserver = new DigitalEntityReserver(newStoreInfo)) {

                return (String) getPropertyValue(propertyName, DataType.STRING);
            }
        }

        return (String) getPropertyValue(propertyName, DataType.STRING);
    }

    @KLServiceDefinition(code = "hasPropertyValue", name = "判断数字模型指定字段是否有值", description = "判断指定实体（数据唯一标识）属性面的指定属性是否有值.")
    @KLServiceResult(code = "result", name = "数字模型指定字段是否有值,有值返回true", description = "判断数字模型指定字段是否有值,如果有值返回true", dataType = "BOOLEAN")
    public Boolean hasPropertyValue(
            @KLServiceParameter(code = "propertyName", name = "propertyName", description = "数字模型字段名称", dataType = "STRING", extraInfos = {"isRequired:true"}) String propertyName,
            @KLServiceParameter(code = "entityDataId", name = "entityDataId", description = "实体数据id", dataType = "STRING", extraInfos = {"isRequired:false"}) String entityDataId) throws Exception {
        if (!hasProperty(propertyName)) {

            LOG.warn("Property [{}] doesn't exist in aspect[{}]!", propertyName, getCode());

            throw StatusCodeException.error(StatusCode.E_BAD_REQUEST, String.format("Property[%s] doesn't exist in Aspect[%s]", propertyName, getCode()));
        }

        boolean chgToOtherDataGroup = StringUtils.isNotBlank(entityDataId);
        if (chgToOtherDataGroup) {

            LocalStoreInfo newStoreInfo = ThreadLocalUtil.getLocalStoreInfo().clone();
            newStoreInfo.setEntityDataId(entityDataId);

            try (DigitalEntityReserver reserver = new DigitalEntityReserver(newStoreInfo)) {

                return null != getPropertyValue(propertyName, DataType.STRING);
            }
        }

        return null != getPropertyValue(propertyName, DataType.STRING);
    }

    /**
     * Set value and timestamp for a property. The value of any data type can be set through string value.
     * @param value property value's in <code>DataSet</code> format
     * @throws Exception the give property is not exist or internal error
     */
    @KLServiceDefinition(code = "SetPropertyValue", name = "给数字模型指定字段赋值", description = "给数字模型指定字段赋值")
    public void setPropertyValue(
            @KLServiceParameter(code = "propertyName", name = "数字模型字段名称", description = "数字模型字段名称", dataType = "STRING", extraInfos = {"isRequired:true"}) String propertyName,
            @KLServiceParameter(code = "timestamp", name = "时间戳(单位为毫秒)", description = "Timestamp in milliseconds that defaults to the current time of the server", dataType = "LONG") Long timestamp,
            @KLServiceParameter(code = "value", name = "字段值", description = "字段值", dataType = "STRING", extraInfos = {"isRequired:true"}) String value,
            @KLServiceParameter(code = "entityDataId", name = "实体数据id", description = "实体数据id", dataType = "STRING", extraInfos = {"isRequired:false"}) String entityDataId) throws Exception {
        if (StringUtils.isBlank(propertyName)) {
            throw new StatusCodeException(StatusCode.E_BAD_REQUEST, "Parameter \"propertyName\" + must be set.");
        }

        PropertyDefinition definition = getPropertyDefinition(propertyName);

        if (definition == null) {
            throw new StatusCodeException(StatusCode.E_NOT_FOUND, "Property [" + propertyName + "] not found in [" + getCode() + "]");
        }

        long currentTime;

        if (timestamp == null) {
            currentTime = System.currentTimeMillis();
        } else {
            currentTime = timestamp;
        }

        IBasicType defValue = null;

        if (null != value) {
            defValue = DataType.convertToPrimitive(value, DataType.lookup(definition.getDataType()));
        }

        boolean chgToOtherDataGroup = StringUtils.isNotBlank(entityDataId);
        if (chgToOtherDataGroup) {

            LocalStoreInfo newStoreInfo = ThreadLocalUtil.getLocalStoreInfo().clone();
            newStoreInfo.setEntityDataId(entityDataId);

            try (DigitalEntityReserver reserver = new DigitalEntityReserver(newStoreInfo)) {

                igniteCacheAble.addHashValue(getEntityDataKey(), digitalTwinPropertyName + "_" + propertyName,
                        new TimeValue(System.currentTimeMillis(), defValue).serialize());
            }
        } else {
            setPropertyValue(propertyName, defValue, currentTime);
        }
    }

    /**
     * Get the value of multiple specified properties
     * @param propertyNames Comma-separated property names, and blank for all properties. For example : prop1,prop2
     * @return the value
     * @throws Exception the give property is not exist or internal error
     */
    @KLServiceDefinition(code = "GetMultiPropertyValue", name = "获取数字模型多个指定字段值", description = "获取数字模型多个指定字段值")
    @KLServiceResult(code = "result", name = "字段值", description = "字段值", dataType = "DATASET")
    public DataSet getMultiPropertyValue(
            @KLServiceParameter(code = "propertyNames", name = "数字模型字段名称", description = "数字模型字段名称,多个用英文逗号隔开,不传返回所有字段值", dataType = "STRING") String propertyNames
    ) throws Exception {
        Set<String> names = null;
        if (StringUtils.isNotBlank(propertyNames)) {
            names = Sets.newHashSet(propertyNames.split(","));
        }

        return getPropertyValues(names);
    }
}
