package com.zb.kl.kldtmetadata.a2a.domain.entity;

import lombok.*;

/**
 * 
 */
@ToString(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
@Data
public class TaskArtifactUpdateEvent extends UpdateEvent {
    private Artifact artifact;

    public TaskArtifactUpdateEvent(String id, Artifact artifact) {
        super.setId(id);
        this.artifact = artifact;
    }
}
