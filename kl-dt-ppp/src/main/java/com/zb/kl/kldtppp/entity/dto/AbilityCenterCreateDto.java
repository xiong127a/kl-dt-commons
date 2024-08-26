package com.zb.kl.kldtppp.entity.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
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
@ApiModel(value = "创建能力中心入参", description = "创建能力中心入参")
public class AbilityCenterCreateDto implements Serializable {

    @ApiModelProperty(value = "能力中心code")
    private String abilityCode;

    @ApiModelProperty(value = "能力中心名称")
    private String abilityName;

    @ApiModelProperty(value = "能力中心描述")
    private String description;

}
