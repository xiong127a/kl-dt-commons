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
@NoArgsConstructor
@AllArgsConstructor
@Data
@ApiModel(value = "孪生体实体数据保存入参", description = "孪生体实体数据保存入参")
public class TwinEntityDataInsertDto implements Serializable {

    @ApiModelProperty(value = "能力中心code")
    private String abilityCode;

    @ApiModelProperty(value = "孪生体id")
    private String twinId;

    @ApiModelProperty(value = "孪生体编码")
    private String twinCode;

    @ApiModelProperty(value = "孪生体名称")
    private String twinName;

    @ApiModelProperty(value = "孪生体实体编码")
    private String entityCode;

    @ApiModelProperty(value = "孪生体实体名称")
    private String entityName;

    @ApiModelProperty(value = "孪生体属性id")
    private String propertyId;

    @ApiModelProperty(value = "孪生体属性code")
    private String propertyCode;

    @ApiModelProperty(value = "孪生体属性名称")
    private String propertyName;

}
