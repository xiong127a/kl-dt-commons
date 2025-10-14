package com.zb.kl.kldtskeleton.entity;

import com.zb.kl.kldtskeleton.llm.Message;
import com.zb.kl.kldtskeleton.llm.tool.QASingle;
import com.zb.kl.kldtskeleton.skeleton.agent.AIAgent;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;
import org.json.JSONObject;
import reactor.core.publisher.Sinks;

import java.util.List;

/**
 * @date 2025/8/12 15:48
 * @author chenghuikang
 * @version 1.0
 * @description
 **/

@Accessors(chain = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Data
public class ReActEntity {
    private String task;
    private JSONObject settingInfo;
    private Sinks.Many<String> eventSink;
    private String userId;
    private Boolean withPlan;
    private String sessionId;
    private Integer historicalQuantity;
    private String agentEntityCode;

    QASingle qaSingle;
    List<QASingle> historyMemory;
    Message userPromptMessage;
    AIAgent aiAgent;
}
