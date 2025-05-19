package com.zb.kl.kldtppp.entity.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 创建能力中心入参
 */
@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(title = "创建能力中心入参", description = "创建能力中心入参")
public class AbilityCenterCreateDto implements Serializable {

    @Schema(description = "能力中心code")
    private String abilityCode;

    @Schema(description = "能力中心名称")
    private String abilityName;

    @Schema(description = "能力中心描述")
    private String description;

}
