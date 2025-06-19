package com.zb.kl.kldtskeleton.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.*;
import lombok.experimental.Accessors;

import java.util.List;
import java.util.Map;

/**
 * @date 2025/6/17 14:59
 * @author chenghuikang
 * @version 1.0
 * @description
 **/
@Accessors(chain = true)
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Data
public class PlanExecuteFunction {

    @JsonProperty("type")
    private String type;
    @JsonProperty("function")
    private FunctionDTO function;

    @NoArgsConstructor
    @Data
    public static class FunctionDTO {
        @JsonProperty("name")
        private String name;
        @JsonProperty("description")
        private String description;
        @JsonProperty("parameters")
        private ParametersDTO parameters;

        @AllArgsConstructor
        @NoArgsConstructor
        @Data
        public static class ParametersDTO {
            @JsonProperty("properties")
            private Map<String, Object> properties;
            @JsonProperty("required")
            private List<String> required;
        }

    }
}
