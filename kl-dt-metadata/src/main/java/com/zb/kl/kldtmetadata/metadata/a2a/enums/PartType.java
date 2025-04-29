package com.zb.kl.kldtmetadata.metadata.a2a.enums;

public enum PartType {
    TEXT("text"),
    FILE("file"),
    DATA("data");

    private final String value;

    PartType(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }
}