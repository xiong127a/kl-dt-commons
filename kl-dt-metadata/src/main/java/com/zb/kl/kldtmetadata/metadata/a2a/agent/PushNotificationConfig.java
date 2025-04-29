package com.zb.kl.kldtmetadata.metadata.a2a.agent;


import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import lombok.experimental.FieldDefaults;

@Setter
@Getter
@Accessors(chain = true)
@FieldDefaults(level = AccessLevel.PRIVATE)
public class PushNotificationConfig {

    private String url; // 推送通知的目标地址
    private String token; // 认证信息
    private AuthenticationInfo authentication;

}