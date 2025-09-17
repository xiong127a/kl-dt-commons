package com.zb.kl.kldtcommons.entity.dto.knowledgeGraph.statistics;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

import java.io.Serializable;

@Builder
@Schema(title = "知识图谱-实体统计出参")
@Data
public class KGEntityStatisticsResponseDto implements Serializable {

    @Schema(description = "本体编码")
    private String twinCode;

    @Schema(description = "实体数量")
    private Integer entityNum;

}
