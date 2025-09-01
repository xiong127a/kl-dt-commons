package com.zb.kl.kldtppp.entity.dto.nebula;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

/**
 * 创建能力中心入参
 */
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Data
@Schema(title = "创建知识图谱关系表入参", description = "创建知识图谱关系表入参")
public class KnowledgeGraphEdgeCreateDto implements Serializable {

    @Schema(description = "能力中心code")
    private String abilityCode;

    @Schema(description = "组织实体code")
    private String organizationEntityCode;

    /*=================附加的关系属性(从配置中取)====================*/
    @Schema(description = "关联属性列表")
    private List<TwinEntityRelaPropDto> relaPropList;

}
