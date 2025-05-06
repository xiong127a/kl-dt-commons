package com.zb.kl.kldtmetadata.metadata.a2a.enums;

public enum MessageRole {
    USER("user"),
    AGENT("agent");

    private final String value;

    MessageRole(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }
}