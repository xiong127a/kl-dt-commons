package com.zb.kl.kldtppp.entity.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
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
@ApiModel(value = "创建孪生体实体关系表入参", description = "创建孪生体实体关系表入参")
public class TwinEntityRelaCreateDto implements Serializable {

    @ApiModelProperty(value = "能力中心code")
    private String abilityCode;

    @ApiModelProperty(value = "孪生体code")
    private String twinCode;

    @ApiModelProperty(value = "要关联的孪生体code")
    private String relaTwinCode;

    @ApiModelProperty(value = "孪生体关联code,注意不是实体关联code")
    private String twinRelationCode;

    @ApiModelProperty(value = "孪生体关联属性列表")
    private List<TwinEntityRelaPropDto> relaPropList;

}
