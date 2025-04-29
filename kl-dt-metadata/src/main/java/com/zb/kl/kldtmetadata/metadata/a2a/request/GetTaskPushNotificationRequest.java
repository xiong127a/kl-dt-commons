package com.zb.kl.kldtmetadata.metadata.a2a.request;

import com.zb.kl.kldtmetadata.metadata.a2a.A2ARequest;
import com.zb.kl.kldtmetadata.metadata.a2a.task.TaskIdParams;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import lombok.experimental.FieldDefaults;

@Setter
@Getter
@Accessors(chain = true)
@FieldDefaults(level = AccessLevel.PRIVATE)
public class GetTaskPushNotificationRequest extends JSONRPCRequest<TaskIdParams> implements A2ARequest {

    String method = "tasks/pushNotification/get";

    TaskIdParams taskIdParams;

}