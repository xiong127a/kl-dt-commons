package com.zb.kl.kldtcommons.entities.interfaces;

import com.zb.kl.kldtcommons.metadata.ServiceDefinition;

public interface IServiceMetadataProvider {
    ServiceDefinition getEffectiveServiceDefinition(String paramString);
}
