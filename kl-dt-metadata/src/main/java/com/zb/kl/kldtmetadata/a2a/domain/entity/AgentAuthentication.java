package com.zb.kl.kldtmetadata.a2a.domain.entity;

import com.zb.kl.kldtmetadata.a2a.domain.Nullable;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * 
 */
@ToString
@NoArgsConstructor
@AllArgsConstructor
@Data
public class AgentAuthentication {
    private List<String> schemes;
    @Nullable
    private String credentials;
}
