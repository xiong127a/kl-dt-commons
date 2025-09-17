package com.zb.kl.kldtcommons.entity.dto.knowledgeGraph.statistics;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

@Builder
@Schema(title = "生成子图时-关系属性编码和值")
@Data
public class KGRelationNumStatisticsResponseDto implements Serializable {

    @Schema(description = "关系属性编码,如:relationCode")
    private String relationPropertyCode;

    @Schema(description = "关系属性名称")
    private List<String> relationPropertyValues;

    @Schema(description = "关系数量")
    private Integer relationNum;

}
