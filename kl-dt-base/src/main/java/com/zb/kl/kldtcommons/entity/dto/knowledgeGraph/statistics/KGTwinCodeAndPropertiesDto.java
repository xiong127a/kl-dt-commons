package com.zb.kl.kldtcommons.entity.dto.knowledgeGraph.statistics;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

@Schema(title = "知识图谱-本体编码和属性")
@Data
public class KGTwinCodeAndPropertiesDto implements Serializable {

    @Schema(description = "本体编码")
    private String twinCode;

    @Schema(description = "属性编码和值")
    private List<KGPropertyCodeAndValuesDto> propertyCodeAndValues;

}
