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
 * 孪生体实体关联数据保存入参
 */
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Data
@ApiModel(value = "孪生体实体关联数据保存入参", description = "孪生体实体关联数据保存入参")
public class TwinEntityRelaDataInsertDto implements Serializable {

    @ApiModelProperty(value = "能力中心code")
    private String abilityCode;

    @ApiModelProperty(value = "被关联的孪生体code")
    private String twinCode;

    @ApiModelProperty(value = "要关联的孪生体code")
    private String relaTwinCode;

    @ApiModelProperty(value = "孪生体关联code,注意不是实体关联code")
    private String twinRelationCode;

    @ApiModelProperty(value = "实体code")
    private String entityCode;

    @ApiModelProperty(value = "要关联的实体code")
    private String relaEntityCode;

    @ApiModelProperty(value = "孪生体关联属性列表")
    private List<TwinEntityRelaPropDto> relaPropList;

}
