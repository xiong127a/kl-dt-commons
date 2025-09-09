package com.zb.kl.kldtmetadata.a2a.domain.message;

import com.zb.kl.kldtmetadata.a2a.domain.entity.AgentCard;
import com.zb.kl.kldtmetadata.a2a.domain.error.TaskNotFoundError;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

/**
 * 
 */
@ToString(callSuper = true)
@EqualsAndHashCode(callSuper = true)
@Data
public class GetAgentCardResponse extends JsonRpcResponse<AgentCard> {
    public GetAgentCardResponse() {
    }

    public GetAgentCardResponse(String id, TaskNotFoundError taskNotFoundError) {
        this.setId(id);
        this.setError(taskNotFoundError);
    }

    public GetAgentCardResponse(String id, AgentCard agentCard) {
        this.setId(id);
        this.setResult(agentCard);
    }
}
