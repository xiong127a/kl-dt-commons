package com.zb.kl.kldtcommons.entity.dto.knowledgeGraph;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;

@Schema(title = "删除实体入参")
@Data
public class KGDeleteEntityDto implements Serializable {

    @Schema(description = "实体id")
    private String entityId;

    @Schema(description = "实体名称")
    private String entityName;

    @Schema(description = "所属本体名称")
    private String twinName;

}
