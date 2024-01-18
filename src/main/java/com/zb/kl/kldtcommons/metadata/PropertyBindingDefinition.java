package com.zb.kl.kldtcommons.metadata;

import lombok.Data;

import java.util.Map;

/**
 * .
 *
 * @author qianyue
 * @since 2024-01-09
 */
@Data
public class PropertyBindingDefinition {

    private String name;
    private String description;
    private String aspectId;
    private Map<String, Object> extraInfos;
}
