package com.zb.kl.kldtmetadata.a2a.domain.error;

/**
 * 
 */
public class MethodNotFoundError extends JsonRpcError {
    public MethodNotFoundError() {
        this.setCode(-32601);
        this.setMessage("Method not found");
    }
}
