package com.zb.kl.kldtmetadata.metadata.a2a.response;

import com.zb.kl.kldtmetadata.metadata.a2a.error.A2AError;
import com.zb.kl.kldtmetadata.metadata.a2a.task.Task;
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
public class GetTaskResponse extends JSONRPCResponse<Task,A2AError> implements A2AResponse {

    Task result;
    A2AError error;

}