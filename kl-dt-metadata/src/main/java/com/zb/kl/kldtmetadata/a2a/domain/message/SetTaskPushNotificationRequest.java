package com.zb.kl.kldtmetadata.a2a.domain.message;

import com.zb.kl.kldtmetadata.a2a.domain.Method;
import com.zb.kl.kldtmetadata.a2a.domain.entity.TaskPushNotificationConfig;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

/**
 * 
 */
@ToString(callSuper = true)
@EqualsAndHashCode(callSuper = true)
@Data
public class SetTaskPushNotificationRequest extends JsonRpcRequest<TaskPushNotificationConfig> {
    public SetTaskPushNotificationRequest() {
        this.setMethod(Method.TASKS_PUSHNOTIFICATION_SET);
    }

    public SetTaskPushNotificationRequest(TaskPushNotificationConfig params) {
        this();
        this.setParams(params);
    }
}
