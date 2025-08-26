package com.zb.kl.kldtcommons.entity.dto.knowledgeGraph;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;

@Schema(title = "实体属性")
@Data
public class KGEntityPropertyDto implements Serializable {

    @Schema(description = "属性面code")
    private String code;

    @Schema(description = "属性面名称")
    private String name;

    @Schema(description = "属性面类型")
    private String aspectType;

    @Schema(description = "模型id(本体id)")
    private String modelId;

    /*@Schema(description = "属性列表")
    private List<SchemaModelProperty> propertyList;*/

}
