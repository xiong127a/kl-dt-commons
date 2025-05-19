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
     * {"terminate":{"type":"function","function":{"name":"terminate工具","description":"End the current interaction when the task is complete or when you need additional information from the user. Use this tool to signal that you've finished addressing the user's request or need clarification before proceeding further.","parameters":{"properties":{"status":{"type":"string","description":"状态：成功-success"}},"required":["status"]}}},"browserUse":{"type":"function","function":{"name":"browserUse工具","description":"Open, browse, and use web browsers.If you open a local HTML file, you must provide the absolute path to the file","parameters":{"properties":{"baseUrl":{"type":"string","description":"大模型地址,如:http://192.168.20.67:3000/v1"},"model":{"type":"string","description":"模型名称,如：deepseek-r1-distill-qwen"},"task":{"type":"string","description":"去12306官网，帮我订一张今天北京到天津的车票"},"browserUseUrl":{"type":"string","description":"如:http://localhost:5001/browserUse"},"browserUseMethod":{"type":"string","description":"执行-run;停止-stop"},"apiKey":{"type":"string","description":"大模型密钥,如:sk-f11Yuhk0kymwzVBy15Ba991b77A343B684744c4d775e0d95"}},"required":["browserUseUrl","browserUseMethod","baseUrl","model","task"]}}}}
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

                aiToolsModel.initializeEntity();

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