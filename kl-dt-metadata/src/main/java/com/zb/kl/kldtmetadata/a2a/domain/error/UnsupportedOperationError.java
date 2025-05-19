package com.zb.kl.kldtmetadata.a2a.domain.error;

/**
 * 
 */
public class UnsupportedOperationError extends JsonRpcError {
    public UnsupportedOperationError() {
        this.setCode(-32004);
        this.setMessage("This operation is not supported");
    }
}
