package com.zb.kl.kldtmetadata.metadata.a2a.response;

import com.zb.kl.kldtmetadata.metadata.a2a.error.A2AError;
import com.zb.kl.kldtmetadata.metadata.a2a.task.Task;
import com.zb.kl.kldtmetadata.metadata.a2a.task.TaskUpdateEvent;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import lombok.experimental.FieldDefaults;

@Setter
@Getter
@Accessors(chain = true)
@FieldDefaults(level = AccessLevel.PRIVATE)
public class SendTaskStreamingResponse extends JSONRPCResponse<TaskUpdateEvent,A2AError> implements A2AResponse {

    TaskUpdateEvent result;

    A2AError error;

}