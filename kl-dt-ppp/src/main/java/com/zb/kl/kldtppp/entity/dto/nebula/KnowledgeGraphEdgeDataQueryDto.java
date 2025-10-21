package com.zb.kl.kldtppp.entity.dto.nebula;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Builder
@NoArgsConstructor
@AllArgsConstructor
@Data
@Schema(title = "知识图谱EDGE表数据查询入参", description = "知识图谱EDGE表数据查询入参")
public class KnowledgeGraphEdgeDataQueryDto implements Serializable {

    @Schema(description = "能力中心code")
    private String abilityCode;

    @Schema(description = "图谱实体code")
    private String graphEntityCode;

    @Schema(description = "查询内容")
    private String queryContent;

    @Schema(description = "页码:从1开始", example = "1")
    private Integer pageNum = 1;

    @Schema(description = "分页条数", example = "10")
    private Integer pageSize = 10;

}
