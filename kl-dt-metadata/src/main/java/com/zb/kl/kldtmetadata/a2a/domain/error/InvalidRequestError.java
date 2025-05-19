package com.zb.kl.kldtmetadata.a2a.domain.error;

/**
 * 
 */
public class InvalidRequestError extends JsonRpcError {
    public InvalidRequestError() {
        this.setCode(-32600);
        this.setMessage("Request payload validation error");
    }

    public InvalidRequestError(String message) {
        this.setCode(-32600);
        this.setMessage("Request payload validation error: " + message);
    }
}
