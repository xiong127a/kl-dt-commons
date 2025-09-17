package com.zb.kl.kldtcommons.entity.dto.knowledgeGraph.statistics;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

@Schema(title = "知识图谱-属性编码、条件和值")
@Data
public class KGPropertyCodeAndValuesDto implements Serializable {

    @Schema(description = "属性编码")
    private String propertyCode;

    @Schema(description = "条件,如==、>=、<=、IN")
    private String condition;

    @Schema(description = "关系属性值,如:[\"REF_duikang\",\"REF_xietong\"]")
    private List<String> propertyValues;

}
