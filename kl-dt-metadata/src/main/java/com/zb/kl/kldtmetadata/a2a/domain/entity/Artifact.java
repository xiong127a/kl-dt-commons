package com.zb.kl.kldtmetadata.a2a.domain.entity;

import com.zb.kl.kldtmetadata.a2a.domain.Nullable;
import lombok.*;

import java.io.Serializable;
import java.util.List;
import java.util.Map;

/**
 * 
 */
@ToString
@NoArgsConstructor
@AllArgsConstructor
@Data
@Builder
public class Artifact implements Serializable {
    @Nullable
    private String name;
    @Nullable
    private String description;
    private List<Part> parts;
    @Nullable
    private Map<String, Object> metadata;
    private int index;
    @Nullable
    private Boolean append;
    @Nullable
    private Boolean lastChunk;

    public Artifact(List<Part> parts, int index, Boolean append) {
        this.parts = parts;
        this.index = index;
        this.append = append;
    }
}
