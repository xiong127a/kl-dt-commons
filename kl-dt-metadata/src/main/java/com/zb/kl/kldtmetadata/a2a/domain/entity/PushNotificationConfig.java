package com.zb.kl.kldtmetadata.a2a.domain.entity;

import com.zb.kl.kldtmetadata.a2a.domain.Nullable;
import lombok.Data;
import lombok.ToString;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import java.io.Serializable;

/**
 * 
 */
@ToString
@Data
public class PushNotificationConfig implements Serializable {
    @NotBlank
    private String url;
    @Nullable
    private String token;
    @Nullable
    @Valid
    private AuthenticationInfo authentication;
}
