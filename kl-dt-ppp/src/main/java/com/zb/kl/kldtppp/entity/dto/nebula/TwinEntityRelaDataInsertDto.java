package com.zb.kl.kldtppp.entity.dto.nebula;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

/**
 * 孪生体实体关联数据保存入参
 */
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Data
@Schema(title = "孪生体实体关联数据保存入参", description = "孪生体实体关联数据保存入参")
public class TwinEntityRelaDataInsertDto implements Serializable {

    @Schema(description = "能力中心code")
    private String abilityCode;

    @Schema(description = "被关联的孪生体code")
    private String twinCode;

    @Schema(description = "要关联的孪生体code")
    private String relaTwinCode;

    @Schema(description = "孪生体关联code,注意不是实体关联code")
    private String twinRelationCode;

    @Schema(description = "实体code")
    private String entityCode;

    @Schema(description = "要关联的实体code")
    private String relaEntityCode;

    @Schema(description = "孪生体关联属性列表")
    private List<TwinEntityRelaPropDto> relaPropList;

}
