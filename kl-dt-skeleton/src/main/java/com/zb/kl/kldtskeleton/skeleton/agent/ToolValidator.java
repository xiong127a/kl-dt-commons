package com.zb.kl.kldtskeleton.skeleton.agent;
import org.everit.json.schema.Schema;
import org.everit.json.schema.loader.SchemaLoader;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ToolValidator {
    private final Map<String, Schema> schema = new HashMap<>();

    public ToolValidator() {

    }

    static public ToolValidator build() {
        return new ToolValidator();
    }

    public ToolValidator load(List<Map<String, Object>> toolsList) {
        for (Map<String, Object> tool : toolsList) {
            Map<?, ?> function = (Map<?, ?>) tool.get("function");
            String name = (String) function.get("name");

            Map<?, ?> parameters = (Map<?, ?>) function.get("parameters");
            try {
                JSONObject schemaJson = new JSONObject(parameters);
                Schema schemaObject = SchemaLoader.load(schemaJson);
                schema.put(name, schemaObject);
            } catch (Exception e) {
                throw new RuntimeException("Failed to load schema for function: " + name, e);
            }
        }

        return this;
    }

    public void validate(String function, JSONObject paramsJson) {
        schema.get(function).validate(paramsJson);
    }
}
