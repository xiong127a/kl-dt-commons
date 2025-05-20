package com.zb.kl.kldtskeleton.handlers;


import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.common.collect.Maps;
import com.zb.kl.kldtmetadata.metadata.ServiceDefinition;
import com.zb.kl.kldtmetadata.metadata.ServiceImplementationDefinition;
import com.zb.kl.kldtmetadata.types.DataSet;
import com.zb.kl.kldtmetadata.types.collections.KVCollection;
import com.zb.kl.kldtskeleton.entity.AssociationEntity;
import com.zb.kl.kldtskeleton.service.IServiceProvider;
import com.zb.kl.kldtskeleton.skeleton.DigitalTwin;
//import com.zb.kl.kldtskeleton.utils.JsLogger;
import com.zb.kl.kldtskeleton.utils.LoggerUtils;
import org.mozilla.javascript.Context;
import org.mozilla.javascript.Scriptable;
import org.mozilla.javascript.ScriptableObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Map;

/**
 *  抽象服务处理器
 *
 * @author demo2
 * @since 2019-08-15
 */
public abstract class AbstractServiceHandler implements IServiceHandler {
    private static final Logger LOG = LoggerFactory.getLogger(AbstractServiceHandler.class);
    private static final Logger SCRIPT_LOG = LoggerUtils.getScriptLogger(AbstractServiceHandler.class).getNativeLogger();

    private ServiceDefinition serviceDef;

    private ServiceImplementationDefinition serviceImpl;

    private static final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * 初始化服务服务处理器
     */
    protected abstract void initializeHandler();

    @Override
    public void initialize() throws Exception {

        if (null == serviceDef) {
            throw new NullPointerException("Handler " + serviceImpl.getName()
                    + " requires a serviceDefinition.");
        }

        initializeHandler();
    }

    @Override
    public final Object processService(IServiceProvider serviceProvider, KVCollection params) throws Exception {
        if (params == null) {
            params = new KVCollection();
        }

        try {
            LOG.info("ServiceProvider:[{}], params[{}]", serviceProvider, params);
            return internalProcessService(serviceProvider, params);
        } catch (Exception e) {
            SCRIPT_LOG.error("ServiceProvider:[{}], params[{}], e[{}]", serviceProvider, params, e.getMessage());
            LOG.warn("ServiceProvider:[{}], params[{}], e[{}]", serviceProvider, params, e);

            throw e;
        }
    }

    /**
     * 内部执行服务
     *
     * @param serviceProvider
     * @param params
     * @return
     * @throws Exception
     */
    protected abstract Object internalProcessService(IServiceProvider serviceProvider, KVCollection params) throws Exception;

    @Override
    public void setServiceImplementation(final ServiceImplementationDefinition serviceImpl) {
        this.serviceImpl = serviceImpl;
    }

    protected ServiceDefinition getServiceDefinition() {
        return serviceDef;
    }

    @Override
    public void setServiceDefinition(final ServiceDefinition serviceDef) {
        this.serviceDef = serviceDef;
    }

    protected ServiceImplementationDefinition getServiceImpl() {
        return serviceImpl;
    }

    public void setServiceName(String serviceCode) {
    }

    public void setProviderClazz(Class providerClazz) {
    }

    /**
     * Add AssociationEntities property to scope.
     * @param twinCode
     * @param scope
     * @throws Exception
     */
    public static void addAssociationEntities(String twinCode, Scriptable scope) throws Exception {
        DataSet dataSet = DigitalTwin.getRelationEntityCode(twinCode, null, null, null, null, null);

        Map<String, Object> associationMap = Maps.newHashMap();
        for (KVCollection kvCollection : dataSet.getData()) {
            Object relationEntitiesObj = kvCollection.get("relationEntities").getValue();

            AssociationEntity association = AssociationEntity.builder()
                    .relationCode(kvCollection.getStringValue("relationCode"))
                    .twinCode(kvCollection.getStringValue("twinCode"))
                    .entityCode(kvCollection.getStringValue("entityCode"))
                    .relationTwinCode(kvCollection.getStringValue("relationTwinCode"))
                    .relationName(kvCollection.getStringValue("relationName"))
                    .build();
            if (null != relationEntitiesObj) {
                List<AssociationEntity.RelatedEntity> relatedEntities = objectMapper.convertValue(relationEntitiesObj, new TypeReference<>() {
                });

                association.setRelatedEntities(relatedEntities);
            }

            associationMap.put(association.getRelationCode(), association);
        }

        if (null != scope) {
            ScriptableObject.putProperty(scope, "AssociationEntities", Context.javaToJS(associationMap, scope));
        }
    }
}
