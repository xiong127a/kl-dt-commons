package com.zb.kl.kldtcommons.entity.dto.knowledgeGraph;

import com.zb.kl.kldtcommons.entity.dto.knowledgeGraph.createSubGraph.RelationPropertyCodeAndValueDto;
import com.zb.kl.kldtcommons.entity.dto.knowledgeGraph.createSubGraph.TwinCodeAndPropertiesDto;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

@Schema(title = "图谱查询条件")
@Data
public class KGQueryParamsDto implements Serializable {

    @Schema(description = "本体和属性")
    private List<TwinCodeAndPropertiesDto> twinCodeAndProperties;

    @Schema(description = "关系属性和值")
    private List<RelationPropertyCodeAndValueDto> relations;

    @Schema(description = "度数控制")
    private List<KGDegreeControlDto> degreeControls;

    //3-相似性查询时返回数据的评分,返回>=minScore
    @Schema(description = "向量检索最小评分")
    private Double minScore = 0.3;

}
