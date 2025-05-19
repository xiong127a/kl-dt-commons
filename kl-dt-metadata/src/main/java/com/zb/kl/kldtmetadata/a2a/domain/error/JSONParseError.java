package com.zb.kl.kldtmetadata.a2a.domain.error;

/**
 * 
 */
public class JSONParseError extends JsonRpcError {
    public JSONParseError() {
        this.setCode(-32700);
        this.setMessage("Invalid JSON payload");
    }
}
