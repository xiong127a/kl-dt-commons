package com.zb.kl.kldtmetadata.metadata.a2a.request;

import com.zb.kl.kldtmetadata.metadata.a2a.A2ARequest;
import com.zb.kl.kldtmetadata.metadata.a2a.JSONRPCMessage;

public class JSONRPCRequest<T> extends JSONRPCMessage implements A2ARequest {
    String method;
    T params;
}
