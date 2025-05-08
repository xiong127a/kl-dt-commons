package com.zb.kl.kldtmetadata.a2a.domain.entity;

import lombok.Builder;
import lombok.Data;
import lombok.ToString;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * 
 */
@ToString
@Builder
@Data
public class TaskPushNotificationConfig implements Serializable {
    /**
     * task id
     */
    @NotBlank
    private String id;
    @Valid
    @NotNull
    private PushNotificationConfig pushNotificationConfig;
}
