package com.zb.kl.kldtcommons.entity.dto.knowledgeGraph.createSubGraph;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

@Schema(title = "生成子图时-本体和属性")
@Data
public class TwinCodeAndPropertiesDto implements Serializable {

    @Schema(description = "本体code")
    private String twinCode;

    @Schema(description = "属性值")
    private List<EntityPropertyDto> properties;

}
