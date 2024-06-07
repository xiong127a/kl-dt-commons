package com.zb.kl.kldtcommons.skeleton;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.convert.Convert;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import com.zb.kl.kldtcommons.common.Constant;
import com.zb.kl.kldtcommons.common.exceptions.StatusCode;
import com.zb.kl.kldtcommons.common.exceptions.StatusCodeException;
import com.zb.kl.kldtcommons.common.utils.EntityUtilities;
import com.zb.kl.kldtcommons.digital_system.definition.AbstractDigitalSystemAdapterProvider;
import com.zb.kl.kldtcommons.digital_system.definition.DigitalSystem;
import com.zb.kl.kldtcommons.entity.DigitalTwinEntity;
import com.zb.kl.kldtcommons.entity.LocalStoreInfo;
import com.zb.kl.kldtcommons.managers.BaseManager;
import com.zb.kl.kldtcommons.service.IPropertyProvider;
import com.zb.kl.kldtcommons.service.IServiceProvider;
import com.zb.kl.kldtcommons.enums.DigitalTwinStatus;
import com.zb.kl.kldtcommons.handlers.DigitalTwinInitScriptHandler;
import com.zb.kl.kldtcommons.handlers.IServiceHandler;
import com.zb.kl.kldtcommons.managers.AspectModelManager;
import com.zb.kl.kldtcommons.managers.DigitalSystemManager;
import com.zb.kl.kldtcommons.mapper.DigitalTwinEntityMapper2;
import com.zb.kl.kldtcommons.metadata.*;
import com.zb.kl.kldtcommons.metadata.annotations.*;
import com.zb.kl.kldtcommons.types.DataSet;
import com.zb.kl.kldtcommons.types.DataType;
import com.zb.kl.kldtcommons.types.ModelType;
import com.zb.kl.kldtcommons.types.TimeValue;
import com.zb.kl.kldtcommons.types.basictypes.*;
import com.zb.kl.kldtcommons.types.collections.KVCollection;
import com.zb.kl.kldtcommons.types.collections.KVCollectionList;
import com.zb.kl.kldtcommons.utils.DigitalEntityReserver;
import com.zb.kl.kldtcommons.utils.InetAddressUtil;
import com.zb.kl.kldtcommons.utils.RedisUtil;
import com.zb.kl.kldtcommons.utils.ThreadLocalUtil;
import org.apache.commons.lang3.StringUtils;
import org.redisson.Redisson;
import org.redisson.api.RedissonClient;
import org.redisson.config.ClusterServersConfig;
import org.redisson.config.Config;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.json.JSONObject;

import java.net.UnknownHostException;
import java.time.Duration;
import java.util.*;
import java.util.stream.Collectors;

@KLPropertyDefinitions(properties = {
        @KLPropertyDefinition(name = "name", description = "DigitalTwin name", dataType = "STRING", extraInfos = {"propertyType:Constant", "isReadOnly:true", "isBuiltIn:true"}),
        @KLPropertyDefinition(name = "showName", description = "DigitalTwin show name", dataType = "STRING", extraInfos = {"propertyType:Constant", "isReadOnly:true", "isBuiltIn:true"}),
        @KLPropertyDefinition(name = "description", description = "DigitalTwin description", dataType = "STRING", extraInfos = {"propertyType:Constant", "isReadOnly:true", "isBuiltIn:true"}),
        @KLPropertyDefinition(name = "parentName", description = "Parent name of the DigitalTwin", dataType = "STRING", extraInfos = {"propertyType:Constant", "isReadOnly:true", "isBuiltIn:true"})
})
@KLDigitalTwin(name = "DigitalTwin")
public class DigitalTwin extends BaseSkeleton implements IServiceProvider, IPropertyProvider {

    private static final String ADD_TWIN_ENTITY_SERVICE = "addTwinEntity";
    private static final Logger LOG = LoggerFactory.getLogger(DigitalTwin.class);


    private static final String SET_ASPECT_PROP_VALUES_DESC = "Aspect property values in JSON format:\n"
            + "{\n"
            + "  \"<propertyName1>\": <value1>,\n"
            + "  \"<propertyName2>\": <value2>\n"
            + "  ...\n"
            + "}";


    private static final Set<String> INNER_PROPERTIES;

    /**
     * 流程id
     */
    private String processCode;

    private String parentName;

    /**
     * 孪生体实体初始化脚本
     */
    private String code;

    /**
     * 是否对外提供服务
     */
    private boolean outsideService = false;

    /**
     * 孪生体状态:
     *      1-active,可以对外提供服务
     */
    private Integer status;

    private TwinningDefinition twinningDefinition;

    private Map<String, PropertyDefinition> propertyDefinitionMap;

    protected Map<String, PropertyBindingDefinition> propertyBindingDefinitionMap;

    private Map<String, ServiceDefinition> serviceDefinitionMap;

    private Map<String, ServiceImplementationDefinition> serviceImplementationDefinitionMap;

    /*DigitalTwin properties*/
    private LinkedHashMap<String, DigitalTwinProperty> propertyCollection;

    private Map<String, AspectModel> propName2AspectCollection = new HashMap<>();

    /*Handler collection*/
    private Map<String, IServiceHandler> serviceHandlerCollection;

    private static final DigitalTwinInitScriptHandler initScriptHandler = new DigitalTwinInitScriptHandler();

    private final BaseManager<AspectModel, AspectDefinition> aspectModelManager = AspectModelManager.getInstance();

    private final BaseManager<DigitalSystem, DigitalSystemDefinition> digitalSystemManager = DigitalSystemManager.getInstance();

    private DigitalTwinEntityMapper2 digitalTwinEntityMapper;

    private static final ObjectMapper objectMapper = new ObjectMapper();

//    private static final RedissonClient redissonClient = getRedissonClient();

    private String abilityCenterCode;

    /**
     * 孪生体所在节点ip
     */
    private String hostAddress;

    static {
        INNER_PROPERTIES = new HashSet<>(4);
        INNER_PROPERTIES.add("name");
        INNER_PROPERTIES.add("showName");
        INNER_PROPERTIES.add("description");
        INNER_PROPERTIES.add("parentName");
    }

    public DigitalTwin() {
    }

    @Override
    public final ModelType getModelType() {
        return ModelType.DigitalTwin;
    }

    @Override
    public final void initializeEntity() {
        initializeProperties();

        initScriptHandler.initializeHandler(getCode());

        initializeHandlers();

        this.setStatus(DigitalTwinStatus.INITIALIZE_ENTITY.getCode());
    }

    public void startDigitalTwin() {
        //查看孪生体是否存在之前的状态
        if (RedisUtil.hasHashKey(getAbilityTwinProcessCode(), hostAddress)) {
            Object digitalTwinStatus = RedisUtil.getHashValue(getAbilityTwinProcessCode(), hostAddress);

            if (null != digitalTwinStatus) {
                this.setStatus(Convert.toInt(digitalTwinStatus));
            }
        } else {
            this.setStatus(DigitalTwinStatus.START.getCode());

            //执行引擎重启时恢复孪生体状态
            RedisUtil.addHashValue(getAbilityTwinProcessCode(), hostAddress, DigitalTwinStatus.START.getCode());

            //网关使用该数据查询调用孪生体服务节点ip，孪生体跨节点调用时使用（仅保存可提供服务的孪生体ip）
            RedisUtil.addHashValue(getAbilityAndTwinName(), hostAddress, processCode);

            //网关恢复时使用该数据进行重建
            RedisUtil.addHashValue(getAbilityAndProcessCode(), getId(), hostAddress);

            //孪生体更新时使用
            RedisUtil.addHashValue(getUpdateKey(), hostAddress, DigitalTwinStatus.START.getCode());
        }
    }

    public void stopDigitalTwin() {
        this.setStatus(DigitalTwinStatus.DISABLE.getCode());

        RedisUtil.hashDelete(getAbilityTwinProcessCode(), hostAddress);
        RedisUtil.hashDelete(getAbilityAndTwinName(), hostAddress);
    }

    public void onLineDigitalTwin() {
        this.setStatus(DigitalTwinStatus.START.getCode());

        RedisUtil.addHashValue(getAbilityTwinProcessCode(), hostAddress, DigitalTwinStatus.START.getCode());
        RedisUtil.addHashValue(getAbilityAndTwinName(), hostAddress, processCode);
        RedisUtil.addHashValue(getUpdateKey(), hostAddress, DigitalTwinStatus.START.getCode());
    }

    public void offLineDigitalTwin() {
        this.setStatus(DigitalTwinStatus.DISABLE.getCode());

        RedisUtil.addHashValue(getAbilityTwinProcessCode(), hostAddress, DigitalTwinStatus.DISABLE.getCode());
        RedisUtil.hashDelete(getAbilityAndTwinName(), hostAddress);
        //孪生体更新时使用
        RedisUtil.addHashValue(getUpdateKey(), hostAddress, DigitalTwinStatus.DISABLE.getCode());
    }

    @Override
    public void cleanupEntity() {
        this.parentName = null;
        this.twinningDefinition = null;
        this.propertyDefinitionMap = null;
        this.propertyBindingDefinitionMap = null;
        this.serviceDefinitionMap = null;
        this.serviceImplementationDefinitionMap = null;
        this.propertyCollection = null;
        this.serviceHandlerCollection = null;

        Long abilityAndTwinNameResult = RedisUtil.hashDelete(getAbilityTwinProcessCode(), hostAddress);
        Long abilityAndProcessCodeResult = RedisUtil.hashDelete(getAbilityAndProcessCode(), getId());
        Long updateKeyResult = RedisUtil.hashDelete(getUpdateKey(), hostAddress);

        LOG.info("getAbilityAndTwinName() =  [{}], hostAddress = [{}], abilityAndTwinNameResult = [{}]", getAbilityAndTwinName(), hostAddress, abilityAndTwinNameResult);
        LOG.info("getAbilityAndProcessCode() =  [{}], getId() = [{}], abilityAndProcessCodeResult = [{}]", getAbilityAndProcessCode(), getId(), abilityAndProcessCodeResult);
        LOG.info("getUpdateKey() =  [{}], hostAddress = [{}], updateKeyResult = [{}]", getUpdateKey(), hostAddress, updateKeyResult);
    }

    public final void initializeHandlers() {
        try {
            Class<? extends DigitalTwin> clazz = getSkeletonClass(twinningDefinition);

            /* 1.initialize handler*/
            if (null != serviceHandlerCollection) {
                LOG.warn("DigitalTwin [{}] [{}] handler already initialized.", getName(), serviceHandlerCollection.size());
            } else {
                serviceHandlerCollection = initializeHandlers(this, clazz, serviceImplementationDefinitionMap);
            }

        } catch (Exception ex) {
            LOG.error("DigitalTwin [{}] initialize failed.", getName());

            throw new RuntimeException(ex);
        }
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    private static DigitalTwin createDigitalTwinInstance(TwinningDefinition document) throws Exception {
        Class<? extends DigitalTwin> skeleton = getSkeletonClass(document);

        if (null == skeleton) {
            return null;
        }

        return skeleton.getDeclaredConstructor().newInstance();
    }

    private static Class<? extends DigitalTwin> getSkeletonClass(TwinningDefinition document) throws ClassNotFoundException {

        if (null == document || null == document.getSkeleton()) {

            return null;
        }

        ClassLoader classLoader = document.getClassLoader();
        if (null == classLoader) {

            classLoader = DigitalTwin.class.getClassLoader();
        }

        return Class.forName(document.getSkeleton(), true, classLoader).asSubclass(DigitalTwin.class);
    }

    /**
     * Get the template name of the thing
     *
     * @return template name
     */
    public String getTemplateName() {
        return this.parentName;
    }

    private void setTemplateName(String value) {
        this.parentName = value;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    //    @KLServiceDefinition(name = "GetTemplate", description = "Get template name of the thing")
//    @KLServiceResult(name = "result", description = "template", dataType = "STRING")
    public String getTemplate() {
        return this.parentName;
    }


    /**
     * Get the property value by property name.
     *
     * @param propertyName property name
     * @return The value of the property
     * @throws Exception when the given propertyName is not exists
     */
    public IBasicType getPropertyValue(String propertyName, String aspectPropName) throws Exception {

        return getProperty(propertyName).getTimeValue(aspectPropName).getValue();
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
    public void setPropertyValue(String propertyName, String aspectPropName, IBasicType propertyValue) throws Exception {
        setPropertyValue(propertyName, aspectPropName, propertyValue, System.currentTimeMillis());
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
    public void setPropertyValue(String propertyName, String aspectPropName, IBasicType propertyValue, long utcMillis) throws Exception {
        DigitalTwinProperty property = getProperties().get(propertyName);

        if (property == null) {
            throw new StatusCodeException(StatusCode.E_NOT_FOUND, "Property [" + propertyName + "] not found in [" + getName() + "]");
        }

        if (propertyValue == null || propertyValue.getValue() == null) {
            throw new StatusCodeException(StatusCode.E_BAD_REQUEST, "Property [" + propertyName + "] in [" + getName() + "] can not set to null");
        }

        internalSetProperty(property, aspectPropName, propertyValue, utcMillis);
    }

    private Map<String, DigitalTwinProperty> getProperties() {
        if (null == propertyCollection) {
            return null;
        }

        return propertyCollection;
    }

    public DigitalTwinProperty internalGetProperty(String propertyName) {
        if (null == propertyCollection) {
            return null;
        }

        return propertyCollection.get(propertyName);
    }

    private DigitalTwinProperty getProperty(String propertyName) {
        return internalGetProperty(propertyName);
    }

    private Object getPropertyValue(String propName, String aspectPropName, DataType type) throws Exception {
        IBasicType stringPrimitive = getPropertyValue(propName, aspectPropName);

        if (stringPrimitive == null) {
            return null;
        }

        try {
            IBasicType<?, ?> basicValue = DataType.convertToPrimitive(stringPrimitive, type);

            return basicValue == null ? null : basicValue.getValue();
        } catch (Exception ex) {
            throw new StatusCodeException(StatusCode.E_DATA_CONVERT, StatusCode.E_DATA_CONVERT.getMessage()
                    + ": Get property [" + getName() + "#" + propName + "#" + aspectPropName + "] error.", ex);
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
        DigitalTwinProperty digitalTwinProperty = propertyCollection.get(propertyName);

        if (null == digitalTwinProperty) {
            LOG.warn("孪生体: [{}], 属性: [{}] 未找到", getName(), propertyName);

            return null;
        }

        return digitalTwinProperty.getPropertyDefinition();
    }

    /**
     * Whether the property name is exists, include the existence in parent template.
     *
     * @param propertyName The property name
     * @return true: exists; false: not exists
     */
    @Override
    public boolean hasProperty(String propertyName) {
        //如果是内置属性
        if (INNER_PROPERTIES.contains(propertyName)) {
            return true;
        }

        if (null == propertyCollection) {
            return false;
        }

        return propertyCollection.containsKey(propertyName);
    }

    /**
     * Get the property type of a property, and include the one in parent template.
     *
     * @param propertyName The property name
     * @return The type of the property.
     */
    @Override
    public DataType getPropertyType(String propertyName) {
        if (INNER_PROPERTIES.contains(propertyName)) {
            return DataType.STRING;
        }

        if (null == propertyCollection) {
            return DataType.NOTHING;
        }

        DigitalTwinProperty prop = propertyCollection.get(propertyName);
        if (null != prop) {
            return DataType.lookup(prop.getPropertyDefinition().getDataType());
        }

        return DataType.NOTHING;
    }

    @Override
    public AspectModel getAspect(String propertyName) throws Exception {
        if (null == propertyCollection) {
            return null;
        }

        DigitalTwinProperty prop = propertyCollection.get(propertyName);
        if (null == prop) {
            return null;
        }

        if (DataType.ASPECT != prop.getDataType()) {
            throw new Exception("Property[" + propertyName + "] in DigitalTwin[" + getName() + "] is not a AspectModel.");
        }

        return prop.getAspectModel();
    }


    @Override
    public void setAspectValue(String propertyName, DataSet data) throws Exception {
        AspectModel aspectModel = getAspectModel(propertyName);

        if (null != aspectModel) {
            aspectModel.setPropertyValue(data);
        }
    }

    @Override
    public DataSet getAspectValue(String propertyName, String... aspectPropNames) throws Exception {

        AspectModel aspectModel = getAspectModel(propertyName);

        if (null != aspectModel) {
            return aspectModel.getPropertyValues(Sets.newHashSet(aspectPropNames));
        }

        return new DataSet();
    }

    @KLServiceDefinition(name = "setPropertyValues", description = "Set values for properties of aspect.")
    public void setPropertyValues(
            @KLServiceParameter(name = "propertyName", description = "Property name", dataType = "STRING", extraInfos = {"isRequired:true"}) String propertyName,
            @KLServiceParameter(name = "aspectPropValues", description = SET_ASPECT_PROP_VALUES_DESC, dataType = "JSON", extraInfos = {"isRequired:true"}) JSONObject values,
            @KLServiceParameter(name = "entityCode", description = "entity code by this digital twin", dataType = "STRING", extraInfos = {"isRequired:false"}) String entityCode
    ) throws Exception {

        boolean chgToOtherEntity = StringUtils.isNotBlank(entityCode);
        if (chgToOtherEntity && !hasTwinEntity(entityCode)) {

            LOG.warn("EntityCode [{}] doesn't exist!", entityCode);

            throw StatusCodeException.error(StatusCode.E_BAD_REQUEST, "EntityCode doesn't exist!");
        }

        if (chgToOtherEntity) {
            String entityDataId = RedisUtil.getValue(Constant.RELATION_ENTITY_MAPPING_PRE + entityCode);
            assert StringUtils.isNotBlank(entityDataId) : "Entity data id is lost.";

            LocalStoreInfo newStoreInfo = ThreadLocalUtil.getLocalStoreInfo().clone();
            newStoreInfo.setEntityId(entityCode);
            newStoreInfo.setEntityDataId(entityDataId);

            try (DigitalEntityReserver reserver = new DigitalEntityReserver(newStoreInfo)) {

                rawSetPropertyByJSON(propertyName, values, (jsonObject, aspectPropName, dataType, currentTime) -> {

                    Object jsonValue = jsonObject.get(aspectPropName);
                    if (jsonValue == null) {
                        throw new StatusCodeException(StatusCode.E_BAD_REQUEST, "Property [" + aspectPropName + "] in [" + getName() + "." + propertyName + "] can not set to null");
                    }

                    IBasicType localValue = DataType.convertToPrimitive(jsonValue, dataType);
                    return new TimeValue(currentTime, localValue);
                });
            }
        } else {
            rawSetPropertyByJSON(propertyName, values, (jsonObject, aspectPropName, dataType, currentTime) -> {

                Object jsonValue = jsonObject.get(aspectPropName);
                if (jsonValue == null) {
                    throw new StatusCodeException(StatusCode.E_BAD_REQUEST, "Property [" + aspectPropName + "] in [" + getName() + "." + propertyName + "] can not set to null");
                }

                IBasicType localValue = DataType.convertToPrimitive(jsonValue, dataType);
                return new TimeValue(currentTime, localValue);
            });
        }
    }

    private void rawSetPropertyByJSON(String propName, JSONObject values, JSONPropertyValueParser<JSONObject, String, DataType, Long, TimeValue> parser) throws Exception {

        if (values == null) {

            throw new StatusCodeException(StatusCode.E_BAD_REQUEST, "The parameter [values] is empty");
        }

        Iterator<String> aspectPropNames = values.keys();
        if (aspectPropNames == null || !aspectPropNames.hasNext()) {
            throw new StatusCodeException(StatusCode.E_BAD_REQUEST, "Parse [values] error, check the format please.");
        }

        AspectModel aspectModel = getAspectModel(propName);
        if (null == aspectModel) {

            throw new StatusCodeException(StatusCode.E_BAD_REQUEST, "Property [" + propName + "] not founded in [" + getName() + "]");
        }

        Map<String, PropertyDefinition> aspectPropDefMap = aspectModel.getPropertyDefinitions();

        long currentTime = System.currentTimeMillis();
        Map<String, TimeValue> localProperties = new HashMap<>();
        while (aspectPropNames.hasNext()) {

            String aspectPropName = aspectPropNames.next();
            PropertyDefinition aspectPropDef = aspectPropDefMap.get(aspectPropName);
            if (null == aspectPropDef) {

                LOG.warn("Aspect property [" + aspectPropName + "] not founded in " + getName() + "[" + propName + "], set value will be ignore.");
                continue;
            }

            if (aspectPropDef.getIsEntityKey()) {

                LOG.warn("Aspect property [" + aspectPropName + "] is entity data key in " + getName() + "[" + propName + "], set value will be ignore.");
                continue;
            }

            DataType dataType = DataType.lookup(aspectPropDef.getDataType());

            TimeValue timeValue = parser.apply(values, aspectPropName, dataType, currentTime);
            localProperties.put(aspectPropName, timeValue);
        }

        for (Map.Entry<String, TimeValue> entry : localProperties.entrySet()) {

            TimeValue timeValue = entry.getValue();

            setPropertyValue(propName, entry.getKey(), timeValue.getValue(), timeValue.getTimestamp());
        }
    }

    private interface JSONPropertyValueParser<T1, T2, T3, T4, R> {
        R apply(T1 t1, T2 t2, T3 t3, T4 t4) throws Exception;
    }


    /**
     * Set value and timestamp for a property. The value of any data type can be set through string value.
     * @param value property value's in <code>DataSet</code> format
     * @throws Exception the give property is not exist or internal error
     */
    @KLServiceResult(name = "result", description = "invoke result", dataType = "BOOLEAN")
    @KLServiceDefinition(name = "SetPropertyValue", description = "Set current property value and timestamp for a property")
    public void setPropertyValue(
            @KLServiceParameter(name = "propertyName", description = "Property name", dataType = "STRING", extraInfos = {"isRequired:true"}) String propertyName,
            @KLServiceParameter(name = "aspectPropName", description = "Aspect model Property name", dataType = "STRING", extraInfos = {"isRequired:true"}) String aspectPropName,
            @KLServiceParameter(name = "timestamp", description = "Timestamp in milliseconds that defaults to the current time of the server", dataType = "TIMESTAMP") Long timestamp,
            @KLServiceParameter(name = "value", description = "Property value", dataType = "STRING", extraInfos = {"isRequired:true"}) String value
    ) throws Exception {
        if (StringUtils.isBlank(propertyName)) {
            throw new StatusCodeException(StatusCode.E_BAD_REQUEST, "Parameter \"propertyName\" + must be set.");
        }

        PropertyDefinition definition = getPropertyDefinition(propertyName);
        if (definition == null) {
            throw new StatusCodeException(StatusCode.E_NOT_FOUND, "Property [" + propertyName + "] not found in [" + getName() + "]");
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

        setPropertyValue(propertyName, aspectPropName, defValue, currentTime);
    }

    protected void internalSetProperty(DigitalTwinProperty property, String aspectPropName, IBasicType value, long utcMillis) throws Exception {
        PropertyDefinition definition = property.getPropertyDefinition();
        String propertyName = definition.getName();

        if (LOG.isDebugEnabled()) {
            LOG.debug("Set property. {}#{} = {}", getName(), propertyName,
                    value == null || value.getValue() == null ? "null" : value.getValue());
        }

        property.setTimeValue(aspectPropName, value, utcMillis);
    }

    /**
     * Execute by name and parameters.
     *
     * @param serviceName the name
     * @param params      parameter list
     * @return The result in <code>DataSet</code>
     * @throws Exception the given name not exist or thing is not in start status.
     */
    @Override
    public DataSet executeService(String serviceName, KVCollection params) throws Exception {

        //check environment
        boolean isAddEntityReq = StringUtils.equals(ADD_TWIN_ENTITY_SERVICE, serviceName);
        if (!isAddEntityReq) {
            if (!ThreadLocalUtil.isDigitalTwinInfoIntact()) {

                throw new StatusCodeException(StatusCode.E_BAD_REQUEST, "Execute base environment is not intact[" + ThreadLocalUtil.print() + "]");
            }

        } else {

            if (!ThreadLocalUtil.isIntact()) {
                throw new StatusCodeException(StatusCode.E_BAD_REQUEST, "Execute environment is not intact[" + ThreadLocalUtil.print() + "]");
            }
        }


        params = getKvCollection(serviceName, params);

        IServiceHandler handler = serviceHandlerCollection.get(serviceName);

        if (handler != null) {
            return handler.processService(this, params);
        }

        throw new StatusCodeException(StatusCode.E_NOT_IMPLEMENTED, "No handler defined for "
                + serviceName + "] on thing [" + getName() + "]");
    }

    protected KVCollection getKvCollection(String serviceName, KVCollection params) throws StatusCodeException {
        ServiceDefinition serviceDefinition = getServiceDefinition(serviceName);

        if (LOG.isDebugEnabled()) {
            StringBuilder sb = new StringBuilder();
            if (params != null) {

                Set<String> paramSet = params.keySet();
                for (String param : paramSet) {
                    sb.append(param).append("=").append(params.getStringValue(param)).append("; ");
                }
            }

            LOG.debug("[{}] Process start: {}({})", getName(), serviceName, params == null ? "NULL..." : sb.toString());
        }

        if (null == serviceDefinition) {
            throw new StatusCodeException(StatusCode.E_NOT_IMPLEMENTED,
                    "DigitalTwin [" + getName() + "] does not implement [" + serviceName + "]");
        }

        if (params == null) {
            params = new KVCollection();
        }

        for (FieldDefinition parameter : serviceDefinition.getParameters()) {
            if (!params.containsKey(parameter.getName())) {
                IBasicType<?, ?> defaultValue = parameter.getDefaultValue();

                if (defaultValue != null) {
                    params.put(parameter.getName(), defaultValue);
                }
            }
        }
        return params;
    }

    /**
     * Get the definition list, include those defined in parent template.
     *
     * @return The definition list
     */
    public Map<String, ServiceDefinition> getServiceDefinitions() {
        return serviceDefinitionMap;
    }

    /**
     * Get the definition by name, include the one defined in parent template.
     *
     * @param serviceName The name
     * @return Definition of the service
     */
    @Override
    public ServiceDefinition getServiceDefinition(String serviceName) {
        return serviceDefinitionMap.get(serviceName);
    }

    public Map<String, ServiceImplementationDefinition> getServiceImplDefinitions() {
        return serviceImplementationDefinitionMap;
    }

    public IServiceHandler getServiceHandler(String serviceName) {
        if (null == serviceHandlerCollection) {

            throw new RuntimeException("DigitalTwin[" + getName() + "] handler not initialize.");
        }

        return serviceHandlerCollection.get(serviceName);
    }

    public static DigitalTwin fromDocument(final TwinningDefinition document) throws Exception {
        if (null == document) {
            throw new StatusCodeException(StatusCode.E_BAD_REQUEST, "Cannot create DigitalTwin due to Document is NULL");
        }

        EntityUtilities.validateEntityName(document.getName());

        String templateName = document.getParentId();

        DigitalTwin entity = createDigitalTwinInstance(document);
        if (entity == null) {
            throw new StatusCodeException(StatusCode.E_BAD_REQUEST, "Cannot create DigitalTwin due to skeleton of template [" + templateName + "] not exists.");
        }

        entity.setId(document.getId());
        entity.setName(document.getName());
        entity.setShowName(document.getShowName());
        entity.setDescription(document.getDescription());
        entity.setPropertyDefinitionMap(document.getProperties());
        entity.setPropertyBindingDefinitionMap(document.getPropertyBindings());
        entity.setServiceDefinitionMap(document.getServices());
        entity.setServiceImplementationDefinitionMap(document.getServiceImplementations());
        entity.setTwinningDefinition(document);
        entity.setTemplateName(document.getParentId());
        entity.setCode(document.getCode());
        entity.setAbilityCenterCode(document.getCentre());

        try {
            String hostAddress = InetAddressUtil.getLocalHostLANAddress().getHostAddress();

            entity.setHostAddress(hostAddress);
        } catch (UnknownHostException e) {
            LOG.error("Get local host error ! Set local host to redis error !", e);
        }

        return entity;
    }

    @Override
    public IBasicType getPropertyValue(String propertyName) throws Exception {
        if ("name".equals(propertyName)) {
            return new BasicString(getName());
        } else if ("description".equals(propertyName)) {
            return new BasicString(getDescription());
        } else if ("showName".equals(propertyName)) {
            return new BasicString(getShowName());
        } else {
            return new BasicString(getParent());
        }
    }

    public static boolean isInnerProperty(String name) {
        return INNER_PROPERTIES.contains(name);
    }

    public Map<String, PropertyDefinition> getPropertyDefinitionMap() {
        return propertyDefinitionMap;
    }

    public void setPropertyDefinitionMap(List<PropertyDefinition> propertyDefinitions) {
        if (null == propertyDefinitions || propertyDefinitions.isEmpty()) {
            return;
        }

        this.propertyDefinitionMap = propertyDefinitions.stream().collect(Collectors.toMap(PropertyDefinition::getName, p -> p));
    }

    public Map<String, PropertyBindingDefinition> getPropertyBindingDefinitionMap() {
        return propertyBindingDefinitionMap;
    }

    public void setPropertyBindingDefinitionMap(List<PropertyBindingDefinition> bindingDocuments) {
        if (null == bindingDocuments || bindingDocuments.isEmpty()) {
            return;
        }

        this.propertyBindingDefinitionMap = bindingDocuments.stream().collect(Collectors.toMap(PropertyBindingDefinition::getName, p -> p));
    }

    public Map<String, ServiceDefinition> getServiceDefinitionMap() {
        return serviceDefinitionMap;
    }

    public void setServiceDefinitionMap(List<ServiceDefinition> serviceDefinitions) {
        if (null == serviceDefinitions || serviceDefinitions.isEmpty()) {
            return;
        }

        this.serviceDefinitionMap = serviceDefinitions.stream().collect(Collectors.toMap(ServiceDefinition::getName, p -> p));
    }

    public Map<String, ServiceImplementationDefinition> getServiceImplementationDefinitionMap() {
        return serviceImplementationDefinitionMap;
    }

    public void setServiceImplementationDefinitionMap(List<ServiceImplementationDefinition> serviceImplementationDefinitions) {
        if (null == serviceImplementationDefinitions || serviceImplementationDefinitions.isEmpty()) {
            return;
        }

        this.serviceImplementationDefinitionMap = serviceImplementationDefinitions.stream().collect(Collectors.toMap(ServiceImplementationDefinition::getName, p -> p));
    }

    public String getProcessCode() {
        return processCode;
    }

    public void setProcessCode(String processCode) {
        this.processCode = processCode;
    }

    public LinkedHashMap<String, DigitalTwinProperty> getPropertyCollection() {
        return propertyCollection;
    }

    public void setPropertyCollection(LinkedHashMap<String, DigitalTwinProperty> propertyCollection) {
        this.propertyCollection = propertyCollection;
    }

    protected void initializeProperties() {
        Map<String, PropertyDefinition> propertyDefinitions = getPropertyDefinitions();
        if (CollUtil.isEmpty(propertyDefinitions)) {
            return;
        }

        propertyCollection = new LinkedHashMap<>(propertyDefinitions.size());

        propertyBindingDefinitionMap.forEach((propertyName, bindingDocument) -> {
            AspectModel aspectModelInputParam = new AspectModel();
            aspectModelInputParam.setId(bindingDocument.getAspectId());
            AspectModel aspectModelSourceDefinition = aspectModelManager.getEntity(aspectModelInputParam);

            AspectModel aspectModel;
            try {
                aspectModel = aspectModelManager.fromDocument(aspectModelSourceDefinition.getAspectDefinition());

                aspectModel.setDigitalTwin(this);
                aspectModel.setDigitalTwinPropertyId(bindingDocument.getId());
                aspectModel.setDigitalTwinPropertyName(propertyName);

                String digitalSystemID = bindingDocument.getDigitalSystemID();
                if (StrUtil.isNotBlank(digitalSystemID)) {

                    DigitalSystem digitalSystem = digitalSystemManager.getEntityById(digitalSystemID);
                    if (digitalSystem instanceof AbstractDigitalSystemAdapterProvider) {
                        aspectModel.setProvider((AbstractDigitalSystemAdapterProvider) digitalSystemManager.getEntityById(digitalSystemID));
                    }

                }

                aspectModelManager.initializeEntity(aspectModel);
            } catch (Exception e) {
                LOG.error("Digital twin initialize properties, use aspectModel definition create aspectModel error !", e);

                return;
            }

            DigitalTwinProperty prop = new DigitalTwinProperty(getName(), propertyDefinitions.get(propertyName), bindingDocument, aspectModel);
            propertyCollection.put(propertyName, prop);
            propName2AspectCollection.put(propertyName, aspectModel);
        });
    }

    public boolean isOutsideService() {
        return outsideService;
    }

    public void setOutsideService(boolean outsideService) {
        this.outsideService = outsideService;
    }

    public TwinningDefinition getTwinningDefinition() {
        return twinningDefinition;
    }

    public void setTwinningDefinition(TwinningDefinition twinningDefinition) {
        this.twinningDefinition = twinningDefinition;
    }

    public String getHostAddress() {
        return hostAddress;
    }

    public void setHostAddress(String hostAddress) {
        this.hostAddress = hostAddress;
    }

    @KLServiceDefinition(name = "getParent", description = "获取父节点")
    @KLServiceResult(name = "result", description = "template", dataType = "STRING")
    public String getParent() throws Exception {
        return getTemplateName();
    }

    @KLServiceDefinition(name = "setRelationEntityCode", description = "设置当前孪生体实体关联孪生体实体code")
    @KLServiceResult(name = "result", description = "template", dataType = "BOOLEAN")
    public Boolean setRelationEntityCode(@KLServiceParameter(name = "twinCode", description = "关联孪生体code", dataType = "STRING", extraInfos = {"isRequired:true"}) String twinCode,
                                         @KLServiceParameter(name = "entityCode", description = "关联实体code", dataType = "STRING", extraInfos = {"isRequired:true"}) String entityCode) throws Exception {
        try {
            EntityReferencesDefinition entityReferences = twinningDefinition.getEntityReferences();

            if (null == entityReferences) {
                LOG.error("This digital twin entityReferences is null !");

                throw StatusCodeException.error(StatusCode.E_BAD_REQUEST, "This digital twin entityReferences is null !");
            }

            /*List<RelationshipDefinition> references = entityReferences.getReferences();

            if (CollUtil.isEmpty(references) || !references.stream().map(RelationshipDefinition::getModelName).collect(Collectors.toList()).contains(twinCode)) {
                LOG.error("This digital twin references is null or not relate {} twin !", twinCode);

                throw StatusCodeException.error(StatusCode.E_BAD_REQUEST, String.format("This digital twin references is null or not relate %s twin !", twinCode));
            }*/

            Object hashValue = RedisUtil.getHashValue(Constant.RELATION_ENTITY_PRE + abilityCenterCode + ":" + getName(), ThreadLocalUtil.getEntityId());

            List<Map<String, Object>> list = Lists.newArrayList();
            if (null != hashValue) {
                list = objectMapper.convertValue(hashValue, new TypeReference<>() {
                });
            }

            List<String> alreadyHasTwinCode = list.stream().map(map -> String.valueOf(map.get("twinCode"))).collect(Collectors.toList());

            if (alreadyHasTwinCode.contains(twinCode)) {
                LOG.error("Already exist this twinCode !");

                throw StatusCodeException.error(StatusCode.E_BAD_REQUEST, "Already exist this twinCode !");
            }

            Map<String, Object> map = Maps.newHashMap();
            map.put("twinCode", twinCode);
            map.put("entityCode", entityCode);
            list.add(map);

            RedisUtil.addHashValue(Constant.RELATION_ENTITY_PRE + abilityCenterCode + ":" + getName(), ThreadLocalUtil.getEntityId(), list);

            return Boolean.TRUE;
        } catch (Exception e) {
            LOG.error("Set twin relationship error !", e);

            throw StatusCodeException.error(StatusCode.E_BAD_REQUEST, "Set twin relationship error !");
        }
    }

    public static DataSet getRelationEntityCode(String abilityCenterCode, String sourceTwinCode,
                                                String sourceEntityCode, String... targetTwinCode) throws Exception {
        try {
            DataSet dataSet = new DataSet();

            Object hashValue = RedisUtil.getHashValue(Constant.RELATION_ENTITY_PRE + abilityCenterCode + ":" + sourceTwinCode, sourceEntityCode);

            List<Map<String, Object>> list;
            if (null == hashValue) {
                LOG.error("This twin relation entity is null !");

                return dataSet;
            }
            list = objectMapper.convertValue(hashValue, new TypeReference<>() {
            });

            KVCollectionList kvCollections = new KVCollectionList();
            KVCollection kvCollection;
            if (null != targetTwinCode && targetTwinCode.length > 0) {
                List<String> twinCodes = Lists.newArrayList(targetTwinCode);

                for (Map<String, Object> map : list) {
                    String code;
                    if (twinCodes.contains(code = Convert.toStr(map.get("twinCode")))) {
                        kvCollection = new KVCollection();

                        kvCollection.put("twinCode", new BasicString(code));
                        kvCollection.put("entityCode", new BasicString(Convert.toStr(map.get("entityCode"))));
                        kvCollections.add(kvCollection);
                    }
                }
            } else {
                for (Map<String, Object> map : list) {
                    kvCollection = new KVCollection();

                    kvCollection.put("twinCode", new BasicString(Convert.toStr(map.get("twinCode"))));
                    kvCollection.put("entityCode", new BasicString(Convert.toStr(map.get("entityCode"))));
                    kvCollections.add(kvCollection);
                }
            }

            DataSchemaDefinition schemaDefinition = new DataSchemaDefinition();

            schemaDefinition.setFields(Lists.newArrayList(new FieldDefinition("twinCode", DataType.STRING.friendlyName()), new FieldDefinition("entityCode", DataType.STRING.friendlyName())));
            dataSet.setDataSchema(schemaDefinition);
            dataSet.setRows(kvCollections);

            return dataSet;
        } catch (Exception e) {
            LOG.error("Set twin relationship error !", e);

            throw StatusCodeException.error(StatusCode.E_BAD_REQUEST, "Set twin relationship error !");
        }
    }

    @KLServiceDefinition(name = "getRelationEntityCode", description = "获取当前孪生体实体关联孪生体实体code")
    @KLServiceResult(name = "result", description = "template", dataType = "DATASET")
    public DataSet getRelationEntityCode(@KLServiceParameter(name = "twinCode", description = "关联孪生体code,多个以逗号分割", dataType = "STRING", extraInfos = {"isRequired:true"}) String twinCode) throws Exception {

        List<String> twinCodes = Lists.newArrayList();
        if (StrUtil.isNotBlank(twinCode)) {
            if (twinCode.contains(",")) {
                twinCodes = Arrays.asList(twinCode.split(","));
            }
        }

        return getRelationEntityCode(abilityCenterCode, getName(), ThreadLocalUtil.getEntityId(), twinCodes.toArray(new String[0]));
    }

    @KLServiceDefinition(name = "hasTwinEntity", description = "孪生体实体是否已存在")
    @KLServiceResult(name = "result", description = "return true when entity exists.", dataType = "BOOLEAN")
    public Boolean hasTwinEntity(@KLServiceParameter(name = "entityCode", description = "实体code", dataType = "STRING", extraInfos = {"isRequired:true"}) String entityCode) throws Exception {

        if (null == entityCode || StringUtils.isBlank(entityCode)) {

            return false;
        }

        if (RedisUtil.isMember(Constant.DIGITAL_TWIN_ENTITY_ID, entityCode)) {

            return true;
        }

        if (null == digitalTwinEntityMapper) {

            digitalTwinEntityMapper = (DigitalTwinEntityMapper2) Class.forName("com.zb.kl.mapper.DigitalTwinEntityMapperImpl").getDeclaredConstructor().newInstance();
        }

        return null != digitalTwinEntityMapper.queryEntityByCode(entityCode);
    }

    @KLServiceDefinition(name = "addTwinEntity", description = "孪生体生成实体(手动)")
    @KLServiceResult(name = "result", description = "template", dataType = "BOOLEAN")
    public Boolean addTwinEntity(@KLServiceParameter(name = "entityCode", description = "实体code", dataType = "STRING", extraInfos = {"isRequired:true"}) String entityCode,
                                 @KLServiceParameter(name = "description", description = "描述", dataType = "STRING", extraInfos = {"isRequired:false"}) String description,
                                 @KLServiceParameter(name = "digitalSystemEntityId", description = "实体唯一标识", dataType = "STRING", extraInfos = {"isRequired:true"}) String digitalSystemEntityId,
                                 @KLServiceParameter(name = "entityName", description = "实体名称", dataType = "STRING", extraInfos = {"isRequired:true"}) String entityName) throws Exception {

        if (!ThreadLocalUtil.isDigitalTwinInfoIntact()) {

            throw new StatusCodeException(StatusCode.E_BAD_REQUEST, "Execute environment is not intact[" + ThreadLocalUtil.print() + "] when add digital entity.");
        }

        if (StringUtils.isBlank(entityCode) || StringUtils.isBlank(digitalSystemEntityId) || StringUtils.isBlank(entityName)) {

            throw StatusCodeException.error(StatusCode.E_BAD_REQUEST, "Params[entityCode, entityName, digitalSystemEntityId] can't be null or empty!");
        }

        assert (StringUtils.equals(getAbilityCenterCode(), ThreadLocalUtil.getAbilityCenterCode())
                && StringUtils.equals(getName(), ThreadLocalUtil.getTwinCode())) : "Add digital twin environment los control";

        if (hasTwinEntity(entityCode)) {

            LOG.warn("EntityCode [{}] already exist!", entityCode);

            throw StatusCodeException.error(StatusCode.E_BAD_REQUEST, "EntityCode already exist!");
        }

        /*if (null == digitalTwinEntityMapper) {

            digitalTwinEntityMapper = (DigitalTwinEntityMapper2) Class.forName("com.zb.kl.mapper.DigitalTwinEntityMapperImpl").getDeclaredConstructor().newInstance();
        }

        List<String> existDigitalSystemEntityId = digitalTwinEntityMapper.listDigitalSystemEntitys().stream().map(DigitalTwinEntity::getDigitalSystemEntityId).collect(Collectors.toList());
        if (existDigitalSystemEntityId.contains(digitalSystemEntityId)) {
            LOG.error("DigitalSystemEntityId [{}] already exist in db ! Please change digitalSystemEntityId !", digitalSystemEntityId);

            throw StatusCodeException.error(StatusCode.E_BAD_REQUEST, String.format("DigitalSystemEntityId [%s] already exist in db ! Please change digitalSystemEntityId !", digitalSystemEntityId));
        }*/

        //保存旧信息
        LocalStoreInfo newStoreInfo = LocalStoreInfo.builder()
                .abilityCenterCode(abilityCenterCode)
                .twinCode(getName())
                .entityId(entityCode)
                .entityDataId(digitalSystemEntityId)
                .build();

        try (DigitalEntityReserver reserver = new DigitalEntityReserver(newStoreInfo)) {

            Set<Map.Entry<String, DigitalTwinProperty>> entries = propertyCollection.entrySet();
            for (Map.Entry<String, DigitalTwinProperty> entry : entries) {
                String propertyName = entry.getKey();
                DigitalTwinProperty twinProperty = entry.getValue();

                twinProperty.getAspectModel().initBuildInProperties();

                /*if (StrUtil.isBlank(originStoreInfo.getEntityId())) {
                    //Set basic info only.
                    ThreadLocalUtil.setEntityId(digitalSystemEntityId);

                    twinProperty.getAspectModel().initBuildInProperties();

                    break;
                }*/
                //切换成旧实体去获取值
               /* ThreadLocalUtil.setEntityId(originStoreInfo.getEntityId());
                DataSet dataSet = getAspectValue(propertyName);

                //切换成新实体去设置值
                ThreadLocalUtil.setEntityId(digitalSystemEntityId);
                twinProperty.getAspectModel().setPropertyValue(dataSet);*/
            }

            //脚本生成的实体id - 数字系统实体id
            RedisUtil.addValue(Constant.RELATION_ENTITY_MAPPING_PRE + entityCode, digitalSystemEntityId);
            RedisUtil.addSetValues(Constant.DIGITAL_TWIN_ENTITY_ID, entityCode);

            DigitalTwinEntity digitalTwinEntity = DigitalTwinEntity.builder()
                    .id(UUID.randomUUID().toString())
                    .entityCode(entityCode)
                    .entityName(entityName)
                    .twinId(getId())
                    .twinCode(getName())
                    .twinName(getShowName())
                    .capacityCenterCode(abilityCenterCode)
                    .processCode(processCode)
                    .digitalSystemEntityId(digitalSystemEntityId)
                    .generateType(1)
                    .description(description)
                    .build();

            digitalTwinEntityMapper.save(digitalTwinEntity);

            LOG.info("DigitalTwinEntityId persistence to DB completed ! digitalTwinEntity = [{}]", JSON.toJSONString(digitalTwinEntity));
        }

        return Boolean.TRUE;
    }

    @KLServiceDefinition(name = "editTwinEntity", description = "编辑孪生体实体")
    @KLServiceResult(name = "result", description = "template", dataType = "BOOLEAN")
    public Boolean editTwinEntity(@KLServiceParameter(name = "entityCode", description = "实体code", dataType = "STRING", extraInfos = {"isRequired:true"}) String entityCode,
                                  @KLServiceParameter(name = "id", description = "id", dataType = "STRING", extraInfos = {"isRequired:true"}) String id,
                                  @KLServiceParameter(name = "description", description = "描述", dataType = "STRING", extraInfos = {"isRequired:true"}) String description,
                                  @KLServiceParameter(name = "entityName", description = "实体名称", dataType = "STRING", extraInfos = {"isRequired:true"}) String entityName) throws Exception {
        if (!RedisUtil.isMember(Constant.DIGITAL_TWIN_ENTITY_ID, entityCode)) {
            LOG.warn("EntityCode [{}] not exist in Redis !", entityCode);

            throw StatusCodeException.error(StatusCode.E_BAD_REQUEST, String.format("EntityCode [%s] not exist in Redis !", entityCode));
        }

        if (null == digitalTwinEntityMapper) {
            digitalTwinEntityMapper = (DigitalTwinEntityMapper2) Class.forName("com.zb.kl.mapper.DigitalTwinEntityMapperImpl").getDeclaredConstructor().newInstance();
        }

        DigitalTwinEntity digitalTwinEntity = DigitalTwinEntity.builder()
                .id(id)
                .entityName(entityName)
                .description(description)
                .build();

        digitalTwinEntityMapper.update(digitalTwinEntity);

        return Boolean.TRUE;
    }

    @KLServiceDefinition(name = "getIntPropertyValue", description = "获取数字模型参数")
    @KLServiceResult(name = "result", description = "template", dataType = "INT")
    public Integer getIntPropertyValue(@KLServiceParameter(name = "aspect", description = "数字模型属性名称", dataType = "STRING", extraInfos = {"isRequired:true"}) String aspect,
                                       @KLServiceParameter(name = "prop", description = "孪生体属性名称", dataType = "STRING", extraInfos = {"isRequired:true"}) String prop) throws Exception {
        return ((BasicInteger) getPropertyValue(prop, aspect)).getValue();
    }

    @KLServiceDefinition(name = "getDouPropertyValue", description = "获取数字模型参数")
    @KLServiceResult(name = "result", description = "template", dataType = "DOUBLE")
    public Double getDouPropertyValue(@KLServiceParameter(name = "aspect", description = "数字模型属性名称", dataType = "STRING", extraInfos = {"isRequired:true"}) String aspect,
                                      @KLServiceParameter(name = "prop", description = "孪生体属性名称", dataType = "STRING", extraInfos = {"isRequired:true"}) String prop) throws Exception {
        return ((BasicDouble) getPropertyValue(prop, aspect)).getValue();
    }

    @KLServiceDefinition(name = "getFloPropertyValue", description = "获取数字模型参数")
    @KLServiceResult(name = "result", description = "template", dataType = "FLOAT")
    public Float getFloPropertyValue(@KLServiceParameter(name = "aspect", description = "数字模型属性名称", dataType = "STRING", extraInfos = {"isRequired:true"}) String aspect,
                                     @KLServiceParameter(name = "prop", description = "孪生体属性名称", dataType = "STRING", extraInfos = {"isRequired:true"}) String prop) throws Exception {
        return ((BasicFloat) getPropertyValue(prop, aspect)).getValue();
    }

    @KLServiceDefinition(name = "getAspectValues", description = "获取数字模型属性的当前值")
    @KLServiceResult(name = "result", description = "value of the aspect model property.", dataType = "DATASET")
    public DataSet getAspectValues(@KLServiceParameter(name = "propertyName", description = "孪生体对象的数字模型类型的属性名称", dataType = "STRING", extraInfos = {"isRequired:true"}) String propertyName,
                                   @KLServiceParameter(name = "aspectPropertyNames", description = "孪生体对数字模型的属性列表，多个时用英文逗号','分隔；为空时将返回数字模型所有属性的当前值。", dataType = "STRING", extraInfos = {}) String aspectPropertyNames) throws Exception {
        if (StringUtils.isBlank(propertyName)) {
            throw new StatusCodeException(StatusCode.E_BAD_REQUEST, "Argument[" + propertyName + "] can't be null or empty.");
        }

        if (INNER_PROPERTIES.contains(propertyName)) {
            return getInnerPropertyValue(propertyName);
        }

        DigitalTwinProperty twinProperty = getProperty(propertyName);
        if (null == twinProperty) {

            throw new StatusCodeException(StatusCode.E_BAD_REQUEST, "Property [" + propertyName + "] not found in DigitalTwin[" + getName() + "]");
        }

        if (DataType.ASPECT != twinProperty.getDataType()) {
            throw new StatusCodeException(StatusCode.E_BAD_REQUEST, "Property [" + propertyName + "] is not a DigitalModel in DigitalTwin[" + getName() + "]");
        }

        return twinProperty.getAspectModel().getMultiPropertyValue(aspectPropertyNames);
    }

    /**
     * 获取孪生体实体内置属性值
     *
     * @return
     */
    private DataSet getInnerPropertyValue(String propertyName) throws Exception {
        Object digitalEntityPropValue = RedisUtil.getHashValue(getEntityKey(), propertyName);

        if (null == digitalEntityPropValue) {
            throw new StatusCodeException(StatusCode.E_NOT_FOUND, "Property [" + propertyName + "] not found in [" + getName() + "]");
        }

        AspectProperty property = JSON.parseObject(JSON.toJSONString(digitalEntityPropValue), AspectProperty.class);

        DataSet dataSet = new DataSet();
        KVCollection values = new KVCollection();
        dataSet.addField(property.getPropertyDefinition());
        values.setValue(propertyName, property.getTimeValue().getValue());
        dataSet.addRow(values);

        return dataSet;
    }

    public void setPropertyValue(String propertyName, DataSet dataSet, String entityIdColumnName) {
        String entityCode;
        String entityDataId = ThreadLocalUtil.getEntityDataId();

        try {
            entityCode = initScriptHandler.generateDigitalEntityID(this);
            if (StrUtil.isBlank(entityCode)) {
                LOG.warn("Not acquire entityId ! dataSet = [{}]", dataSet.toJSON());

                return;
            }

            ThreadLocalUtil.setEntityId(entityCode);
            LOG.info("Get entityId completed, the entityId = [{}]", entityCode);

            if (RedisUtil.isMember(Constant.DIGITAL_TWIN_ENTITY_ID, entityCode)) {
                LOG.warn("DigitalTwinEntityId already exist in Redis! entityDataId = [{}]", entityCode);

                return;
            }
        } catch (Exception e) {
            LOG.error("Execute init script code Error !");

            return;
        }

        //1.获取分布式时锁
//        RLock lock = redissonClient.getLock(twinningDefinition.getCentre() + "_" + getName());
        try {
//            if (null != lock) {
//                lock.lock();
//            }
            //2.double check
            if (RedisUtil.isMember(Constant.DIGITAL_TWIN_ENTITY_ID, entityCode)) {
                LOG.warn("DigitalTwinEntityId already exist in Redis! entityDataId = [{}]", entityCode);

                return;
            }

            //脚本生成的实体id - 数字系统实体id
            RedisUtil.addValue(Constant.RELATION_ENTITY_MAPPING_PRE + entityCode, entityDataId);
            RedisUtil.addSetValues(Constant.DIGITAL_TWIN_ENTITY_ID, entityCode);

            DigitalTwinEntity digitalTwinEntity = DigitalTwinEntity.builder()
                    .id(UUID.randomUUID().toString())
                    .entityCode(entityCode)
                    .entityName(entityCode)
                    .twinId(getId())
                    .twinCode(getName())
                    .twinName(getShowName())
                    .capacityCenterCode(abilityCenterCode)
                    .processCode(processCode)
                    .digitalSystemEntityId(entityDataId)
                    .digitalSystemEntityColumnName(entityIdColumnName)
                    .generateType(0)
                    .twinPropName(propertyName)
                    .build();

            if (null == digitalTwinEntityMapper) {
                digitalTwinEntityMapper = (DigitalTwinEntityMapper2) Class.forName("com.zb.kl.mapper.DigitalTwinEntityMapperImpl").getDeclaredConstructor().newInstance();
            }

            digitalTwinEntityMapper.save(digitalTwinEntity);

            LOG.info("DigitalTwinEntityId persistence to DB completed ! digitalTwinEntity = [{}]", JSON.toJSONString(digitalTwinEntity));
        } catch (Exception e) {
            LOG.error("NewInstance digitalTwinEntityMapper error !", e);
        } finally {
//            if (null != lock) {
//                lock.unlock();
//            }
        }
    }

    public AspectModel getAspectModel(String propertyName) {
        DigitalTwinProperty twinProperty = propertyCollection.get(propertyName);

        if (null != twinProperty) {
            return twinProperty.getAspectModel();
        }

        return null;
    }

    /**
     * 获取孪生体实体往redis存储时的key
     * @return
     */
    private String getEntityKey() {
        return Constant.DIGITAL_TWIN_ENTITY_PRE + getName() + ":" + ThreadLocalUtil.getEntityId();
    }

    //todo 待验证
    public static RedissonClient getRedissonClient() {
        Config config = new Config();
        ClusterServersConfig clusterServersConfig = config.useClusterServers();
        clusterServersConfig.addNodeAddress("redis://192.168.5.160:6379", "redis://192.168.5.161:6379", "redis://192.168.5.162:6379", "redis://192.168.5.160:6380", "redis://192.168.5.161:6380", "redis://192.168.5.162:6380");
        clusterServersConfig.setPassword("zb@123");

        return Redisson.create(config);
    }

    /**
     * 刘成更新孪生体时使用 update_[能力中心]_[数字线程code]_[孪生体模型名称],刘成使用
     *      eg:update_12771259453344_13287447237761_demo_twin
     *
     * @return
     */
    public String getUpdateKey() {
        return "update_" + abilityCenterCode + "_" + processCode + "_" + getName();
    }

    /**
     * 获取孪生体管理器中 能力中心code-孪生体code-流程code
     *      eg:12771259453344-demo_twin-1328744723776
     *
     * @return ability-digitalTwinCode-processCode
     */
    public String getAbilityTwinProcessCode() {
        if (StrUtil.isBlank(abilityCenterCode) || StrUtil.isBlank(getName()) || StrUtil.isBlank(processCode)) {
            LOG.warn("Lack Necessity Msg eg Entity Ability Name ProcessCode");

            return null;
        }

        return abilityCenterCode + "-" + getName() + "-" + processCode;
    }

    /**
     * 获取孪生体管理器中 能力中心code-孪生体code-
     *      eg:12771259453344-demo_twin-
     *
     * @return ability-digitalTwinCode
     */
    public String getAbilityTwinCode() {
        if (StrUtil.isBlank(abilityCenterCode) || StrUtil.isBlank(getName())) {
            LOG.warn("Lack Necessity Msg eg Entity Ability Name ");

            return null;
        }

        //加后缀防止有孪生体名称前缀相同 eg:12771259453344-demo_twin 12771259453344-demo_twin2
        return abilityCenterCode + "-" + getName() + "-";
    }

    /**
     * 获取孪生体管理器中 能力中心+孪生体名称的值，网关使用
     *      eg:gateway:twinService:12771259453344_demo_twin
     *
     * @return ability_digitalTwinId
     */
    public String getAbilityAndTwinName() {
        if (StrUtil.isBlank(getAbilityCenterCode()) || StrUtil.isBlank(getName())) {
            LOG.warn("Lack Necessity Msg eg Entity Ability Name");

            return null;
        }

        return "gateway:twinService:" + getAbilityCenterCode() + "_" + getName();
    }

    /**
     * 获取孪生体管理器中 能力中心与processCode的值，网关使用
     *      eg: gateway:twinIp:12771259453344_1328744723776
     *
     * @return ability_digitalTwinId
     */
    public String getAbilityAndProcessCode() {
        if (StrUtil.isBlank(getAbilityCenterCode()) || StrUtil.isBlank(getProcessCode())) {
            LOG.warn("Lack Necessity Msg eg Entity Ability ProcessCode");

            return null;
        }

        return "gateway:twinIp:" + getAbilityCenterCode() + "_" + getProcessCode();
    }

    public String getAbilityCenterCode() {
        return abilityCenterCode;
    }

    public void setAbilityCenterCode(String abilityCenterCode) {
        this.abilityCenterCode = abilityCenterCode;
    }

    public void setServiceDefinitionMap(Map<String, ServiceDefinition> serviceDefinitionMap) {
        this.serviceDefinitionMap = serviceDefinitionMap;
    }

    public void setServiceImplementationDefinitionMap(Map<String, ServiceImplementationDefinition> serviceImplementationDefinitionMap) {
        this.serviceImplementationDefinitionMap = serviceImplementationDefinitionMap;
    }

    public String getParentName() {
        return parentName;
    }

    public void setParentName(String parentName) {
        this.parentName = parentName;
    }

    public void setPropertyDefinitionMap(Map<String, PropertyDefinition> propertyDefinitionMap) {
        this.propertyDefinitionMap = propertyDefinitionMap;
    }

    public BaseManager<AspectModel, AspectDefinition> getAspectModelManager() {
        return aspectModelManager;
    }

    public BaseManager<DigitalSystem, DigitalSystemDefinition> getDigitalSystemManager() {
        return digitalSystemManager;
    }

    public DigitalTwinEntityMapper2 getDigitalTwinEntityMapper() {
        return digitalTwinEntityMapper;
    }

    public void setDigitalTwinEntityMapper(DigitalTwinEntityMapper2 digitalTwinEntityMapper) {
        this.digitalTwinEntityMapper = digitalTwinEntityMapper;
    }

    public Map<String, AspectModel> getPropName2AspectCollection() {
        return propName2AspectCollection;
    }
}
