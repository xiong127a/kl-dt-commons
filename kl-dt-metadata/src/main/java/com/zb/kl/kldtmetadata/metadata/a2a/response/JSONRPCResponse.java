package com.zb.kl.kldtmetadata.metadata.a2a.response;

import com.zb.kl.kldtmetadata.metadata.a2a.JSONRPCMessage;
import com.zb.kl.kldtmetadata.metadata.a2a.error.A2AError;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import lombok.experimental.FieldDefaults;

@Setter
@Getter
@Accessors(chain = true)
@FieldDefaults(level = AccessLevel.PRIVATE)
public class JSONRPCResponse<R, T> extends JSONRPCMessage {
    R result;
//    JSONRPCError<T> error;
A2AError error;
}