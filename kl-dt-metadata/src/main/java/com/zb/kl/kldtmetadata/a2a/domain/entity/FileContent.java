package com.zb.kl.kldtmetadata.a2a.domain.entity;

import com.zb.kl.kldtmetadata.a2a.domain.Nullable;
import com.zb.kl.kldtmetadata.a2a.domain.ValueError;
import lombok.Data;
import lombok.ToString;

import java.io.Serializable;

/**
 * 
 */
@ToString
@Data
public class FileContent implements Serializable {
    @Nullable
    private String name;
    @Nullable
    private String mimeType;
    @Nullable
    private String bytes;
    @Nullable
    private String uri;

    //    @model_validator(mode="after")
    public void checkContent() {
        if (this.bytes != null && uri != null) {
            throw new ValueError("Either 'bytes' or 'uri' must be present in the file data");
        }
        if (this.bytes == null && uri == null) {
            throw new ValueError("Only one of 'bytes' or 'uri' can be present in the file data");
        }
    }

}
