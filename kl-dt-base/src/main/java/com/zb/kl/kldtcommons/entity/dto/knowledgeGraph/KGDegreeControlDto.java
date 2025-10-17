package com.zb.kl.kldtcommons.entity.dto.knowledgeGraph;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

@Schema(title = "图谱查询-度数控制,表示关系数据条数在minData-maxData之间时查询度数>=minDegree的数据")
@Data
public class KGDegreeControlDto implements Serializable {

    @Schema(description = "关系数量-最小值")
    private Integer minDataCount;

    @Schema(description = "关系数量-最大值")
    private Integer maxDataCount;

    @Schema(description = "最小度数")
    private Integer minDegree = 1;

}

