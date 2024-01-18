package com.zb.kl.kldtcommons.metadata;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Data
public class DataSetDocument {

    private List<FieldDocument> schema = new ArrayList<>();

    private List<Map<String, Object>> data = new ArrayList<>();

}
