package com.zb.kl.kldtmetadata.a2a.domain.error;

/**
 * 
 */
public class TaskNotCancelableError extends JsonRpcError {
    public TaskNotCancelableError() {
        this.setCode(-32002);
        this.setMessage("Task cannot be canceled");
    }
}
