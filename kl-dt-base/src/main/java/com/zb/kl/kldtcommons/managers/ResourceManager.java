package com.zb.kl.kldtcommons.managers;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.zb.kl.kldtcommons.metadata.annotations.KLResources;
import com.zb.kl.kldtcommons.metadata.ResourceDefinition;
import com.zb.kl.kldtcommons.parser.InternalResourceParser;
import com.zb.kl.kldtcommons.skeleton.ResourceModel;
import com.zb.kl.kldtcommons.types.ModelType;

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

    private enum Singleton {

        INSTANCE;

        private ResourceManager singleton = new ResourceManager();

        public ResourceManager getInstance() {

            return singleton;
        }
    }

    public static ResourceManager getInstance() {

        return Singleton.INSTANCE.getInstance();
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

    @Override
    public ResourceModel getEntity(ResourceModel baseSkeleton) {
        return getEntityCollection().get(baseSkeleton.getCode());
    }
}
