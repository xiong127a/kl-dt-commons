package com.zb.kl.kldtmetadata.metadata.a2a.request;

import com.zb.kl.kldtmetadata.metadata.a2a.A2ARequest;
import com.zb.kl.kldtmetadata.metadata.a2a.task.DataPart;
import com.zb.kl.kldtmetadata.metadata.a2a.task.TaskSendParams;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import lombok.experimental.FieldDefaults;

@Setter
@Getter
@Accessors(chain = true)
@FieldDefaults(level = AccessLevel.PRIVATE)
public class SendTaskStreamingRequest extends JSONRPCRequest<TaskSendParams> implements A2ARequest {

    String method = "tasks/sendSubscribe";

    TaskSendParams parmas;

}