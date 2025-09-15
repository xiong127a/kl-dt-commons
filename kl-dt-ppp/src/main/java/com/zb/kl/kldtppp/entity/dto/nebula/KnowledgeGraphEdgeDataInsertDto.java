package com.zb.kl.kldtppp.entity.dto.nebula;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

/**
 * 知识图谱EDGE表数据保存入参
 */
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Data
@Schema(title = "知识图谱EDGE表数据保存入参", description = "知识图谱EDGE表数据保存入参")
public class KnowledgeGraphEdgeDataInsertDto implements Serializable {

    @Schema(description = "能力中心code")
    private String abilityCode;

    @Schema(description = "组织实体code")
    private String organizationCode;

    @Schema(description = "源实体code")
    private String entityCode;

    @Schema(description = "关联的实体code")
    private String relaEntityCode;

    @Schema(description = "关系权重,不传默认为0")
    private String rank;

    @Schema(description = "孪生体关联属性列表")
    private List<TwinEntityRelaPropDto> relaPropList;

}
