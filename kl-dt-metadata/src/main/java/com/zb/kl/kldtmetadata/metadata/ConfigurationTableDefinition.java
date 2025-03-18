package com.zb.kl.kldtmetadata.metadata;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class ConfigurationTableDefinition {

    private String code = "";

    private String name = "";

    private String description = "";

    private Boolean multiRow;

    private int order;

    private Boolean hidden;

    private List<FieldDefinition> items = new ArrayList<>();
}
