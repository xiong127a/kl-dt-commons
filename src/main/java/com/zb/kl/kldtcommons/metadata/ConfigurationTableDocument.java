package com.zb.kl.kldtcommons.metadata;

import lombok.Data;

@Data
public class ConfigurationTableDocument extends DataSetDocument {

    private String name = "";

    private String description = "";

    private Boolean multiRow;

    private int order;

    private Boolean hidden;
}
