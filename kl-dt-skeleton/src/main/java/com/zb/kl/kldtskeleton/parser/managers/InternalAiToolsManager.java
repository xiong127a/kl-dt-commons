package com.zb.kl.kldtskeleton.parser.managers;

import com.zb.kl.kldtmetadata.metadata.AiToolsDefinition;
import com.zb.kl.kldtmetadata.metadata.annotations.KLAiTools;
import com.zb.kl.kldtskeleton.parser.InternalAiToolsParser;
import lombok.extern.slf4j.Slf4j;

import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Component;

import java.util.List;

@Slf4j
@Component
public class InternalAiToolsManager extends InternalModelManager<String, AiToolsDefinition> {

    private static InternalAiToolsManager singleton;
    private final InternalAiToolsParser internalAiToolsParser;


    public InternalAiToolsManager(InternalAiToolsParser internalAiToolsParser) {
        this.internalAiToolsParser = internalAiToolsParser;
    }

    public static InternalAiToolsManager getInstance() {
        return getInstance(new InternalAiToolsParser());
    }

    public static synchronized InternalAiToolsManager getInstance(InternalAiToolsParser internalAiToolsParser) {
        if (singleton == null) {
            singleton = new InternalAiToolsManager(internalAiToolsParser);
            singleton.init();
        }
        return singleton;
    }

    @PostConstruct
    public void init() {
        List<AiToolsDefinition> internalShapes = internalAiToolsParser.createInternalShapes(KLAiTools.class);
        for (AiToolsDefinition def : internalShapes) {
            this.put(def.getCode(), def);
        }
    }

}
