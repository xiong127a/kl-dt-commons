package com.zb.kl.kldtmetadata.metadata;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * .
 *
 * @author qianyue
 * @since 2025-03-25
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class AiToolsServiceDefinition extends ServiceDefinition{

    private Boolean visibleFlag;
    private String serviceType;
}
