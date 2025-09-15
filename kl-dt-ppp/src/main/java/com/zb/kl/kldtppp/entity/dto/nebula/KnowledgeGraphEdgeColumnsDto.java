package com.zb.kl.kldtppp.entity.dto.nebula;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

@Builder
@NoArgsConstructor
@AllArgsConstructor
@Data
@Schema(title = "知识图谱EDGE表字段入参", description = "知识图谱EDGE表字段入参")
public class KnowledgeGraphEdgeColumnsDto implements Serializable {

    @Schema(description = "图谱实体code,【知识图谱】本体下的组织实体")
    private String graphEntityCode;

    @Schema(description = "属性列表")
    private List<KGNebulaEdgeSchemaDto> kgNebulaEdgeSchemaDtoList;

}
