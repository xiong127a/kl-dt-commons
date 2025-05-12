package com.zb.kl.kldtskeleton.skeleton.agent;

import com.zb.kl.kldtcommons.entity.dto.aitools.MagicAgentToolEnhancedResult;
import com.zb.kl.kldtmetadata.a2a.domain.entity.AgentCapabilities;
import com.zb.kl.kldtmetadata.a2a.domain.entity.AgentCard;
import com.zb.kl.kldtmetadata.a2a.domain.entity.AgentSkill;
import com.zb.kl.kldtmetadata.metadata.annotations.*;
import com.zb.kl.kldtskeleton.aitools.utils.MagicAgentToolUtils;
import lombok.AccessLevel;
import lombok.experimental.Accessors;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.json.JSONObject;
import java.util.Collections;
import java.util.List;

/**
 * @date 2025/4/28 16:26
 * @author chenghuikang
 * @version 1.0
 * @description
 **/
@Slf4j
@Accessors(chain = true)
@FieldDefaults(level = AccessLevel.PRIVATE)
@KLDigitalTwin(code = "MagicAgent", name = "MagicAgent", description = "MagicAgent智能体")
public class MagicAgent extends ToolAgent{
    static final String NAME = "MagicAgent";
    static final String DESCRIPTION = """
                  将本地电脑上录制的鼠标和键盘的操作进行回放执行,可传递参数,将录制的点击事件、输入内容修改后作为参数传入,通过计算机视觉将修改的参数执行,
                  如录制时输入的内容为aaa,参数传递的是bbb，则回放执行时会输入bbb
             """;

    @KLServiceDefinition(code = "agentCard", name = "获取智能体信息", description = "获取智能体信息")
    @KLServiceResult(code = "result", name = "智能体描述信息", description = "智能体描述信息", dataType = "JSON")
    public AgentCard agentCard() {
        AgentCapabilities capabilities = new AgentCapabilities();
        AgentSkill skill = AgentSkill.builder()
                .id(NAME)
                .name(NAME)
                .description(DESCRIPTION)
                .tags(List.of("操作回放", "将用户录制步骤回放"))
                .examples(Collections.singletonList("将文件a作为附件发送邮件"))
                .inputModes(Collections.singletonList("text"))
                .outputModes(Collections.singletonList("text"))
                .build();
        AgentCard agentCard = new AgentCard();
        agentCard.setName(NAME);
        agentCard.setDescription(DESCRIPTION);
        //agentCard.setUrl("http://127.0.0.1:port");
        agentCard.setVersion("1.0.0");
        agentCard.setCapabilities(capabilities);
        agentCard.setSkills(Collections.singletonList(skill));
        return agentCard;
    }

    /**
     * magic agent执行
     * @param parms
     * @return
     * @throws Exception
     */
    @KLServiceDefinition(code = "execute", name = "执行智能体", description = "执行智能体")
    @KLServiceResult(code = "result", name = "执行结果:true or false", description = "true", dataType = "BOOLEAN")
    public MagicAgentToolEnhancedResult execute(
            @KLServiceParameter(code = "parms", name = "执行参数", description = "如:{\"toolId\":\"12\",\"par\":\"click\",\"val\":\"kl-dt-models\",\"dsc\":\"点击事件\"}", dataType = "JSON", extraInfos = {"isRequired: true"}) final JSONObject parms
    ) throws Exception {
        Boolean result = MagicAgentToolUtils.invokeMagicAgentToolEnhanced(parms);
        MagicAgentToolEnhancedResult toolResult = new MagicAgentToolEnhancedResult();
        toolResult.setOutput(result);
        return toolResult;
    }

}
