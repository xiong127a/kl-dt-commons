package com.zb.kl.kldtmetadata.metadata.a2a.error;


public class A2AError extends JSONRPCError<KnownErrorCode> {
    private KnownErrorCode data;

    public KnownErrorCode getData() {
        return data;
    }

    public void setData(KnownErrorCode data) {
        this.data = data;
    }
}