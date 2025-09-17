package com.zb.kl.kldtcommons.entity.dto.knowledgeGraph.statistics;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

@Schema(title = "知识图谱-实体统计入参")
@Data
public class KGEntityStatisticsRequestDto implements Serializable {

    @Schema(description = "实体code和属性")
    private List<KGTwinCodeAndPropertiesDto> twinCodeAndProperties;

}
