package com.zb.kl.kldtmetadata.metadata;

import lombok.Data;

@Data
public class ConfigurationTableDefinition extends DataSetDefinition {

    private String name = "";

    private String description = "";

    private Boolean multiRow;

    private int order;

    private Boolean hidden;
}
