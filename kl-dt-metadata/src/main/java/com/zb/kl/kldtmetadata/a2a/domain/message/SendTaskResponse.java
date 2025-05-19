package com.zb.kl.kldtmetadata.a2a.domain.message;

import com.zb.kl.kldtmetadata.a2a.domain.entity.Task;
import com.zb.kl.kldtmetadata.a2a.domain.error.JsonRpcError;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

/**
 * 
 */
@ToString(callSuper = true)
@EqualsAndHashCode(callSuper = true)
@Data
public class SendTaskResponse extends JsonRpcResponse<Task> {

    public SendTaskResponse() {
    }

    public SendTaskResponse(Task task) {
        this.setResult(task);
    }

    public SendTaskResponse(String id, JsonRpcError error) {
        this.setId(id);
        this.setError(error);
    }

    public SendTaskResponse(String id, JsonRpcError error, Task task) {
        this.setId(id);
        this.setError(error);
        this.setResult(task);
    }

}
