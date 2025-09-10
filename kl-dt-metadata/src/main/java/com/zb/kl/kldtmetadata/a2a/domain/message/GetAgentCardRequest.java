package com.zb.kl.kldtmetadata.a2a.domain.message;

import com.zb.kl.kldtmetadata.a2a.domain.Method;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

/**
 * 
 */
@ToString(callSuper = true)
@EqualsAndHashCode(callSuper = true)
@Data
public class GetAgentCardRequest<T> extends JsonRpcRequest<T> {
    public GetAgentCardRequest() {
        this.setMethod(Method.AGENT_CARD_GET);
    }

    public GetAgentCardRequest(T params) {
        this();
        this.setParams(params);
    }
}
