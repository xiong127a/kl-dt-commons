package com.zb.kl.kldtcommons.entity.dto.knowledgeGraph;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;

@Schema(title = "关系属性")
@Data
public class KGRelationPropertyDto implements Serializable {

    @Schema(description = "关系属性code")
    private String relaPropCode;

    @Schema(description = "关系属性值")
    private String relaProValue;

}
