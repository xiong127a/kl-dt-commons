package com.zb.kl.kldtmetadata.metadata.a2a.task;

public abstract class FileContent {
    private String name;
    private String mimeType;

    // Getter and Setter methods

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getMimeType() {
        return mimeType;
    }

    public void setMimeType(String mimeType) {
        this.mimeType = mimeType;
    }
}