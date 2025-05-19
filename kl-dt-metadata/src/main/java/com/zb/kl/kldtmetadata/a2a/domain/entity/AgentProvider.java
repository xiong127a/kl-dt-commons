package com.zb.kl.kldtmetadata.a2a.domain.entity;

import com.zb.kl.kldtmetadata.a2a.domain.Nullable;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;

/**
 * 
 */
@NoArgsConstructor
@AllArgsConstructor
@ToString
@Data
public class AgentProvider implements Serializable {
    private String organization;
    @Nullable
    private String url;
}
