package com.zb.kl.kldtcommons.skeleton;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import com.zb.kl.kldtcommons.common.exceptions.CommonException;
import com.zb.kl.kldtcommons.common.exceptions.StatusCode;
import com.zb.kl.kldtcommons.common.exceptions.StatusCodeException;
import com.zb.kl.kldtcommons.common.utils.EntityUtilities;
import com.zb.kl.kldtcommons.digital_system.definition.AbstractDigitalSystemAdapterProvider;
import com.zb.kl.kldtcommons.digital_system.instance.noah.NoahDigitalSystem;
import com.zb.kl.kldtcommons.entity.DigitalTwinEntity;
import com.zb.kl.kldtcommons.entity.interfaces.IPropertyProvider;
import com.zb.kl.kldtcommons.entity.interfaces.IServiceProvider;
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
import com.zb.kl.kldtcommons.types.basictypes.*;
import com.zb.kl.kldtcommons.types.collections.KVCollection;
import com.zb.kl.kldtcommons.utils.RedisUtil;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @author lenovo
 */
@KLPropertyDefinitions(properties = {
        @KLPropertyDefinition(name = "name", description = "DigitalTwin name", dataType = "STRING", extraInfos = {"propertyType:Constant", "isReadOnly:true", "isBuiltIn:true"}),
        @KLPropertyDefinition(name = "displayName", description = "DigitalTwin display name", dataType = "STRING", extraInfos = {"propertyType:Constant", "isReadOnly:true", "isBuiltIn:true"}),
        @KLPropertyDefinition(name = "description", description = "DigitalTwin description", dataType = "STRING", extraInfos = {"propertyType:Constant", "isReadOnly:true", "isBuiltIn:true"}),
        @KLPropertyDefinition(name = "parentName", description = "Parent name of the DigitalTwin", dataType = "STRING", extraInfos = {"propertyType:Constant", "isReadOnly:true", "isBuiltIn:true"})
})
@KLDigitalTwin(name = "DigitalTwin")
public class DigitalTwin extends BaseSkeleton implements IServiceProvider, IPropertyProvider {
    private static final Logger LOG = LoggerFactory.getLogger(DigitalTwin.class);

    private static final Set<String> INNER_PROPERTIES;

    private static final String DIGITAL_TWIN_ENTITY_PREFIX = "DIGITAL:TWIN:ENTITY:ID";

    /**
     * 流程id
     */
    private String flowId;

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

    protected Map<String, PropertyBindingDefinition> propertyBindingDefinitionMap;

    private Map<String, ServiceDefinition> serviceDefinitionMap;

    private Map<String, ServiceImplementationDefinition> serviceImplementationDefinitionMap;

    /*DigitalTwin properties*/
    private LinkedHashMap<String, DigitalTwinProperty> propertyCollection;

    /*Handler collection*/
    private Map<String, IServiceHandler> serviceHandlerCollection;

    private static final DigitalTwinInitScriptHandler initScriptHandler = new DigitalTwinInitScriptHandler();

    private static final DigitalSystemManager digitalSystemManager = DigitalSystemManager.getInstance();

    private DigitalTwinEntityMapper2 digitalTwinEntityMapper;

    static {
        INNER_PROPERTIES = new HashSet<>(4);
        INNER_PROPERTIES.add("name");
        INNER_PROPERTIES.add("displayName");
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

        this.setStatus(DigitalTwinStatus.INITIALIZE_ENTITY.getCode());
    }

    @Override
    public void initializeDigitalTwin() {
        //TODO: need get the script code from digitail twin definition
        initScriptHandler.initializeHandler("");

        initializeHandlers();

        this.setStatus(DigitalTwinStatus.INITIALIZE_DIGITAL.getCode());
    }

    @Override
    public void startDigitalTwin() {
        this.setStatus(DigitalTwinStatus.START.getCode());
    }

    @Override
    public void offLineDigitalTwin() {
        this.setStatus(DigitalTwinStatus.DISABLE.getCode());
    }

    @Override
    public void stopDigitalTwin() {
        this.setStatus(DigitalTwinStatus.STOP.getCode());
    }

    @Override
    public void cleanupDigitalTwin() {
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

            /* 1.initialize service handler*/
            if (null != serviceHandlerCollection) {
                LOG.warn("DigitalTwin [{}] [{}] service handler already initialized.", getName(), serviceHandlerCollection.size());
            } else {
                serviceHandlerCollection = initializeHandlers(this, clazz, serviceImplementationDefinitionMap);
            }

        } catch (Exception ex) {
            LOG.error("DigitalTwin [{}] initialize failed.", getName());

            throw new RuntimeException(ex);
        }
    }

    private static DigitalTwin createDigitalTwinInstance(TwinningDefinition document) throws Exception {
        Class<? extends DigitalTwin> skeleton = getSkeletonClass(document);

        if (null == skeleton) {
            return null;
        }

        return skeleton.newInstance();
    }

    private static Class<? extends DigitalTwin> getSkeletonClass(TwinningDefinition document) throws ClassNotFoundException {
        if (null == document) {
            return null;
        }

        ClassLoader classLoader = DigitalTwin.class.getClassLoader();

        if (null == document.getSkeleton()) {
            return null;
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
        System.out.println("test ===== test");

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
        if (null == propertyCollection) {
            return DataType.NOTHING;
        }

        DigitalTwinProperty prop = propertyCollection.get(propertyName);
        if (null != prop) {
            return DataType.valueOf(prop.getPropertyDefinition().getDataType());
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

        //TODO:
        throw new UnsupportedOperationException();
    }

    @Override
    public DataSet getAspectValue(String propertyName, String... aspectPropNames) throws Exception {

        //TODO
        throw new UnsupportedOperationException();
        //return new DataSet();
    }

    /**
     * Set value and timestamp for a property. The value of any data type can be set through string value.
     * @param value property value's in <code>DataSet</code> format
     * @throws Exception the give property is not exist or internal error
     */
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

            defValue = DataType.convertToPrimitive(value, DataType.valueOf(definition.getDataType()));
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
     * Execute service by name and parameters.
     *
     * @param serviceName the service name
     * @param params      parameter list
     * @return The service result in <code>DataSet</code>
     * @throws Exception the given service name not exist or thing is not in start status.
     */
    @Override
    public DataSet executeService(String serviceName, KVCollection params) throws Exception {
        String entityId = params.getStringValue("entityId");

        if (null == entityId) {
            LOG.error("Lack entityId info !");

            throw CommonException.error("Lack entityId info !");
        }

        ServiceDefinition serviceDefinition = getServiceDefinition(serviceName);

        if (LOG.isDebugEnabled()) {
            StringBuilder sb = new StringBuilder();
            if (params != null) {

                Set<String> paramSet = params.keySet();
                for (String param : paramSet) {
                    sb.append(param).append("=").append(params.getStringValue(param)).append("; ");
                }
            }

            LOG.debug("[{}] Process service start: {}({})", getName(), serviceName, params == null ? "NULL..." : sb.toString());
        }

        if (null == serviceDefinition) {
            throw new StatusCodeException(StatusCode.E_NOT_IMPLEMENTED,
                    "DigitalTwin [" + getName() + "] does not implement service [" + serviceName + "]");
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

        IServiceHandler handler = serviceHandlerCollection.get(serviceName);

        if (handler != null) {
            return handler.processService(this, params);
        }

        throw new StatusCodeException(StatusCode.E_NOT_IMPLEMENTED, "No service handler defined for service "
                + serviceName + "] on thing [" + getName() + "]");
    }

    /**
     * Get the service definition list, include those defined in parent template.
     *
     * @return The service definition list
     */
    public Map<String, ServiceDefinition> getServiceDefinitions() {
        return serviceDefinitionMap;
    }

    /**
     * Get the service definition by service name, include the one defined in parent template.
     *
     * @param serviceName The service name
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

            throw new RuntimeException("DigitalTwin[" + getName() + "] service handler not initialize.");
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
        entity.setDisplayName(document.getDisplayName());
        entity.setDescription(document.getDescription());
        entity.setPropertyDefinitionMap(document.getProperties());
        entity.setPropertyBindingDefinitionMap(document.getPropertyBindings());
        entity.setServiceDefinitionMap(document.getServices());
        entity.setServiceImplementationDefinitionMap(document.getServiceImplementations());
        entity.setTwinningDefinition(document);
        entity.setTemplateName(document.getParentId());

        return entity;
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

    public String getFlowId() {
        return flowId;
    }

    public void setFlowId(String flowId) {
        this.flowId = flowId;
    }

    public LinkedHashMap<String, DigitalTwinProperty> getPropertyCollection() {
        return propertyCollection;
    }

    public void setPropertyCollection(LinkedHashMap<String, DigitalTwinProperty> propertyCollection) {
        this.propertyCollection = propertyCollection;
    }

    public Map<String, IServiceHandler> getServiceHandlerCollection() {
        return serviceHandlerCollection;
    }

    public void setServiceHandlerCollection(Map<String, IServiceHandler> serviceHandlerCollection) {
        this.serviceHandlerCollection = serviceHandlerCollection;
    }

    protected void initializeProperties() {
        Map<String, PropertyDefinition> propertyDefinitions = getPropertyDefinitions();
        if (null == propertyDefinitions || propertyDefinitions.isEmpty()) {
            return;
        }

        propertyCollection = new LinkedHashMap<>(propertyDefinitions.size());

        propertyBindingDefinitionMap.forEach((propertyName, bindingDocument) -> {
            AspectModelManager modelManager = AspectModelManager.getInstance();
            String aspectId = bindingDocument.getAspectId();

            AspectModel inputParam = new AspectModel();
            inputParam.setId(aspectId);

            AspectModel aspectModel = modelManager.getEntity(inputParam);

            //定义可公用
            AspectModel targetAspectModel = BeanUtil.copyProperties(aspectModel, AspectModel.class, "propertyCollection", "serviceHandlerCollection");

            if (null == aspectModel) {
                LOG.warn("当前孪生体[{}]绑定的数字模型[{}]不存在", getName(), aspectId);

                return;
            }

            //重新构建属性对象、处理器
            targetAspectModel.initializeEntity();
            targetAspectModel.initializeDigitalTwin();

            DigitalTwinProperty prop = new DigitalTwinProperty(getName(), propertyDefinitions.get(propertyName), bindingDocument, targetAspectModel);

            propertyCollection.put(propertyName, prop);

            /**
             * 设置数字系统实例
             */
            String digitalSystemID = bindingDocument.getDigitalSystemID();
            if (StrUtil.isNotBlank(digitalSystemID)) {
                NoahDigitalSystem param = new NoahDigitalSystem();
                param.setDigitalSystemCode(digitalSystemID);

                //todo 改变了原来的aspectModel数据,需要处理
                aspectModel.setDigitalTwinPropertyName(propertyName);
                aspectModel.setDigitalTwin(this);
                aspectModel.setProvider((AbstractDigitalSystemAdapterProvider) digitalSystemManager.getEntity(param));

                targetAspectModel.setDigitalTwin(this);
                targetAspectModel.setProvider((AbstractDigitalSystemAdapterProvider) digitalSystemManager.getEntity(param));
                targetAspectModel.setDigitalTwinPropertyName(propertyName);
            }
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

    @KLServiceDefinition(name = "getParent", description = "获取父节点")
    @KLServiceResult(name = "result", description = "template", dataType = "STRING")
    public String getParent() throws Exception {
        return getTemplateName();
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

    public void setPropertyValue(String propertyName, DataSet dataSet) {
        //1.从dataset中获取孪生体实体id
        //2.孪生体实体对象集合中根据实体ID获取实体对象，并且加入集合
        //3.如果不存在实体对象则创建
        //4.根据propertyName获取孪生体实体的数字模型对象
        //5.如果不存在就创建数字模型对象
        //6.更新数据流程（当前值--内存、共享缓存）
        try {
            AspectModel aspect = getAspectModel(propertyName);
            aspect.setPropertyValue(dataSet);

            String entityID = initScriptHandler.generateDigitalEntityID(this);
            entityID = dataSet.getFirstRow().getStringValue("entityId");

            //7.判断当前孪生体实体是否已创建，如未创建执行孪生体的初始化脚本
            if (StrUtil.isNotBlank(entityID)) {
                //todo 需要存入的数据,思考从哪里获取
                DigitalTwinEntity digitalTwinEntity = DigitalTwinEntity.builder()
                        .digitalTwinId(this.getId())
                        .digitalTwinName(this.getName())
                        .digitalTwinEntityId(entityID)
                        //todo 实体名称哪里获取
                        .digitalTwinEntityName("digital twin entity name")
                        //todo 能力中心id哪里获取
                        .capacityCenterId("capacity center id")
                        .build();

                if (null == digitalTwinEntityMapper) {
                    digitalTwinEntityMapper = (DigitalTwinEntityMapper2) Class.forName("com.zb.kl.mapper.DigitalTwinEntityMapperImpl").newInstance();
                }

                digitalTwinEntityMapper.save(digitalTwinEntity);

                RedisUtil.addSetValues(DIGITAL_TWIN_ENTITY_PREFIX, entityID);
            }
        } catch (Exception e) {
            LOG.error("AspectModel class newInstance error !", e);
        }
    }

    //todo 不存在属性面aspectModel不为空的情况？需要思考一下
    public AspectModel getAspectModel(String propertyName) throws InstantiationException, IllegalAccessException {
        DigitalTwinProperty twinProperty = propertyCollection.get(propertyName);

        if (null != twinProperty) {
            return twinProperty.getAspectModel();
        }

        return null;
    }
}
