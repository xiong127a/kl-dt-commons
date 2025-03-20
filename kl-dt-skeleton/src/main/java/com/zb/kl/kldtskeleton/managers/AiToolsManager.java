package com.zb.kl.kldtskeleton.managers;

import com.zb.kl.kldtmetadata.metadata.AiToolsDefinition;
import com.zb.kl.kldtmetadata.metadata.annotations.KLAiTools;
import com.zb.kl.kldtmetadata.types.ModelType;
import com.zb.kl.kldtskeleton.parser.InternalAiToolsParser;
import com.zb.kl.kldtskeleton.skeleton.AiToolsModel;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * AI工具管理类
 */
public final class AiToolsManager extends BaseManager<AiToolsModel, AiToolsDefinition> {

    private static final Logger LOG = LoggerFactory.getLogger(AiToolsManager.class);

    /**
     * 用于存储解析后的@KLAiToolDefinition注解信息,生成调用大模型的tools内容
     *
     */
    public static final Map<String, Map<String, Object>> aiToolDefinitions = new HashMap<>();

    private AiToolsManager() {

        entityType = ModelType.AiTools;

        lookupAndInitAllBuiltinAiTools();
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

    private void lookupAndInitAllBuiltinAiTools() {

        List<AiToolsDefinition> builtinAiToolsDefs = InternalAiToolsParser.getInstance().createInternalShapes(KLAiTools.class);
        if (null == builtinAiToolsDefs || builtinAiToolsDefs.isEmpty()) {

            LOG.warn("None built-in aiTool loaded.");
            return;
        }

        for (AiToolsDefinition aiTolsDef : builtinAiToolsDefs) {

            try {
                AiToolsModel aiToolsModel = fromDocument(aiTolsDef);

                createEntity(aiToolsModel);
            } catch (Exception e) {

                LOG.error("Built-in aiTools[" + aiTolsDef.getName() + "] init failed.", e);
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