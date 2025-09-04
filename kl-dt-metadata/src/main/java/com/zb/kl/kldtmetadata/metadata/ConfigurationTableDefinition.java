package com.zb.kl.kldtmetadata.metadata;

import com.zb.kl.kldtmetadata.types.BaseObject;
import com.zb.kl.kldtmetadata.types.ConfType;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

@Data
public class ConfigurationTableDefinition extends BaseObject {

    private Boolean multiRow;

    private int order;

    private Boolean hidden;
    private ConfType type = ConfType.GENERAL;

    private String sourceType;
    private String sourceCode;

    private List<FieldDefinition> items = new ArrayList<>();
}
