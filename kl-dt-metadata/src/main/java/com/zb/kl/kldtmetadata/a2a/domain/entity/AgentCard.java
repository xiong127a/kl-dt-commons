package com.zb.kl.kldtmetadata.a2a.domain.entity;


import com.zb.kl.kldtmetadata.a2a.domain.Nullable;
import lombok.Builder;
import lombok.Data;
import lombok.ToString;

import java.util.List;

/**
 *
 */
@ToString
@Builder
@Data
public class AgentCard {
    private String name;
    @Nullable
    private String description;
    private String url;
    private AgentProvider provider;
    private String version;
    @Nullable
    private String documentationUrl;
    private AgentCapabilities capabilities;
    @Nullable
    private AgentAuthentication authentication;
    private String preferredTransport;
    private List<String> defaultInputModes;
    private List<String> defaultOutputModes;
    private List<AgentSkill> skills;
    String protocolVersion;
    boolean supportsAuthenticatedExtendedCard;

    public AgentCard() {
    }

    public AgentCard(String name, String description, String url, AgentProvider provider, String version,
                     String documentationUrl, AgentCapabilities capabilities, AgentAuthentication authentication,
                     String preferredTransport, List<String> defaultInputModes, List<String> defaultOutputModes,
                     List<AgentSkill> skills,String protocolVersion,boolean supportsAuthenticatedExtendedCard) {
        this.name = name;
        this.description = description;
        this.url = url;
        this.provider = provider;
        this.version = version;
        this.documentationUrl = documentationUrl;
        this.capabilities = capabilities;
        this.authentication = authentication;
        this.preferredTransport = preferredTransport;
        this.defaultInputModes = defaultInputModes;
        this.defaultOutputModes = defaultOutputModes;
        this.skills = skills;
        this.protocolVersion = protocolVersion;
        this.supportsAuthenticatedExtendedCard = supportsAuthenticatedExtendedCard;
    }
}
