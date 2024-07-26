package com.zb.kl.kldtskeleton.skeleton;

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
import com.zb.kl.kldtcommons.common.exceptions.CommonException;
import com.zb.kl.kldtcommons.common.exceptions.StatusCode;
import com.zb.kl.kldtcommons.common.exceptions.StatusCodeException;
import com.zb.kl.kldtcommons.entity.DigitalTwinEntity;
import com.zb.kl.kldtcommons.entity.DigitalTwinRelation;
import com.zb.kl.kldtcommons.enums.DigitalTwinStatus;
import com.zb.kl.kldtcommons.utils.NetUtil;
import com.zb.kl.kldtcommons.utils.RedisUtil;
import com.zb.kl.kldtmetadata.metadata.*;
import com.zb.kl.kldtmetadata.metadata.annotations.*;
import com.zb.kl.kldtmetadata.types.DataSet;
import com.zb.kl.kldtmetadata.types.DataType;
import com.zb.kl.kldtmetadata.types.ModelType;
import com.zb.kl.kldtmetadata.types.TimeValue;
import com.zb.kl.kldtmetadata.types.basictypes.*;
import com.zb.kl.kldtmetadata.types.collections.KVCollection;
import com.zb.kl.kldtmetadata.types.collections.KVCollectionList;
import com.zb.kl.kldtmetadata.utils.EntityUtilities;
import com.zb.kl.kldtskeleton.digital_system.definition.AbstractDigitalSystemAdapterProvider;
import com.zb.kl.kldtskeleton.digital_system.definition.DigitalSystem;
import com.zb.kl.kldtskeleton.entity.AssociationEntity;
import com.zb.kl.kldtskeleton.entity.LocalStoreInfo;
import com.zb.kl.kldtskeleton.handlers.DigitalTwinInitScriptHandlerAble;
import com.zb.kl.kldtskeleton.handlers.IServiceHandler;
import com.zb.kl.kldtskeleton.managers.BaseManager;
import com.zb.kl.kldtskeleton.managers.DigitalSystemManager;
import com.zb.kl.kldtskeleton.managers.DigitalTwinManager;
import com.zb.kl.kldtskeleton.mapper.DigitalTwinEntityMapper2;
import com.zb.kl.kldtskeleton.mapper.RelationshipDefinitionMapper2;
import com.zb.kl.kldtskeleton.service.IPropertyProvider;
import com.zb.kl.kldtskeleton.service.IServiceProvider;
import com.zb.kl.kldtskeleton.utils.DigitalEntityReserver;
import com.zb.kl.kldtskeleton.utils.RedissonUtil;
import com.zb.kl.kldtskeleton.utils.ThreadLocalUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.json.JSONObject;
import org.redisson.api.RLock;

import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@KLPropertyDefinitions(properties = {
        @KLPropertyDefinition(name = "name", description = "DigitalTwin name", dataType = "STRING", extraInfos = {"propertyType:Constant", "isReadOnly:true", "isBuiltIn:true"}),
        @KLPropertyDefinition(name = "showName", description = "DigitalTwin show name", dataType = "STRING", extraInfos = {"propertyType:Constant", "isReadOnly:true", "isBuiltIn:true"}),
        @KLPropertyDefinition(name = "description", description = "DigitalTwin description", dataType = "STRING", extraInfos = {"propertyType:Constant", "isReadOnly:true", "isBuiltIn:true"}),
        @KLPropertyDefinition(name = "parentName", description = "Parent name of the DigitalTwin", dataType = "STRING", extraInfos = {"propertyType:Constant", "isReadOnly:true", "isBuiltIn:true"})
})
@KLDigitalTwin(name = "DigitalTwin")
public class DigitalTwin extends BaseSkeleton implements IServiceProvider, IPropertyProvider {

    private static final String ADD_TWIN_ENTITY_SERVICE = "addTwinEntity";
    private static final String TWIN_CODE = "twinCode";
    private static final String ENTITY_CODE = "entityCode";
    private static final String DIGITAL_TWIN_ENTITY_MAPPER_CLASS_PATH = "com.zb.kl.mapper.DigitalTwinEntityMapperImpl";
    private static final String SET_ASPECT_PROP_VALUES_DESC = "Aspect property values in JSON format:\n"
            + "{\n"
            + "  \"<propertyName1>\": <value1>,\n"
            + "  \"<propertyName2>\": <value2>\n"
            + "  ...\n"
            + "}";

    private static final Set<String> INNER_PROPERTIES;
    private static final ObjectMapper objectMapper = new ObjectMapper();

    static {
        INNER_PROPERTIES = new HashSet<>(4);
        INNER_PROPERTIES.add("code");
        INNER_PROPERTIES.add("name");
        INNER_PROPERTIES.add("description");
        INNER_PROPERTIES.add("parentName");
    }

    private final BaseManager<DigitalSystem, DigitalSystemDefinition> digitalSystemManager = DigitalSystemManager.getInstance();
    private final BaseManager<DigitalTwin, TwinningDefinition> digitalTwinManager = DigitalTwinManager.getInstance();
    protected Map<String, PropertyBindingDefinition> propertyBindingDefinitionMap;

    private Map<String, AspectDefinition> aspectDefinitionMap;
    /**
     * 流程id
     */
    private String processCode;
    private String parentName;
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
    private Map<String, ServiceDefinition> serviceDefinitionMap;
    private Map<String, ServiceImplementationDefinition> serviceImplementationDefinitionMap;
    /*DigitalTwin properties*/
    private LinkedHashMap<String, DigitalTwinProperty> propertyCollection;
    private Map<String, AspectModel> propName2AspectCollection;
    /*Handler collection*/
    private Map<String, IServiceHandler> serviceHandlerCollection;
    //TODO init when initHandle and don't need execute when handle is blank
//    private DigitalTwinInitScriptHandler initScriptHandler;
    private DigitalTwinInitScriptHandlerAble initScriptHandler;
    private DigitalTwinEntityMapper2 digitalTwinEntityMapper;
    private RelationshipDefinitionMapper2 relationshipDefinitionMapper;
    private String abilityCode;
    /**
     * 孪生体所在节点ip
     */
    private String hostAddress;

    private Map<String, AssociationEntity> associationEntityMap;

    public DigitalTwin() {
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

    public static DigitalTwin fromDocument(final TwinningDefinition document) throws Exception {
        if (null == document) {
            throw new StatusCodeException(StatusCode.E_BAD_REQUEST, "Cannot create DigitalTwin due to Document is NULL");
        }

        EntityUtilities.validateEntityName(document.getCode());

        String templateName = document.getParentId();

        DigitalTwin entity = createDigitalTwinInstance(document);
        if (entity == null) {
            throw new StatusCodeException(StatusCode.E_BAD_REQUEST, "Cannot create DigitalTwin due to skeleton of template [" + templateName + "] not exists.");
        }

        entity.setId(document.getId());
        entity.setCode(document.getCode());
        entity.setDescription(document.getDescription());
        entity.setPropertyDefinitionMap(document.getProperties());
        entity.setPropertyBindingDefinitionMap(document.getPropertyBindings());
        entity.setServiceDefinitionMap(document.getServices());
        entity.setServiceImplementationDefinitionMap(document.getServiceImplementations());
        entity.setTwinningDefinition(document);
        entity.setTemplateName(document.getParentId());
        entity.setAbilityCode(document.getCentre());

        String hostAddress = NetUtil.getFirstNonLoopbackAddress(true, false);
        entity.setHostAddress(hostAddress);

        return entity;
    }

    public static boolean isInnerProperty(String name) {
        return INNER_PROPERTIES.contains(name);
    }

    public static DataSet getRelationEntityCode(String abilityCode, String sourceTwinCode, List<String> relationCodes) throws Exception {
        try {
            DataSet dataSet = new DataSet();
            dataSet.setDataSchema(new DataSchemaDefinition(Lists.newArrayList(
                    new FieldDefinition("relationCode", "relationCode", "relationCode", DataType.STRING),
                    new FieldDefinition("abilityCode", "abilityCode", "abilityCode", DataType.STRING),
                    new FieldDefinition("twinCode", "twinCode", "twinCode", DataType.STRING),
                    new FieldDefinition("entityCode", "entityCode", "entityCode", DataType.STRING),
                    new FieldDefinition("relationTwinCode", "relationTwinCode", "relationTwinCode", DataType.STRING),
                    new FieldDefinition("relationEntityCode", "relationEntityCode", "relationEntityCode", DataType.STRING))));

            Object hashValue = RedisUtil.getHashValue(Constant.RELATION_ENTITY_PRE + abilityCode + ":" + sourceTwinCode, ThreadLocalUtil.getEntityCode());
            if (null != hashValue) {
                List<AssociationEntity> associationEntities = objectMapper.convertValue(hashValue, new TypeReference<>() {
                });

                KVCollectionList kvCollections = new KVCollectionList();

                if (null == relationCodes) {
                    for (AssociationEntity association : associationEntities) {
                        buildAssociationKvCollection(association, kvCollections);
                    }
                } else {
                    for (String relationCode : relationCodes) {
                        Optional<AssociationEntity> any = associationEntities.stream()
                                .filter(associationEntity -> relationCode.equals(associationEntity.getRelationCode()))
                                .findAny();

                        if (any.isEmpty()) {
                            log.error("Twin code [{}] not contain relation code [{}] relationship", sourceTwinCode, relationCode);

                            throw CommonException.error(String.format("Twin code [%s] not contain relation code [%s] relationship", sourceTwinCode, relationCode));
                        }

                        AssociationEntity association = any.get();
                        buildAssociationKvCollection(association, kvCollections);
                    }
                }

                dataSet.setRows(kvCollections);
            }

            return dataSet;
        } catch (Exception e) {
            log.error("Set twin relationship error !", e);

            throw StatusCodeException.error(StatusCode.E_BAD_REQUEST, String.format("Set twin relationship error. Error reason is [%s]", e.getMessage()));
        }
    }

    private static void buildAssociationKvCollection(AssociationEntity association, KVCollectionList kvCollections) {
        KVCollection kvCollection = new KVCollection();
        kvCollection.put("relationCode", new BasicString(association.getRelationCode()));
        kvCollection.put("abilityCode", new BasicString(association.getAbilityCode()));
        kvCollection.put("twinCode", new BasicString(association.getTwinCode()));
        kvCollection.put("entityCode", new BasicString(association.getEntityCode()));
        kvCollection.put("relationTwinCode", new BasicString(association.getRelationTwinCode()));
        kvCollection.put("relationEntityCode", new BasicString(association.getRelationEntityCode()));

        kvCollections.add(kvCollection);
    }

    @Override
    public final ModelType getModelType() {
        return ModelType.DigitalTwin;
    }

    @Override
    public final void initializeEntity() {
        initializeProperties();

        try {
            initScriptHandler = Class.forName("com.zb.kl.handlers.DigitalTwinInitScriptHandler")
                    .asSubclass(DigitalTwinInitScriptHandlerAble.class).getDeclaredConstructor().newInstance();
        } catch (Exception e) {
            log.error("Init DigitalTwinInitScriptHandler instance error", e);

            throw CommonException.error(String.format("Init DigitalTwinInitScriptHandler instance error. Error reason is [%s]", e.getMessage()));
        }

        initScriptHandler.initializeHandler(getTwinningDefinition().getSource());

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
            log.info("Add cache info for engine restart use Key[abilityCode-twinCode-processCode] = [{}] hashKey[hostAddress] = [{}] value[twinStatus] = [{}] ",
                    getAbilityTwinProcessCode(), hostAddress, DigitalTwinStatus.START.getCode());

            //网关使用该数据查询调用孪生体服务节点ip，孪生体跨节点调用时使用（仅保存可提供服务的孪生体ip）
            RedisUtil.addHashValue(getAbilityTwinCodeGateway(), hostAddress, processCode);
            log.info("Add cache info for gateway provide service Key[gateway:twinService:abilityCode_twinCode] = [{}] hashKey[hostAddress] = [{}] value[processCode] = [{}] ",
                    getAbilityTwinCodeGateway(), hostAddress, processCode);

            //网关恢复时使用该数据进行重建
            RedisUtil.addHashValue(getAbilityAndProcessCode(), getId(), hostAddress);
            log.info("Add cache info for gateway restart use Key[gateway:twinIp:abilityCode_twinCode] = [{}] hashKey[twinId] = [{}] value[hostAddress] = [{}] ",
                    getAbilityAndProcessCode(), getId(), hostAddress);

            //孪生体更新时使用
            RedisUtil.addHashValue(getUpdateKey(), hostAddress, null);
            log.info("Add cache info for engine restart use Key[abilityCode_twinCode_processCode] = [{}] hashKey[hostAddress] = [{}] value[twinStatus] = [{}] ",
                    getUpdateKey(), hostAddress, null);
        }
    }

    public void stopDigitalTwin() {
        this.setStatus(DigitalTwinStatus.DISABLE.getCode());

        RedisUtil.hashDelete(getAbilityTwinProcessCode(), hostAddress);
        RedisUtil.hashDelete(getAbilityTwinCodeGateway(), hostAddress);
    }

    public void onLineDigitalTwin() {
        this.setStatus(DigitalTwinStatus.START.getCode());

        RedisUtil.addHashValue(getAbilityTwinProcessCode(), hostAddress, DigitalTwinStatus.START.getCode());
        RedisUtil.addHashValue(getAbilityTwinCodeGateway(), hostAddress, processCode);
    }

    public void offLineDigitalTwin() {
        this.setStatus(DigitalTwinStatus.DISABLE.getCode());

        RedisUtil.addHashValue(getAbilityTwinProcessCode(), hostAddress, DigitalTwinStatus.DISABLE.getCode());
        RedisUtil.hashDelete(getAbilityTwinCodeGateway(), hostAddress);
    }

    @Override
    public void cleanupEntity() throws Exception {
        for (AspectModel aspectModel : propName2AspectCollection.values()) {
            aspectModel.cleanupEntity();
        }

        this.aspectDefinitionMap = null;
        this.parentName = null;
        this.twinningDefinition = null;
        this.propertyDefinitionMap = null;
        this.propertyBindingDefinitionMap = null;
        this.serviceDefinitionMap = null;
        this.serviceImplementationDefinitionMap = null;
        this.propertyCollection = null;
        this.serviceHandlerCollection = null;
    }

    public final void initializeHandlers() {
        try {
            Class<? extends DigitalTwin> clazz = getSkeletonClass(twinningDefinition);

            /* 1.initialize handler*/
            if (null != serviceHandlerCollection) {
                log.warn("DigitalTwin [{}] [{}] handler already initialized.", getCode(), serviceHandlerCollection.size());
            } else {
                serviceHandlerCollection = initializeHandlers(this, clazz, serviceImplementationDefinitionMap);
            }

        } catch (Exception ex) {
            log.error("DigitalTwin [{}] initialize failed.", getCode());

            throw new RuntimeException(ex);
        }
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
            throw new StatusCodeException(StatusCode.E_NOT_FOUND, String.format("Property [%s] not found in [%s]", propertyName, getCode()));
        }

        if (propertyValue == null || propertyValue.getValue() == null) {
            throw new StatusCodeException(StatusCode.E_BAD_REQUEST, String.format("Property [%s] in [%s] can not set to null", propertyName, getCode()));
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
            throw new StatusCodeException(StatusCode.E_DATA_CONVERT, String.format("%s: Get property [%s#%s#%s] error.", StatusCode.E_DATA_CONVERT.getMessage(), getCode(), propName, aspectPropName), ex);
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
            log.warn("孪生体: [{}], 属性: [{}] 未找到", getCode(), propertyName);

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
            throw new Exception("Property[" + propertyName + "] in DigitalTwin[" + getCode() + "] is not a AspectModel.");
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

            log.warn("EntityCode [{}] doesn't exist!", entityCode);

            throw StatusCodeException.error(StatusCode.E_BAD_REQUEST, "EntityCode doesn't exist!");
        }

        if (chgToOtherEntity) {
            String entityDataId = RedisUtil.getValue(Constant.RELATION_ENTITY_MAPPING_PRE + entityCode);
            assert StringUtils.isNotBlank(entityDataId) : "Entity data id is lost.";

            LocalStoreInfo newStoreInfo = ThreadLocalUtil.getLocalStoreInfo().clone();
            newStoreInfo.setEntityCode(entityCode);
            newStoreInfo.setEntityDataId(entityDataId);

            try (DigitalEntityReserver reserver = new DigitalEntityReserver(newStoreInfo)) {

                rawSetPropertyByJSON(propertyName, values, (jsonObject, aspectPropName, dataType, currentTime) -> {

                    Object jsonValue = jsonObject.get(aspectPropName);
                    if (jsonValue == null) {
                        throw new StatusCodeException(StatusCode.E_BAD_REQUEST, String.format("Property [%s] in [%s.%s] can not set to null", aspectPropName, getCode(), propertyName));
                    }

                    IBasicType localValue = DataType.convertToPrimitive(jsonValue, dataType);
                    return new TimeValue(currentTime, localValue);
                });
            }
        } else {
            rawSetPropertyByJSON(propertyName, values, (jsonObject, aspectPropName, dataType, currentTime) -> {

                Object jsonValue = jsonObject.get(aspectPropName);
                if (jsonValue == null) {
                    throw new StatusCodeException(StatusCode.E_BAD_REQUEST, String.format("Property [%s] in [%s.%s] can not set to null", aspectPropName, getCode(), propertyName));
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

            throw new StatusCodeException(StatusCode.E_BAD_REQUEST, String.format("Property [%s] not founded in [%s]", propName, getCode()));
        }

        Map<String, PropertyDefinition> aspectPropDefMap = aspectModel.getPropertyDefinitions();

        long currentTime = System.currentTimeMillis();
        Map<String, TimeValue> localProperties = new HashMap<>();
        while (aspectPropNames.hasNext()) {

            String aspectPropName = aspectPropNames.next();
            PropertyDefinition aspectPropDef = aspectPropDefMap.get(aspectPropName);
            if (null == aspectPropDef) {

                log.warn("Aspect property [{}] not founded in {}[{}], set value will be ignore.", aspectPropName, getCode(), propName);
                continue;
            }

            if (aspectPropDef.getIsEntityKey()) {

                log.warn("Aspect property [{}] is entity data key in {}[{}], set value will be ignore.", aspectPropName, getCode(), propName);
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
            throw new StatusCodeException(StatusCode.E_NOT_FOUND, String.format("Property [%s] not found in [%s]", propertyName, getCode()));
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
        String propertyName = definition.getCode();

        if (log.isDebugEnabled()) {
            log.debug("Set property. {}#{} = {}", getCode(), propertyName,
                    value == null || value.getValue() == null ? "null" : value.getValue());
        }

        property.setTimeValue(aspectPropName, value, utcMillis);
    }

    public DataSet executeRelationTwinService(String relationTwinCode, String serviceCode, KVCollection params, String relationCode) throws Exception {
        DigitalTwin targetTwin = new DigitalTwin();
        targetTwin.setCode(relationTwinCode);
        targetTwin.setAbilityCode(abilityCode);

        try (DigitalEntityReserver reserver = new DigitalEntityReserver(targetTwin, relationCode)) {
            return digitalTwinManager.getEntity(targetTwin).executeService(serviceCode, params);
        }
    }

    /**
     * Execute by name and parameters.
     *
     * @param serviceCode the name
     * @param params      parameter list
     * @return The result in <code>DataSet</code>
     * @throws Exception the given name not exist or thing is not in start status.
     */
    @Override
    public DataSet executeService(String serviceCode, KVCollection params) throws Exception {

        //check environment
        boolean isAddEntityReq = StringUtils.equals(ADD_TWIN_ENTITY_SERVICE, serviceCode);
        if (!isAddEntityReq) {
            if (!ThreadLocalUtil.isDigitalTwinInfoIntact()) {

                throw new StatusCodeException(StatusCode.E_BAD_REQUEST, "Execute base environment is not intact[" + ThreadLocalUtil.print() + "]");
            }

        } else {

            if (!ThreadLocalUtil.isIntact()) {
                throw new StatusCodeException(StatusCode.E_BAD_REQUEST, "Execute environment is not intact[" + ThreadLocalUtil.print() + "]");
            }
        }

        params = getKvCollection(serviceCode, params);

        IServiceHandler handler = serviceHandlerCollection.get(serviceCode);

        if (handler != null) {
            return handler.processService(this, params);
        }

        throw new StatusCodeException(StatusCode.E_NOT_IMPLEMENTED, "No handler defined for "
                + serviceCode + "] on thing [" + getCode() + "]");
    }

    protected KVCollection getKvCollection(String serviceCode, KVCollection params) throws StatusCodeException {
        ServiceDefinition serviceDefinition = getServiceDefinition(serviceCode);

        if (log.isDebugEnabled()) {
            StringBuilder sb = new StringBuilder();
            if (params != null) {

                Set<String> paramSet = params.keySet();
                for (String param : paramSet) {
                    sb.append(param).append("=").append(params.getStringValue(param)).append("; ");
                }
            }

            log.debug("[{}] Process start: {}({})", getCode(), serviceCode, params == null ? "NULL..." : sb.toString());
        }

        if (null == serviceDefinition) {
            throw new StatusCodeException(StatusCode.E_NOT_IMPLEMENTED,
                    "DigitalTwin [" + getCode() + "] does not implement [" + serviceCode + "]");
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
     * @param serviceCode The name
     * @return Definition of the service
     */
    @Override
    public ServiceDefinition getServiceDefinition(String serviceCode) {
        return serviceDefinitionMap.get(serviceCode);
    }

    public Map<String, ServiceImplementationDefinition> getServiceImplDefinitions() {
        return serviceImplementationDefinitionMap;
    }

    public IServiceHandler getServiceHandler(String serviceCode) {
        if (null == serviceHandlerCollection) {

            throw new RuntimeException("DigitalTwin[" + getCode() + "] handler not initialize.");
        }

        return serviceHandlerCollection.get(serviceCode);
    }

    @Override
    public IBasicType getPropertyValue(String propertyName) throws Exception {
        if ("code".equals(propertyName)) {
            return new BasicString(getCode());
        } else if ("name".equals(propertyName)) {
            return new BasicString(getName());
        } else if ("description".equals(propertyName)) {
            return new BasicString(getDescription());
        } else {
            return new BasicString(getParent());
        }
    }

    public Map<String, PropertyDefinition> getPropertyDefinitionMap() {
        return propertyDefinitionMap;
    }

    public void setPropertyDefinitionMap(List<PropertyDefinition> propertyDefinitions) {
        if (null == propertyDefinitions || propertyDefinitions.isEmpty()) {
            return;
        }

        this.propertyDefinitionMap = propertyDefinitions.stream().collect(Collectors.toMap(PropertyDefinition::getCode, p -> p));
    }

    public void setPropertyDefinitionMap(Map<String, PropertyDefinition> propertyDefinitionMap) {
        this.propertyDefinitionMap = propertyDefinitionMap;
    }

    public Map<String, PropertyBindingDefinition> getPropertyBindingDefinitionMap() {
        return propertyBindingDefinitionMap;
    }

    public void setPropertyBindingDefinitionMap(List<PropertyBindingDefinition> bindingDocuments) {
        if (null == bindingDocuments || bindingDocuments.isEmpty()) {
            return;
        }

        this.propertyBindingDefinitionMap = bindingDocuments.stream().collect(Collectors.toMap(PropertyBindingDefinition::getCode, p -> p));
    }

    public Map<String, ServiceDefinition> getServiceDefinitionMap() {
        return serviceDefinitionMap;
    }

    public void setServiceDefinitionMap(List<ServiceDefinition> serviceDefinitions) {
        if (null == serviceDefinitions || serviceDefinitions.isEmpty()) {
            return;
        }

        this.serviceDefinitionMap = serviceDefinitions.stream().collect(Collectors.toMap(ServiceDefinition::getCode, p -> p));
    }

    public void setServiceDefinitionMap(Map<String, ServiceDefinition> serviceDefinitionMap) {
        this.serviceDefinitionMap = serviceDefinitionMap;
    }

    public Map<String, ServiceImplementationDefinition> getServiceImplementationDefinitionMap() {
        return serviceImplementationDefinitionMap;
    }

    public void setServiceImplementationDefinitionMap(List<ServiceImplementationDefinition> serviceImplementationDefinitions) {
        if (null == serviceImplementationDefinitions || serviceImplementationDefinitions.isEmpty()) {
            return;
        }

        this.serviceImplementationDefinitionMap = serviceImplementationDefinitions.stream().collect(Collectors.toMap(ServiceImplementationDefinition::getCode, p -> p));
    }

    public void setServiceImplementationDefinitionMap(Map<String, ServiceImplementationDefinition> serviceImplementationDefinitionMap) {
        this.serviceImplementationDefinitionMap = serviceImplementationDefinitionMap;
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
        propName2AspectCollection = new HashMap<>();

        if (null != propertyBindingDefinitionMap) {
            propertyBindingDefinitionMap.forEach((propertyName, bindingDocument) -> {
                AspectModel aspectModel;
                try {
                    AspectDefinition aspectDefinition = getAspectDefinitionMap(bindingDocument.getAspectId());
                    aspectModel = AspectModel.fromDocument(aspectDefinition);

                    aspectModel.setDigitalTwin(this);
                    aspectModel.setDigitalTwinPropertyId(bindingDocument.getId());
                    aspectModel.setDigitalTwinPropertyName(propertyName);

                    String digitalSystemID = bindingDocument.getDigitalSystemID();
                    if (StrUtil.isNotBlank(digitalSystemID)) {

                        DigitalSystem digitalSystem = digitalSystemManager.getEntityById(digitalSystemID);
                        aspectModel.setDigitalSystemID(digitalSystemID);
                        if (digitalSystem instanceof AbstractDigitalSystemAdapterProvider) {
                            aspectModel.setProvider((AbstractDigitalSystemAdapterProvider) digitalSystemManager.getEntityById(digitalSystemID));
                        }

                    }

                    aspectModel.initializeEntity();
                } catch (Exception e) {
                    log.error("Digital twin initialize properties, use aspectModel definition create aspectModel error !", e);

                    throw CommonException.error(String.format("initialize digital twin properties failed. Failed reason is [%s]", e.getMessage()));
                }

                DigitalTwinProperty prop = new DigitalTwinProperty(getCode(), propertyDefinitions.get(propertyName), bindingDocument, aspectModel);
                propertyCollection.put(propertyName, prop);
                propName2AspectCollection.put(propertyName, aspectModel);
            });
        }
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
    public Boolean setRelationEntityCode(@KLServiceParameter(name = "relationCode", description = "关系code", dataType = "STRING", extraInfos = {"isRequired:true"}) String relationCode,
                                         @KLServiceParameter(name = "relationTwinCode", description = "关联孪生体code", dataType = "STRING", extraInfos = {"isRequired:true"}) String relationTwinCode,
                                         @KLServiceParameter(name = "relationEntityCode", description = "关联实体code", dataType = "STRING", extraInfos = {"isRequired:true"}) String relationEntityCode) throws Exception {
        try {
            EntityReferencesDefinition entityReferences = twinningDefinition.getEntityReferences();

            if (null == entityReferences) {
                log.error("This digital twin entityReferences is null !");

                throw StatusCodeException.error(StatusCode.E_BAD_REQUEST, "This digital twin entityReferences is null !");
            }

            List<RelationshipDefinition> references = entityReferences.getReferences();

            if (CollUtil.isEmpty(references) || !references.stream().map(RelationshipDefinition::getModelCode).toList().contains(relationTwinCode)) {
                log.error("This digital twin references is null or not relate {} twin !", relationTwinCode);

                throw StatusCodeException.error(StatusCode.E_BAD_REQUEST, String.format("This digital twin references is null or not relate %s twin !", relationTwinCode));
            }

            if (null == relationshipDefinitionMapper) {
                relationshipDefinitionMapper = Class.forName("com.zb.kl.mapper.RelationshipDefinitionMapperImpl").asSubclass(RelationshipDefinitionMapper2.class).getDeclaredConstructor().newInstance();
            }

            DigitalTwinRelation digitalTwinRelation = relationshipDefinitionMapper.getRelationShipByRelationCode(relationCode);

            if (null == digitalTwinRelation || !digitalTwinRelation.getTwinRelationCode().equals(relationTwinCode)) {
                log.error("Current relation code [{}] twin code [{}] non-correspondence. Please check relation code and set again.", relationCode, relationTwinCode);

                throw CommonException.error(String.format("Current relation code [%s] twin code [%s] non-correspondence. Please check relation code and set again.", relationCode, relationTwinCode));
            }

            List<AssociationEntity> associations = Lists.newArrayList();

            Object hashValue = RedisUtil.getHashValue(Constant.RELATION_ENTITY_PRE + abilityCode + ":" + getCode(), ThreadLocalUtil.getEntityCode());
            if (null != hashValue) {
                associations = objectMapper.convertValue(hashValue, new TypeReference<>() {
                });
            }

            associations.add(AssociationEntity.builder()
                    .abilityCode(getAbilityCode())
                    .relationCode(relationCode)
                    .twinCode(getCode())
                    .entityCode(ThreadLocalUtil.getEntityCode())
                    .relationTwinCode(relationTwinCode)
                    .relationEntityCode(relationEntityCode)
                    .build());

            RedisUtil.addHashValue(Constant.RELATION_ENTITY_PRE + abilityCode + ":" + getCode(), ThreadLocalUtil.getEntityCode(), associations);

            return Boolean.TRUE;
        } catch (Exception e) {
            log.error("Set twin relationship error !", e);

            throw StatusCodeException.error(StatusCode.E_BAD_REQUEST, String.format("Set twin relationship error. Error reason is [%s]", e.getMessage()));
        }
    }

    @KLServiceDefinition(name = "getRelationEntityCode", description = "获取当前孪生体实体关联孪生体实体code")
    @KLServiceResult(name = "result", description = "template", dataType = "DATASET")
    public DataSet getRelationEntityCode(@KLServiceParameter(name = "relationCode", description = "关系code,多个以逗号分割", dataType = "STRING", extraInfos = {"isRequired:true"}) String relationCode) throws Exception {

        List<String> relationCodes;
        if (relationCode.contains(",")) {
            relationCodes = Arrays.asList(relationCode.split(","));
        } else {
            relationCodes = Lists.newArrayList(relationCode);
        }

        return getRelationEntityCode(abilityCode, getCode(), relationCodes);
    }

    @KLServiceDefinition(name = "hasTwinEntity", description = "孪生体实体是否已存在")
    @KLServiceResult(name = "result", description = "return true when entity exists.", dataType = "BOOLEAN")
    public Boolean hasTwinEntity(@KLServiceParameter(name = "entityCode", description = "实体code", dataType = "STRING", extraInfos = {"isRequired:true"}) String entityCode) throws Exception {

        if (null == entityCode || StringUtils.isBlank(entityCode)) {

            return false;
        }

        if (RedisUtil.isMember(Constant.DIGITAL_TWIN_ENTITY_CODE, entityCode)) {

            return true;
        }

        if (null == digitalTwinEntityMapper) {

            digitalTwinEntityMapper = (DigitalTwinEntityMapper2) Class.forName(DIGITAL_TWIN_ENTITY_MAPPER_CLASS_PATH).getDeclaredConstructor().newInstance();
        }

        return null != digitalTwinEntityMapper.queryEntityByCode(entityCode);
    }

    @KLServiceDefinition(name = "addTwinEntity", description = "孪生体生成实体(手动)")
    @KLServiceResult(name = "result", description = "template", dataType = "BOOLEAN")
    public Boolean addTwinEntity(@KLServiceParameter(name = "entityCode", description = "实体code", dataType = "STRING", extraInfos = {"isRequired:true"}) String entityCode,
                                 @KLServiceParameter(name = "description", description = "描述", dataType = "STRING", extraInfos = {"isRequired:false"}) String description,
                                 @KLServiceParameter(name = "entityDataId", description = "实体唯一标识", dataType = "STRING", extraInfos = {"isRequired:true"}) String entityDataId,
                                 @KLServiceParameter(name = "entityName", description = "实体名称", dataType = "STRING", extraInfos = {"isRequired:true"}) String entityName) throws Exception {

        if (!ThreadLocalUtil.isDigitalTwinInfoIntact()) {

            throw new StatusCodeException(StatusCode.E_BAD_REQUEST, "Execute environment is not intact[" + ThreadLocalUtil.print() + "] when add digital entity.");
        }

        if (StringUtils.isBlank(entityCode) || StringUtils.isBlank(entityDataId) || StringUtils.isBlank(entityName)) {

            throw StatusCodeException.error(StatusCode.E_BAD_REQUEST, "Params[entityCode, entityName, entityDataId] can't be null or empty!");
        }

        assert (StringUtils.equals(getAbilityCode(), ThreadLocalUtil.getAbilityCode())
                && StringUtils.equals(getCode(), ThreadLocalUtil.getTwinCode())) : "Add digital twin environment los control";

        if (hasTwinEntity(entityCode)) {

            log.warn("EntityCode [{}] already exist!", entityCode);

            throw StatusCodeException.error(StatusCode.E_BAD_REQUEST, "EntityCode already exist!");
        }

        LocalStoreInfo newStoreInfo = LocalStoreInfo.builder()
                .abilityCode(abilityCode)
                .twinCode(getCode())
                .entityCode(entityCode)
                .entityDataId(entityDataId)
                .build();

        try (DigitalEntityReserver reserver = new DigitalEntityReserver(newStoreInfo)) {

            Set<Map.Entry<String, DigitalTwinProperty>> entries = propertyCollection.entrySet();
            for (Map.Entry<String, DigitalTwinProperty> entry : entries) {
                DigitalTwinProperty twinProperty = entry.getValue();

                twinProperty.getAspectModel().initBuildInProperties();
            }

            //脚本生成的实体id - 数字系统实体id
            RedisUtil.addValue(Constant.RELATION_ENTITY_MAPPING_PRE + entityCode, entityDataId);
            RedisUtil.addSetValues(Constant.DIGITAL_TWIN_ENTITY_CODE, entityCode);

            DigitalTwinEntity digitalTwinEntity = DigitalTwinEntity.builder()
                    .id(UUID.randomUUID().toString())
                    .entityCode(entityCode)
                    .entityName(entityName)
                    .twinId(getId())
                    .twinCode(getCode())
                    .twinName(getCode())
                    .abilityCode(abilityCode)
                    .processCode(processCode)
                    .entityDataId(entityDataId)
                    .generateType(1)
                    .description(description)
                    .build();

            digitalTwinEntityMapper.save(digitalTwinEntity);

            log.info("DigitalTwinEntityId persistence to DB completed ! digitalTwinEntity = [{}]", JSON.toJSONString(digitalTwinEntity));
        }

        return Boolean.TRUE;
    }

    @KLServiceDefinition(name = "editTwinEntity", description = "编辑孪生体实体")
    @KLServiceResult(name = "result", description = "template", dataType = "BOOLEAN")
    public Boolean editTwinEntity(@KLServiceParameter(name = "entityCode", description = "实体code", dataType = "STRING", extraInfos = {"isRequired:true"}) String entityCode,
                                  @KLServiceParameter(name = "id", description = "id", dataType = "STRING", extraInfos = {"isRequired:true"}) String id,
                                  @KLServiceParameter(name = "description", description = "描述", dataType = "STRING", extraInfos = {"isRequired:true"}) String description,
                                  @KLServiceParameter(name = "entityName", description = "实体名称", dataType = "STRING", extraInfos = {"isRequired:true"}) String entityName) throws Exception {
        if (!RedisUtil.isMember(Constant.DIGITAL_TWIN_ENTITY_CODE, entityCode)) {
            log.warn("EntityCode [{}] not exist in Redis !", entityCode);

            throw StatusCodeException.error(StatusCode.E_BAD_REQUEST, String.format("EntityCode [%s] not exist in Redis !", entityCode));
        }

        if (null == digitalTwinEntityMapper) {
            digitalTwinEntityMapper = (DigitalTwinEntityMapper2) Class.forName(DIGITAL_TWIN_ENTITY_MAPPER_CLASS_PATH).getDeclaredConstructor().newInstance();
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

            throw new StatusCodeException(StatusCode.E_BAD_REQUEST, String.format("Property [%s] not found in DigitalTwin[%s]", propertyName, getCode()));
        }

        if (DataType.ASPECT != twinProperty.getDataType()) {
            throw new StatusCodeException(StatusCode.E_BAD_REQUEST, String.format("Property [%s] is not a DigitalModel in DigitalTwin[%s]", propertyName, getCode()));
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
            throw new StatusCodeException(StatusCode.E_NOT_FOUND, String.format("Property [%s] not found in [%s]", propertyName, getCode()));
        }

        AspectProperty property = JSON.parseObject(JSON.toJSONString(digitalEntityPropValue), AspectProperty.class);

        DataSet dataSet = new DataSet();
        KVCollection values = new KVCollection();
        dataSet.addField(property.getPropertyDefinition());
        values.setValue(propertyName, property.getTimeValue().getValue());
        dataSet.addRow(values);

        return dataSet;
    }

    public void setPropertyValue(String propertyName, DataSet dataSet, String entityCodeColumnName) {
        String entityCode;
        String entityDataId = ThreadLocalUtil.getEntityDataId();

        try {
            entityCode = initScriptHandler.generateDigitalEntityID(this);
            if (StrUtil.isBlank(entityCode)) {
                log.warn("Not acquire entityCode ! dataSet = [{}]", dataSet.toJSON());

                return;
            }

            ThreadLocalUtil.setEntityCode(entityCode);
            log.info("Get entityCode completed, the entityCode = [{}]", entityCode);

            if (RedisUtil.isMember(Constant.DIGITAL_TWIN_ENTITY_CODE, entityCode)) {
                log.warn("DigitalTwinEntityId already exist in Redis! entityDataId = [{}]", entityCode);

                return;
            }
        } catch (Exception e) {
            log.error("Execute init script code Error !");

            return;
        }

        //1.获取分布式时锁
        RLock lock = RedissonUtil.getRedissonClient().getLock(twinningDefinition.getCentre() + "_" + getCode());
        try {
            if (null != lock) {
                lock.lock();
            }
            //2.double check
            if (RedisUtil.isMember(Constant.DIGITAL_TWIN_ENTITY_CODE, entityCode)) {
                log.warn("DigitalTwinEntityId already exist in Redis! entityDataId = [{}]", entityCode);

                return;
            }

            //脚本生成的实体id - 数字系统实体id
            RedisUtil.addValue(Constant.RELATION_ENTITY_MAPPING_PRE + entityCode, entityDataId);
            RedisUtil.addSetValues(Constant.DIGITAL_TWIN_ENTITY_CODE, entityCode);

            DigitalTwinEntity digitalTwinEntity = DigitalTwinEntity.builder()
                    .id(UUID.randomUUID().toString())
                    .entityCode(entityCode)
                    .entityName(entityCode)
                    .twinId(getId())
                    .twinCode(getCode())
                    .twinName(getCode())
                    .abilityCode(abilityCode)
                    .processCode(processCode)
                    .entityDataId(entityDataId)
                    .entityDataColumnName(entityCodeColumnName)
                    .generateType(0)
                    .twinPropName(propertyName)
                    .build();

            if (null == digitalTwinEntityMapper) {
                digitalTwinEntityMapper = (DigitalTwinEntityMapper2) Class.forName(DIGITAL_TWIN_ENTITY_MAPPER_CLASS_PATH).getDeclaredConstructor().newInstance();
            }

            digitalTwinEntityMapper.save(digitalTwinEntity);

            log.info("DigitalTwinEntityId persistence to DB completed ! digitalTwinEntity = [{}]", JSON.toJSONString(digitalTwinEntity));
        } catch (Exception e) {
            log.error("NewInstance digitalTwinEntityMapper error !", e);
        } finally {
            if (null != lock) {
                lock.unlock();
            }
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
        return Constant.DIGITAL_TWIN_ENTITY_PRE + getCode() + ":" + ThreadLocalUtil.getEntityCode();
    }

    /**
     * 刘成更新孪生体时使用 update_[能力中心]_[数字线程code]_[孪生体模型名称],刘成使用
     *      eg:update_12771259453344_13287447237761_demo_twin
     *
     * @return
     */
    public String getUpdateKey() {
        return "update_" + abilityCode + "_" + processCode + "_" + getCode();
    }

    /**
     * 获取孪生体管理器中 能力中心code-孪生体code-流程code
     *      eg:12771259453344-demo_twin-1328744723776
     *
     * @return ability-digitalTwinCode-processCode
     */
    public String getAbilityTwinProcessCode() {
        if (StrUtil.isBlank(abilityCode) || StrUtil.isBlank(getCode()) || StrUtil.isBlank(processCode)) {
            log.warn("Lack necessity msg eg entity abilityCode twinCode processCode");

            throw CommonException.error(String.format("Lack necessity msg eg entity abilityCode [%s] twinCode [%s] processCode [%s]",
                    abilityCode, getCode(), processCode));
        }

        return abilityCode + "-" + getCode() + "-" + processCode;
    }

    /**
     * 获取孪生体管理器中 能力中心code-孪生体code-
     *      eg:12771259453344-demo_twin-
     *
     * @return ability-digitalTwinCode
     */
    public String getAbilityTwinCode() {
        if (StrUtil.isBlank(abilityCode) || StrUtil.isBlank(getCode())) {
            log.warn("Lack necessity msg eg entity abilityCode twinCode ");

            throw CommonException.error(String.format("Lack necessity msg eg entity abilityCode [%s] twinCode [%s]",
                    abilityCode, getCode()));
        }

        //创建孪生体时携带processCode,需要精确查找
        if (null != processCode) {
            return StrUtil.join("-", abilityCode, getCode(), processCode);
        }

        //加后缀防止有孪生体名称前缀相同 eg:12771259453344-demo_twin 12771259453344-demo_twin2
        return abilityCode + "-" + getCode() + "-";
    }

    /**
     * 获取孪生体管理器中 能力中心+孪生体名称的值，网关使用
     *      eg:gateway:twinService:12771259453344_demo_twin
     *
     * @return ability_digitalTwinId
     */
    public String getAbilityTwinCodeGateway() {
        if (StrUtil.isBlank(abilityCode) || StrUtil.isBlank(getCode())) {
            log.warn("Lack necessity msg eg entity abilityCode twinCode");

            throw CommonException.error(String.format("Lack necessity msg eg entity abilityCode [%s] twinCode [%s]", abilityCode, getCode()));
        }

        return "gateway:twinService:" + abilityCode + "_" + getCode();
    }

    /**
     * 获取孪生体管理器中 能力中心与processCode的值，网关使用
     *      eg: gateway:twinIp:12771259453344_1328744723776
     *
     * @return ability_digitalTwinId
     */
    public String getAbilityAndProcessCode() {
        if (StrUtil.isBlank(getAbilityCode()) || StrUtil.isBlank(getProcessCode())) {
            log.warn("Lack Necessity Msg eg Entity Ability ProcessCode");

            return null;
        }

        return "gateway:twinIp:" + getAbilityCode() + "_" + getProcessCode();
    }

    public String getAbilityCode() {
        return abilityCode;
    }

    public void setAbilityCode(String abilityCode) {
        this.abilityCode = abilityCode;
    }

    public String getParentName() {
        return parentName;
    }

    public void setParentName(String parentName) {
        this.parentName = parentName;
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

    public Map<String, AssociationEntity> getAssociationEntityMap() {
        return associationEntityMap;
    }

    public void setAssociationEntityMap(Map<String, AssociationEntity> associationEntityMap) {
        this.associationEntityMap = associationEntityMap;
    }

    public AspectDefinition getAspectDefinitionMap(String aspectId) {
        return aspectDefinitionMap.get(aspectId);
    }

    public void setAspectDefinitionMap(List<AspectDefinition> aspectDefinitions) {
        if (CollUtil.isNotEmpty(aspectDefinitions)) {
            this.aspectDefinitionMap = aspectDefinitions.stream().collect(Collectors.toMap(AspectDefinition::getId, a -> a));
        } else {
            this.aspectDefinitionMap = Maps.newHashMap();
        }
    }

    private interface JSONPropertyValueParser<T1, T2, T3, T4, R> {
        R apply(T1 t1, T2 t2, T3 t3, T4 t4) throws Exception;
    }

}
