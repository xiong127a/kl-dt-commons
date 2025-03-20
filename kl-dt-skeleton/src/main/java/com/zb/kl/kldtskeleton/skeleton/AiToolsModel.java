package com.zb.kl.kldtskeleton.skeleton;

import com.zb.kl.kldtcommons.common.exceptions.StatusCode;
import com.zb.kl.kldtcommons.common.exceptions.StatusCodeException;
import com.zb.kl.kldtmetadata.metadata.AiToolsDefinition;
import com.zb.kl.kldtmetadata.metadata.FieldDefinition;
import com.zb.kl.kldtmetadata.metadata.ServiceDefinition;
import com.zb.kl.kldtmetadata.metadata.ServiceImplementationDefinition;
import com.zb.kl.kldtmetadata.metadata.annotations.KLAspectModel;
import com.zb.kl.kldtmetadata.types.AspectType;
import com.zb.kl.kldtmetadata.types.ModelType;
import com.zb.kl.kldtmetadata.types.basictypes.IBasicType;
import com.zb.kl.kldtmetadata.types.collections.KVCollection;
import com.zb.kl.kldtskeleton.handlers.IServiceHandler;
import com.zb.kl.kldtskeleton.service.IServiceProvider;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * AI工具类
 */
@Slf4j
@Getter
@Setter(AccessLevel.PACKAGE)
@Accessors(chain = true)
@KLAspectModel(name = "aiTools", category = AspectType.AI)
public class AiToolsModel extends BaseSkeleton implements IServiceProvider {

    private static final Logger LOG = LoggerFactory.getLogger(AiToolsModel.class);

    private AiToolsDefinition definition;
    private Map<String, ServiceDefinition> serviceDefinitionMap;
    private Map<String, ServiceImplementationDefinition> serviceImplementationDefinitionMap;

    /*Handler collection*/
    private Map<String, IServiceHandler> serviceHandlerCollection;

    private boolean handlerInitialized = false;

    public static AiToolsModel fromDocument(final AiToolsDefinition define) throws Exception {

        if (null == define) {

            return null;
        }

        Class<? extends AiToolsModel> clazz = getSkeletonClass(define);
        if (null == clazz) {

            throw new StatusCodeException(StatusCode.E_BAD_REQUEST, "Cannot create AiToolsModel due to skeleton [" + define.getSkeleton() + "] load failed.");
        }

        AiToolsModel model = clazz.newInstance();
        model.setId(define.getCode());
        model.setCode(define.getCode());
        model.setDescription(define.getDescription());
        model.setServiceDefinitionsMap(define.getServices());
        model.setServiceImplementationDefinitionMap(define.getServiceImplementations());
        model.setDefintion(define);

        return model;
    }

    private static Class<? extends AiToolsModel> getSkeletonClass(AiToolsDefinition document) throws ClassNotFoundException {

        if (null == document || null == document.getSkeleton()) {
            return null;
        }

        ClassLoader classLoader = document.getClassLoader();
        if (null == classLoader) {

            classLoader = AiToolsModel.class.getClassLoader();
        }

        return Class.forName(document.getSkeleton(), true, classLoader).asSubclass(AiToolsModel.class);
    }

    @Override
    public void initializeEntity() {

        if (!handlerInitialized) {

            initializeHandlers();
            handlerInitialized = true;
        }
    }

    private void initializeHandlers() {
        try {
            Class<? extends AiToolsModel> clazz = getSkeletonClass(definition);

            if (null != serviceHandlerCollection) {
                LOG.warn("AiToolsModel[{}] [{}] service handler already initialized.", getCode(), serviceHandlerCollection.size());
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

    public void setDefintion(AiToolsDefinition define) {
        this.definition = define;
    }

    @Override
    public Object executeService(String serviceCode, KVCollection params) throws Exception {
        ServiceDefinition serviceDefinition = getServiceDefinition(serviceCode);

        if (null == serviceDefinition) {
            throw new StatusCodeException(StatusCode.E_NOT_IMPLEMENTED,
                    "AiToosModel [" + getCode() + "] does not implement service[" + serviceCode + "]");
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
                    + serviceCode + "] on aiTools[" + getCode() + "]");
        }

        return handler.processService(this, params);
    }

    @Override
    public ServiceDefinition getServiceDefinition(String name) {
        return serviceDefinitionMap.get(name);
    }

    @Override
    public void cleanupEntity() throws Exception {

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
        return ModelType.AiTools;
    }

    private void setServiceImplementationDefinitionMap(List<ServiceImplementationDefinition> serviceImplementationDefinitions) {

        if (null == serviceImplementationDefinitions || serviceImplementationDefinitions.isEmpty()) {
            serviceImplementationDefinitionMap = null;
            return;
        }

        serviceImplementationDefinitionMap = serviceImplementationDefinitions.stream().collect(Collectors.toMap(ServiceImplementationDefinition::getCode, p -> p));
    }
}
