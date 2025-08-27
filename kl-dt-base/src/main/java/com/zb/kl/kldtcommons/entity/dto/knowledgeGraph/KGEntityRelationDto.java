package com.zb.kl.kldtcommons.entity.dto.knowledgeGraph;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

@Schema(title = "发送流式请求入参")
@Data
public class KGEntityRelationDto implements Serializable {

    @Schema(description = "头实体名称")
    private String headEntityName;

    @Schema(description = "关系名称")
    private String relationName;

    @Schema(description = "尾实体名称")
    private String tailEntityName;

    @Schema(description = "关系属性")
    private List<KGRelationPropertyDto> relationProperties;

}

