package com.zb.kl.kldtmetadata.metadata.a2a.response;

import com.zb.kl.kldtmetadata.metadata.a2a.error.A2AError;
import com.zb.kl.kldtmetadata.metadata.a2a.task.TaskHistory;
import com.zb.kl.kldtmetadata.metadata.a2a.task.TaskPushNotificationConfig;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import lombok.experimental.FieldDefaults;

@Setter
@Getter
@Accessors(chain = true)
@FieldDefaults(level = AccessLevel.PRIVATE)
public class GetTaskPushNotificationResponse extends JSONRPCResponse<TaskPushNotificationConfig,A2AError> implements A2AResponse {
    TaskPushNotificationConfig result;
    A2AError error;

}