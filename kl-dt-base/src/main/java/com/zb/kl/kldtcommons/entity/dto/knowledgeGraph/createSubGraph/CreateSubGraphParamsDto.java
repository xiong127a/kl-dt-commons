package com.zb.kl.kldtcommons.entity.dto.knowledgeGraph.createSubGraph;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

@Schema(title = "生成子图时从全量查询数据的条件")
@Data
public class CreateSubGraphParamsDto implements Serializable {

    @Schema(description = "本体和属性")
    private List<TwinCodeAndPropertiesDto> twinCodeAndProperties;

    @Schema(description = "关系属性和值")
    private List<RelationPropertyCodeAndValueDto> relations;

}
