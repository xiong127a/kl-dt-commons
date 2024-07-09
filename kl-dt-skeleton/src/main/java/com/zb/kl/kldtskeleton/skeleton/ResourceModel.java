package com.zb.kl.kldtskeleton.skeleton;

import com.zb.kl.kldtmetadata.metadata.FieldDefinition;
import com.zb.kl.kldtmetadata.metadata.ResourceDefinition;
import com.zb.kl.kldtmetadata.metadata.ServiceDefinition;
import com.zb.kl.kldtmetadata.metadata.ServiceImplementationDefinition;
import com.zb.kl.kldtmetadata.types.DataSet;
import com.zb.kl.kldtmetadata.types.ModelType;
import com.zb.kl.kldtmetadata.types.basictypes.IBasicType;
import com.zb.kl.kldtmetadata.types.collections.KVCollection;
import com.zb.kl.kldtskeleton.handlers.IServiceHandler;
import com.zb.kl.kldtskeleton.service.IServiceProvider;
import com.zb.kl.kldtcommons.common.exceptions.StatusCode;
import com.zb.kl.kldtcommons.common.exceptions.StatusCodeException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class ResourceModel extends BaseSkeleton implements IServiceProvider {

    private static final Logger LOG = LoggerFactory.getLogger(ResourceModel.class);

    private ResourceDefinition definition;
    private Map<String, ServiceDefinition> serviceDefinitionMap;
    private Map<String, ServiceImplementationDefinition> serviceImplementationDefinitionMap;

    /*Handler collection*/
    private Map<String, IServiceHandler> serviceHandlerCollection;

    private boolean handlerInitialized = false;

    public static ResourceModel fromDocument(final ResourceDefinition define) throws Exception {

        if (null == define) {

            return null;
        }

        Class<? extends ResourceModel> clazz = getSkeletonClass(define);
        if (null == clazz) {

            throw new StatusCodeException(StatusCode.E_BAD_REQUEST, "Cannot create ResourceModel due to skeleton [" + define.getSkeleton() + "] load failed.");
        }

        ResourceModel model = clazz.newInstance();
        model.setId(define.getCode());
        model.setCode(define.getCode());
        model.setDescription(define.getDescription());
        model.setServiceDefinitionsMap(define.getServices());
        model.setServiceImplementationDefinitionMap(define.getServiceImplementations());
        model.setDefintion(define);

        return model;
    }

    private static Class<? extends ResourceModel> getSkeletonClass(ResourceDefinition document) throws ClassNotFoundException {

        if (null == document || null == document.getSkeleton()) {
            return null;
        }

        ClassLoader classLoader = document.getClassLoader();
        if (null == classLoader) {

            classLoader = ResourceModel.class.getClassLoader();
        }

        return Class.forName(document.getSkeleton(), true, classLoader).asSubclass(ResourceModel.class);
    }

    @Override
    public void initializeEntity() {

        if (!handlerInitialized) {

            initializeHandlers();
            handlerInitialized = true;
        }
    }

    public void setDefintion(ResourceDefinition define) {

        this.definition = define;
    }

    @Override
    public void cleanupEntity() {

        serviceDefinitionMap.clear();
        serviceImplementationDefinitionMap.clear();
        if (null != serviceHandlerCollection) {

            serviceHandlerCollection.clear();
        }

        serviceDefinitionMap = null;
        serviceImplementationDefinitionMap = null;
        serviceHandlerCollection = null;
    }

    @Override
    public ModelType getModelType() {

        return ModelType.Resource;
    }

    @Override
    public DataSet executeService(String serviceCode, KVCollection params) throws Exception {

        ServiceDefinition serviceDefinition = getServiceDefinition(serviceCode);

        if (null == serviceDefinition) {
            throw new StatusCodeException(StatusCode.E_NOT_IMPLEMENTED,
                    "ResourceModel [" + getCode() + "] does not implement service[" + serviceCode + "]");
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

        if (handler == null) {

            throw new StatusCodeException(StatusCode.E_NOT_IMPLEMENTED, "No service handler defined for service["
                    + serviceCode + "] on Resource[" + getCode() + "]");
        }

        return handler.processService(this, params);
    }

    @Override
    public ServiceDefinition getServiceDefinition(String name) {

        return serviceDefinitionMap.get(name);
    }

    private void initializeHandlers() {
        try {
            Class<? extends ResourceModel> clazz = getSkeletonClass(definition);

            if (null != serviceHandlerCollection) {
                LOG.warn("ResourceModel[{}] [{}] service handler already initialized.", getCode(), serviceHandlerCollection.size());
            } else {
                serviceHandlerCollection = initializeHandlers(this, clazz, serviceImplementationDefinitionMap);
            }

        } catch (Exception ex) {
            LOG.error("DigitalTwin [{}] initialize failed.", getCode());

            throw new RuntimeException(ex);
        }
    }

    private void setServiceDefinitionsMap(List<ServiceDefinition> serviceDefinitions) {

        if (null == serviceDefinitions || serviceDefinitions.isEmpty()) {
            serviceDefinitionMap = null;
            return;
        }

        serviceDefinitionMap = serviceDefinitions.stream().collect(Collectors.toMap(ServiceDefinition::getCode, p -> p));
    }

    private void setServiceImplementationDefinitionMap(List<ServiceImplementationDefinition> serviceImplementationDefinitions) {

        if (null == serviceImplementationDefinitions || serviceImplementationDefinitions.isEmpty()) {
            serviceImplementationDefinitionMap = null;
            return;
        }

        serviceImplementationDefinitionMap = serviceImplementationDefinitions.stream().collect(Collectors.toMap(ServiceImplementationDefinition::getCode, p -> p));
    }


}
