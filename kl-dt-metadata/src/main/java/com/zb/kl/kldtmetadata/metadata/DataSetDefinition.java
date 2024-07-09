package com.zb.kl.kldtmetadata.metadata;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Data
public class DataSetDefinition {

    private List<FieldDefinition> schema = new ArrayList<>();

    private List<Map<String, Object>> data = new ArrayList<>();

}
