package com.zb.kl.kldtskeleton.managers;

import com.zb.kl.kldtmetadata.metadata.ResourceDefinition;
import com.zb.kl.kldtmetadata.metadata.annotations.KLResources;
import com.zb.kl.kldtmetadata.types.ModelType;
import com.zb.kl.kldtskeleton.parser.InternalResourceParser;
import com.zb.kl.kldtskeleton.skeleton.ResourceModel;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

/**
 * AI工具管理类
 */
public final class AiToolsManager extends BaseManager<ResourceModel, ResourceDefinition> {

    private static final Logger LOG = LoggerFactory.getLogger(AiToolsManager.class);

    private AiToolsManager() {

        entityType = ModelType.Resource;

        lookupAndInitAllBuiltinResources();
    }

    public static AiToolsManager getInstance() {

        return Singleton.INSTANCE.getInstance();
    }

    @Override
    protected ResourceModel checkExists(String resourceCode) throws Exception {
        return getEntity(resourceCode);
    }

    @Override
    public ResourceModel fromDocument(ResourceDefinition definition) throws Exception {

        if (null == definition) {

            throw new Exception("Invalid document for create ResourceModel. document can't be null.");
        }

        return ResourceModel.fromDocument(definition);
    }

    private void lookupAndInitAllBuiltinResources() {

        List<ResourceDefinition> builtinResourceDefs = InternalResourceParser.getInstance().createInternalShapes(KLResources.class);
        if (null == builtinResourceDefs || builtinResourceDefs.isEmpty()) {

            LOG.warn("None built-in resource loaded.");
            return;
        }

        for (ResourceDefinition resourceDef : builtinResourceDefs) {

            try {
                ResourceModel resource = fromDocument(resourceDef);
                //resource.initializeEntity();

                createEntity(resource);
            } catch (Exception e) {

                LOG.error("Built-in resource[" + resourceDef.getName() + "] init failed.", e);
            }
        }
    }

    private enum Singleton {

        INSTANCE;

        private final AiToolsManager singleton = new AiToolsManager();

        public AiToolsManager getInstance() {

            return singleton;
        }
    }
}
