package com.zb.kl.kldtcommons.entity.dto.knowledgeGraph;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

@Schema(title = "实体")
@Data
public class KGEntityDto implements Serializable {

    @Schema(description = "实体名称")
    private String entityName;

    @Schema(description = "本体名称")
    private String twinName;

    @Schema(description = "描述")
    private String description;

    @Schema(description = "实体属性")
    private List<KGEntityPropertyDto> properties;

}
