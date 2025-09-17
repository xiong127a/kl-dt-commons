package com.zb.kl.kldtcommons.entity.dto.knowledgeGraph.statistics;

import com.zb.kl.kldtcommons.entity.dto.knowledgeGraph.createSubGraph.RelationPropertyCodeAndValueDto;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

@Schema(title = "生成子图时-关系属性编码和值")
@Data
public class KGRelationNumStatisticsRequestDto implements Serializable {

    @Schema(description = "关系属性和值")
    private List<RelationPropertyCodeAndValueDto> relations;

}
