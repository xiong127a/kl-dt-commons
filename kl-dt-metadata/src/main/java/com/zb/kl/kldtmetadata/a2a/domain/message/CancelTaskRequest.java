package com.zb.kl.kldtmetadata.a2a.domain.message;

import com.zb.kl.kldtmetadata.a2a.domain.Method;
import com.zb.kl.kldtmetadata.a2a.domain.entity.TaskIdParams;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

/**
 * 
 */
@ToString(callSuper = true)
@EqualsAndHashCode(callSuper = true)
@Data
public class CancelTaskRequest extends JsonRpcRequest<TaskIdParams> {
    public CancelTaskRequest() {
        this.setMethod(Method.TASKS_CANCEL);
    }

    public CancelTaskRequest(TaskIdParams params) {
        this();
        this.setParams(params);
    }
}
