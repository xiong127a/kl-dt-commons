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
@Schema(title = "根据孪生体实体查询关联的实体信息", description = "根据孪生体实体查询关联的实体信息")
public class TwinEntityRelaDataQueryDto implements Serializable {

    @Schema(description = "能力中心code")
    private String abilityCode;

    @Schema(description = "孪生体code")
    private String twinCode;

    @Schema(description = "实体code")
    private String entityCode;

    @Schema(description = "孪生体关联code,注意不是实体关联code")
    private String twinRelationCode;

    @Schema(description = "孪生体关联code,注意不是实体关联code")
    private List<String> twinRelationCodeList;

}
