package com.zb.kl.kldtmetadata.a2a.domain.message;

import com.zb.kl.kldtmetadata.a2a.util.Uuid;
import lombok.Data;
import lombok.ToString;

import javax.validation.constraints.NotBlank;

/**
 * 
 */
@ToString(callSuper = true)
@Data
public class JsonRpcMessage {
    protected final String jsonrpc = "2.0";
    /**
     * message id
     */
    @NotBlank
    protected String id;

    public JsonRpcMessage() {
        this.id = Uuid.uuid4hex();
    }
}
