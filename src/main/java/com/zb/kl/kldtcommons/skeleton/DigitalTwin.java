package com.zb.kl.kldtcommons.skeleton;

import cn.hutool.core.bean.BeanUtil;
import com.zb.kl.kldtcommons.common.exceptions.StatusCode;
import com.zb.kl.kldtcommons.common.exceptions.StatusCodeException;
import com.zb.kl.kldtcommons.common.utils.EntityUtilities;
import com.zb.kl.kldtcommons.entities.interfaces.IPropertyProvider;
import com.zb.kl.kldtcommons.entities.interfaces.IServiceProvider;
import com.zb.kl.kldtcommons.handlers.IServiceHandler;
import com.zb.kl.kldtcommons.handlers.JavaScriptServiceHandler;
import com.zb.kl.kldtcommons.handlers.JavaServiceHandler;
import com.zb.kl.kldtcommons.manager.AspectModelManager;
import com.zb.kl.kldtcommons.metadata.*;
import com.zb.kl.kldtcommons.metadata.annotations.*;
import com.zb.kl.kldtcommons.types.DataSet;
import com.zb.kl.kldtcommons.types.DataType;
import com.zb.kl.kldtcommons.types.ModelType;
import com.zb.kl.kldtcommons.types.basictypes.BasicDouble;
import com.zb.kl.kldtcommons.types.basictypes.BasicFloat;
import com.zb.kl.kldtcommons.types.basictypes.BasicInteger;
import com.zb.kl.kldtcommons.types.basictypes.IBasicType;
import com.zb.kl.kldtcommons.types.collections.KVCollection;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.*;
import java.util.stream.Collectors;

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

    private String parentName;

    private TwinningDefinition twinningDocument;

    /*DigitalTwin properties*/
    private LinkedHashMap<String, DigitalTwinProperty> propertyCollection;

    /*Handler collection*/
    private Map<String, IServiceHandler> serviceHandlerCollection;

    private Map<String, PropertyDefinition> propertyDocumentMap;

    private Map<String, PropertyBindingDefinition> propertyBindingDocumentMap;

    private Map<String, ServiceDefinition> serviceDocumentMap;

    private Map<String, ServiceImplementationDefinition> serviceImplementationDocumentMap;

    static {
        INNER_PROPERTIES = new HashSet<>(4);
        INNER_PROPERTIES.add("name");
        INNER_PROPERTIES.add("displayName");
        INNER_PROPERTIES.add("description");
        INNER_PROPERTIES.add("baseTemplate");
    }

    public DigitalTwin() {
    }

    @Override
    public final ModelType getModelType() {
        return ModelType.DigitalTwin;
    }

    // API for lifecycle
    @Override
    public final void initialize() {

        initializeProperties();

//        super.initialize();
    }

    public final void thingInitialize() {

        try {

            Class<? extends DigitalTwin> clazz = getSkeletonClass(twinningDocument);

            /* 1.initialize service handler*/
            if (null != serviceHandlerCollection) {

                LOG.warn("DigitalTwin [{}] [{}] service handler already initialized.", getName(), serviceHandlerCollection.size());
            } else {
                //TODO:
//                serviceHandlerCollection = initializeServiceHandlers(LOG, clazz, reference);

                serviceHandlerCollection = initializeHandlers(this, clazz, serviceImplementationDocumentMap);
            }

        } catch (Exception ex) {

            LOG.error("DigitalTwin [{}] initialize failed.", getName());

            throw new RuntimeException(ex);
        }
    }

    @Override
    public final void entityCleanup() {
        super.entityCleanup();

        this.propertyCollection = null;
    }

    @Override
    public void active() {
        thingInitialize();
    }

    /*public final void activate() {
        LOG.info("activate DigitalTwin {}", getName());

        thingInitialize();

    }*/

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

    @KLServiceDefinition(name = "GetTemplate", description = "Get template name of the thing")
    @KLServiceResult(name = "result", description = "template", dataType = "STRING")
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
     * @param utcMillis     timestamp of property value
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
        return propertyDocumentMap; //new LinkedHashMap<>(runtimeModel.getImpl().getProperties());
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

        return digitalTwinProperty.getPropertyDocument();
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
            return DataType.valueOf(prop.getPropertyDocument().getDataType());
        }

        return DataType.NOTHING;
    }

    /**
     * Set value and timestamp for a property. The value of any data type can be set through string value.
     *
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

    /**
     * Get the value of multiple specified properties
     *
     * @param Comma-separated property names, and blank for all properties. For example : prop1,prop2
     * @return the value
     * @throws Exception the give property is not exist or internal error
     */
  /*@KLServiceDefinition(name = "GetMultiPropertyValue", description = "Get the value of multiple specified properties")
  @KLServiceResult(name = "result", description = "Property values", dataType = "DATASET")
  public DataSet getMultiPropertyValue(@KLServiceParameter(name = "propertyNames", description = "Comma-separated property names, and blank for all properties", dataType = "STRING") String propertyNames) throws Exception {
    Set<String> names = DigitalTwinUtils.getPropertyNamesFromCSVWithDefault(this, propertyNames);
    return getPropertyValues(names);
  }

  private DataSet getPropertyValues(Set<String> propertyNames) throws Exception {
    DataSet it = new DataSet();

    KVCollection values = new KVCollection();
    for (String propertyName : propertyNames) {
      DigitalTwinProperty prop = getProperty(propertyName);

      if (prop == null) {
        throw new StatusCodeException(StatusCode.E_NOT_FOUND, "Property [" + propertyName + "] not found in [" + getName() + "]");
      }

      it.addField(prop.getPropertyDefinition());

      IBasicType value = prop.getTimeValue().getValue();
      values.put(propertyName, value == null ? null : value.clone());
    }

    it.addRow(values);

    return it;
  }*/
    protected void internalSetProperty(DigitalTwinProperty property, String aspectPropName, IBasicType value,
                                       long utcMillis) throws Exception {
        PropertyDefinition definition = property.getPropertyDocument();
        String propertyName = definition.getName();
        DataType defDataType = DataType.valueOf(definition.getDataType());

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
            DataSet result = handler.processService(this, params);

            return result;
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
        Map<String, ServiceDefinition> services = new LinkedHashMap<>();

        //TODO:
        //services.putAll(runtimeModel.getImpl().getServiceDocuments());

        return services;
    }

    /**
     * Get the service definition by service name, include the one defined in parent template.
     *
     * @param serviceName The service name
     * @return Definition of the service
     */
    @Override
    public ServiceDefinition getServiceDefinition(String serviceName) {
        return serviceDocumentMap.get(serviceName);
    }

    public Map<String, ServiceImplementationDefinition> getServiceImplDefinitions() {
        return serviceImplementationDocumentMap;
    }

    public IServiceHandler getServiceHandler(String serviceName) {

        if (null == serviceHandlerCollection) {

            throw new RuntimeException("DigitalTwin[" + getName() + "] service handler not initialize.");
        }

        return serviceHandlerCollection.get(serviceName);
    }

  /*private void setRuntimeModel(DigitalTwinModelInstance runtimeModel) {
    this.runtimeModel = runtimeModel;
  }*/

    public static DigitalTwin fromDocument(final TwinningDefinition document) throws Exception {

        if (null == document) {
            throw new StatusCodeException(StatusCode.E_BAD_REQUEST, "Cannot create DigitalTwin due to Document is NULL");
        }

        EntityUtilities.validateEntityName(document.getName());

        String templateName = document.getParentId();
        /*if (StringUtils.isBlank(templateName)) {
            throw new StatusCodeException(StatusCode.E_BAD_REQUEST, "DigitalTwin's template is empty. DigitalTwin "
                    + "name: " + document.getName());
        }*/

        //TODO:
        DigitalTwin entity = createDigitalTwinInstance(document);
        if (entity == null) {
            throw new StatusCodeException(StatusCode.E_BAD_REQUEST, "Cannot create DigitalTwin due to skeleton of template [" + templateName + "] not exists.");
        }

        //entity.setOrigin(document.getOriginType());
        //entity.setID(String.valueOf(document.getEntity_id()));
        entity.setName(document.getName());
        entity.setDisplayName(document.getDisplayName());
        entity.setDescription(document.getDescription());
        entity.setPropertyDocumentMap(document.getProperties());
        entity.setPropertyBindingDocumentMap(document.getPropertyBindings());
        entity.setServiceDocumentMap(document.getServices());
        entity.setServiceImplementationDocumentMap(document.getServiceImplementations());
        entity.setTwinningDocument(document);

        entity.setTemplateName(document.getParentId());
        //entity.setRuntimeModel(document);

        // fixme: the document's memory can not free. Is it ok?

        return entity;
    }

  /*private static DigitalTwin createDigitalTwinInstance(DigitalTwinModelInstance document) throws Exception {

    Class<? extends DigitalTwin> skeleton = getSkeletonClass(document);
    if (null == skeleton) {

      return null;
    }
    
    return (DigitalTwin) skeleton.newInstance();
  }

  private static Class<? extends DigitalTwin> getSkeletonClass(DigitalTwinModelInstance document) throws ClassNotFoundException {

    ClassLoader classLoader = document.getClassLoader();
    if (classLoader == null) {

      classLoader = DigitalTwin.class.getClassLoader();
    }

    if (null == document.getImpl() || StringUtils.isBlank(document.getImpl().getReflectionClass())) {

      return null;
    }

    return Class.forName(document.getImpl().getReflectionClass(), true, classLoader).asSubclass(DigitalTwin.class);
  }*/

    public static boolean isInnerProperty(String name) {
        return INNER_PROPERTIES.contains(name);
    }

    public Map<String, PropertyDefinition> getPropertyDocumentMap() {
        return propertyDocumentMap;
    }

    public void setPropertyDocumentMap(List<PropertyDefinition> propertyDocuments) {
        if (null == propertyDocuments || propertyDocuments.isEmpty()) {
            return;
        }

        this.propertyDocumentMap = propertyDocuments.stream().collect(Collectors.toMap(PropertyDefinition::getName, p -> p));
    }

    public Map<String, PropertyBindingDefinition> getPropertyBindingDocumentMap() {
        return propertyBindingDocumentMap;
    }

    public void setPropertyBindingDocumentMap(List<PropertyBindingDefinition> bindingDocuments) {
        if (null == bindingDocuments || bindingDocuments.isEmpty()) {
            return;
        }

        this.propertyBindingDocumentMap = bindingDocuments.stream().collect(Collectors.toMap(PropertyBindingDefinition::getName, p -> p));
    }

    public Map<String, ServiceDefinition> getServiceDocumentMap() {
        return serviceDocumentMap;
    }

    public void setServiceDocumentMap(List<ServiceDefinition> serviceDocuments) {
        if (null == serviceDocuments || serviceDocuments.isEmpty()) {
            return;
        }

        this.serviceDocumentMap = serviceDocuments.stream().collect(Collectors.toMap(ServiceDefinition::getName, p -> p));
    }

    public Map<String, ServiceImplementationDefinition> getServiceImplementationDocumentMap() {
        return serviceImplementationDocumentMap;
    }

    public void setServiceImplementationDocumentMap(List<ServiceImplementationDefinition> serviceImplementationDocuments) {
        if (null == serviceImplementationDocuments || serviceImplementationDocuments.isEmpty()) {
            return;
        }

        this.serviceImplementationDocumentMap = serviceImplementationDocuments.stream().collect(Collectors.toMap(ServiceImplementationDefinition::getName, p -> p));
    }

    public Map<String, IServiceHandler> initializeHandlers(IServiceProvider serviceProvider, Class reflectionClass, Map<String, ServiceImplementationDefinition> services) {

        Map<String, IServiceHandler> handlers = new HashMap<>();
        if (null == services || services.isEmpty()) {

            return handlers;
        }

        services.values().forEach(impl -> {
            String serviceName = impl.getName();

            // We should ignore subscription's implementations
            ServiceDefinition def = serviceProvider.getServiceDefinition(serviceName);
            if (def == null) {
                return;
            }

            try {
                IServiceHandler handler = createServiceHandler(serviceProvider, impl, reflectionClass);

                if (handler != null) {
                    handlers.put(serviceName, handler);
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        });

        return handlers;
    }


    private IServiceHandler createServiceHandler(IServiceProvider serviceProvider, ServiceImplementationDefinition serviceImplementation, Class reflectionClass) throws Exception {
        IServiceHandler handler = null;

        if (serviceImplementation.getProcessType().equals("java")) {
            handler = new JavaServiceHandler(reflectionClass);
        } else if (serviceImplementation.getProcessType().equals("js")) {
            handler = JavaScriptServiceHandler.class.newInstance();
        }

        if (handler != null) {
            handler.setServiceImplementation(serviceImplementation);
            handler.setServiceDefinition(serviceProvider.getServiceDefinition(serviceImplementation.getName()));
            handler.initialize();
        }

        return handler;
    }

    protected void initializeProperties() {

        Map<String, PropertyDefinition> propertyDefinitions = getPropertyDefinitions();
        if (null == propertyDefinitions || propertyDefinitions.isEmpty()) {
            return;
        }

        propertyCollection = new LinkedHashMap<String, DigitalTwinProperty>(propertyDefinitions.size());

        propertyBindingDocumentMap.forEach((propertyName, bindingDocument) -> {
            AspectModelManager modelManager = AspectModelManager.getInstance();
            String aspectId = bindingDocument.getAspectId();
            AspectModel aspectModel = modelManager.getEntity(aspectId);

            AspectModel targetAspectModel = BeanUtil.copyProperties(aspectModel, AspectModel.class);

            if (null == targetAspectModel) {
                LOG.warn("当前孪生体[{}]绑定的数字模型[{}]不存在", getName(), aspectId);

                return;
            }

            //TODO: why do this? think about it please.
            targetAspectModel.initialize();

            DigitalTwinProperty prop = new DigitalTwinProperty(getName(), propertyDefinitions.get(propertyName), bindingDocument, targetAspectModel);

            propertyCollection.put(propertyName, prop);
        });


       /* for (PropertyDocument propertyDefinition : propertyDefinitions.values()) {
            String propName = propertyDefinition.getName();

            //TODO: init the aspect model
            AspectModel aspectModel;
            PropertyBindingDocument bindingDocument = getPropertyBindingDocumentMap().get(propName);

            String aspectId = bindingDocument.getAspectId();
            AspectModelManager aspectModelManager = AspectModelManager.getInstance();
            AspectModel aspect = aspectModelManager.getEntity(aspectId);

            aspectModel = ObjectUtil.clone(aspect);
            BeanUtil.copyProperties(aspect, aspectModel);

            if (null == aspectModel) {
                LOG.warn("当前孪生体[{}]绑定的数字模型[{}]不存在", getName(), aspectId);

                continue;
            }

            DigitalTwinProperty prop = new DigitalTwinProperty(getName(), propertyDefinition, bindingDocument, aspectModel);

            if (isInnerProperty(propName)) {
                TimeValue tv = null;
                switch (propName) {
                    case "name":
                        tv = new TimeValue(null, new BasicString(getName()));
                        break;
                    case "displayName":
                        tv = new TimeValue(null, new BasicString(getDisplayName()));
                        break;
                    case "description":
                        tv = new TimeValue(null, new BasicString(getDescription()));
                        break;
                    case "baseTemplate":
                        tv = new TimeValue(null, new BasicString(getTemplateName()));
                        break;
                    default:
                        continue;
                }

                //TODO:
//                prop.setTimeValue(tv);
//                innerConstantValues.put(propName, tv);
            }

            propertyCollection.put(propertyDefinition.getName(), prop);
        }*/
    }

    public TwinningDefinition getTwinningDocument() {
        return twinningDocument;
    }

    public void setTwinningDocument(TwinningDefinition twinningDocument) {
        this.twinningDocument = twinningDocument;
    }

    @KLServiceDefinition(name = "getParent", description = "获取父节点")
    @KLServiceResult(name = "result", description = "template", dataType = "STRING")
    public String getParent() throws Exception {
        return getTemplateName();
    }

    @KLServiceDefinition(name = "getIntPropertyValue", description = "设置数字模型参数")
    @KLServiceResult(name = "result", description = "template", dataType = "INT")
    public Integer getIntPropertyValue(@KLServiceParameter(name = "aspect", description = "属性名称", dataType = "STRING", extraInfos = {"isRequired:true"}) String aspect,
                                       @KLServiceParameter(name = "prop", description = "Property name", dataType = "STRING", extraInfos = {"isRequired:true"}) String prop) throws Exception {
        return ((BasicInteger) getPropertyValue(aspect, prop)).getValue();
    }

    @KLServiceDefinition(name = "getDouPropertyValue", description = "设置数字模型参数")
    @KLServiceResult(name = "result", description = "template", dataType = "DOUBLE")
    public Double getDouPropertyValue(@KLServiceParameter(name = "aspect", description = "属性名称", dataType = "STRING", extraInfos = {"isRequired:true"}) String aspect,
                                      @KLServiceParameter(name = "prop", description = "Property name", dataType = "STRING", extraInfos = {"isRequired:true"}) String prop) throws Exception {
        return ((BasicDouble) getPropertyValue(aspect, prop)).getValue();
    }

    @KLServiceDefinition(name = "getFloPropertyValue", description = "设置数字模型参数")
    @KLServiceResult(name = "result", description = "template", dataType = "FLOAT")
    public Float getFloPropertyValue(@KLServiceParameter(name = "aspect", description = "属性名称", dataType = "STRING", extraInfos = {"isRequired:true"}) String aspect,
                                     @KLServiceParameter(name = "prop", description = "Property name", dataType = "STRING", extraInfos = {"isRequired:true"}) String prop) throws Exception {
        return ((BasicFloat) getPropertyValue(aspect, prop)).getValue();
    }
}
