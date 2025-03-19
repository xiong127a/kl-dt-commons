package com.zb.kl.kldtskeleton.managers;

import com.zb.kl.kldtmetadata.metadata.AiToolsDefinition;
import com.zb.kl.kldtmetadata.metadata.annotations.KLAiTools;
import com.zb.kl.kldtmetadata.types.ModelType;
import com.zb.kl.kldtskeleton.parser.InternalAiToolsParser;
import com.zb.kl.kldtskeleton.skeleton.AiToolsModel;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

/**
 * AI工具管理类
 */
public final class AiToolsManager extends BaseManager<AiToolsModel, AiToolsDefinition> {

    private static final Logger LOG = LoggerFactory.getLogger(AiToolsManager.class);

    private AiToolsManager() {

        entityType = ModelType.Resource;

        lookupAndInitAllBuiltinResources();
    }

    public static AiToolsManager getInstance() {

        return Singleton.INSTANCE.getInstance();
    }

    @Override
    protected AiToolsModel checkExists(String resourceCode) throws Exception {
        return getEntity(resourceCode);
    }

    @Override
    public AiToolsModel fromDocument(AiToolsDefinition definition) throws Exception {

        if (null == definition) {

            throw new Exception("Invalid document for create ResourceModel. document can't be null.");
        }

        return AiToolsModel.fromDocument(definition);
    }

    private void lookupAndInitAllBuiltinResources() {

        List<AiToolsDefinition> builtinResourceDefs = InternalAiToolsParser.getInstance().createInternalShapes(KLAiTools.class);
        if (null == builtinResourceDefs || builtinResourceDefs.isEmpty()) {

            LOG.warn("None built-in resource loaded.");
            return;
        }

        for (AiToolsDefinition resourceDef : builtinResourceDefs) {

            try {
                AiToolsModel resource = fromDocument(resourceDef);
                //resource.initializeEntity();

                createEntity(resource);
            } catch (Exception e) {

                LOG.error("Built-in aiTools[" + resourceDef.getName() + "] init failed.", e);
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
