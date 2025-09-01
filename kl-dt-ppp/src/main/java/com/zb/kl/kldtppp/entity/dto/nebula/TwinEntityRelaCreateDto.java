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
@Schema(title = "创建孪生体实体关系表入参", description = "创建孪生体实体关系表入参")
public class TwinEntityRelaCreateDto implements Serializable {

    @Schema(description = "能力中心code")
    private String abilityCode;

    @Schema(description = "孪生体code")
    private String twinCode;

    @Schema(description = "要关联的孪生体code")
    private String relaTwinCode;

    @Schema(description = "孪生体关联code,注意不是实体关联code")
    private String twinRelationCode;

    @Schema(description = "孪生体关联属性列表")
    private List<TwinEntityRelaPropDto> relaPropList;

}
