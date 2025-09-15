package com.zb.kl.kldtppp.entity.dto.nebula;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

/**
 * 知识图谱EDGE表数据删除入参
 */
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Data
@Schema(title = "知识图谱EDGE表数据删除入参", description = "知识图谱EDGE表数据删除入参")
public class KnowledgeGraphEdgeDataDeleteDto implements Serializable {

    @Schema(description = "能力中心code")
    private String abilityCode;

    @Schema(description = "组织实体code")
    private String organizationCode;

    @Schema(description = "源实体code")
    private String entityCode;

    @Schema(description = "关联的实体code")
    private String relaEntityCode;

    @Schema(description = "关系权重,不传时默认删权重为0的")
    private String rank;

}
