package com.zb.kl.kldtcommons.entity.dto.knowledgeGraph.createSubGraph;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

@Schema(title = "生成子图时-关系属性编码和值")
@Data
public class RelationPropertyCodeAndValueDto implements Serializable {

    @Schema(description = "关系属性编码,如:relationCode")
    private String relationPropertyCode;

    @Schema(description = "条件,如==、>=、<=、IN")
    private String condition;

    @Schema(description = "关系属性值,如:[\"REF_duikang\",\"REF_xietong\"]")
    private List<String> relationPropertyValues;

}
