package com.zb.kl.kldtmetadata.metadata;

import com.zb.kl.kldtmetadata.types.BaseObject;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class ConfigurationTableDefinition extends BaseObject {

    private Boolean multiRow;

    private int order;

    private Boolean hidden;

    private String sourceType;
    private String sourceCode;

    private List<FieldDefinition> items = new ArrayList<>();
}
