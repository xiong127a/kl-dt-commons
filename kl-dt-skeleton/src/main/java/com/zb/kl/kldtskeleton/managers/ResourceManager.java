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
 *
 *
 * @author wangxy
 * @since 2024-04-24
 */
public final class ResourceManager extends BaseManager<ResourceModel, ResourceDefinition> {

    private static final Logger LOG = LoggerFactory.getLogger(ResourceManager.class);

    private ResourceManager() {

        entityType = ModelType.Resource;

        lookupAndInitAllBuiltinResources();
    }

    public static ResourceManager getInstance() {

        return Singleton.INSTANCE.getInstance();
    }

    @Override
    protected ResourceModel checkExists(ResourceModel baseSkeleton) throws Exception {
        return getEntity(baseSkeleton.getCode());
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

        private final ResourceManager singleton = new ResourceManager();

        public ResourceManager getInstance() {

            return singleton;
        }
    }
}
