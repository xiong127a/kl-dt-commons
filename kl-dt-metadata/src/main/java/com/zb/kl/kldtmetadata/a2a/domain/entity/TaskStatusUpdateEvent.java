package com.zb.kl.kldtmetadata.a2a.domain.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.*;

/**
 * 
 */
@ToString
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
@Data
public class TaskStatusUpdateEvent extends UpdateEvent {
    private TaskStatus status;
    @JsonProperty("final")
    private boolean finalFlag;


    public TaskStatusUpdateEvent(String id, TaskStatus taskStatus, boolean finalFlag) {
        super.setId(id);
        this.status = taskStatus;
        this.finalFlag = finalFlag;
    }
}
