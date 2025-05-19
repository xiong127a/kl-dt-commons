package com.zb.kl.kldtmetadata.a2a.domain.error;

/**
 * 
 */
public class TaskNotFoundError extends JsonRpcError {
    public TaskNotFoundError() {
        this.setCode(-32001);
        this.setMessage("Task not found");
    }
}
