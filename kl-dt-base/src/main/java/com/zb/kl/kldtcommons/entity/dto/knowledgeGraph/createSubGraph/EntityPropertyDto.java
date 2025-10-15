package com.zb.kl.kldtcommons.entity.dto.knowledgeGraph.createSubGraph;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

@Schema(title = "生成子图时-属性和值")
@Data
public class EntityPropertyDto implements Serializable {

    @Schema(description = "逻辑操作符:AND、OR,属性间默认为OR")
    private String logicOperator = "OR";

    @Schema(description = "属性名,如:PROP_shijian_Info·Attr_shijianlingyu")
    private String propertyCode;

    @Schema(description = "条件,==、>=、<=、IN等")
    private String condition;

    @Schema(description = "属性值")
    private List<String> propertyValues;

}
