package com.zb.kl.kldtskeleton.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

/**
 * @date 2024/12/25 16:54
 * @author chenghuikang
 * @version 1.0
 * @description 实体融合-前端将主实体、副实体数据提交给后台的数据对象
 **/

@Schema(title = "实体融合-前端将主实体、副实体数据提交给后台的数据对象")
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Data
public class EntityCompletedMix {
    @JsonProperty("baseInfo")
    private BaseInfoDTO baseInfo;
    @JsonProperty("relation")
    private List<RelationDTO> relation;
    @JsonProperty("propInfo")
    private List<PropInfoDTO> propInfo;

    @NoArgsConstructor
    @Data
    public static class BaseInfoDTO {
        @JsonProperty("abilityCode")
        private String abilityCode;
        @JsonProperty("entityId")
        private String entityId;
        @JsonProperty("entityName")
        private String entityName;
        @JsonProperty("entityCode")
        private String entityCode;
        @JsonProperty("entityType")
        private Integer entityType;
        @JsonProperty("description")
        private String description;
        @JsonProperty("relationCode")
        private String relationCode;
        @JsonProperty("relationName")
        private String relationName;
        @JsonProperty("organizationId")
        private String organizationId;
        @JsonProperty("twinCode")
        private String twinCode;
        @JsonProperty("twinName")
        private String twinName;
        @JsonProperty("twinId")
        private String twinId;
        @JsonProperty("alias")
        private List<AliasDTO> alias;

        @NoArgsConstructor
        @Data
        public static class AliasDTO {
            @JsonProperty("alias")
            private String alias;
        }
    }

    @NoArgsConstructor
    @Data
    public static class RelationDTO {
        @JsonProperty("relationCode")
        private String relationCode;
        @JsonProperty("relationEntityCode")
        private List<String> relationEntityCode;
    }

    @NoArgsConstructor
    @Data
    public static class PropInfoDTO {
        @JsonProperty("propertyName")
        private String propertyName;
        @JsonProperty("aspectPropValues")
        private Map<String,Object> aspectPropValues;
    }
}
