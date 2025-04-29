package com.zb.kl.kldtmetadata.metadata.a2a.agent;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import lombok.experimental.FieldDefaults;

import java.util.List;

@Setter
@Getter
@Accessors(chain = true)
@FieldDefaults(level = AccessLevel.PRIVATE)
public class AgentAuthentication {

    private List<String> schemas; // 支持的认证模式
    private String credentials; // 认证信息，如token

}