package com.zb.kl.kldtppp.entity.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 孪生体实体关联数据保存入参
 */
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Data
@ApiModel(value = "孪生体实体关联属性", description = "孪生体实体关联属性")
public class TwinEntityRelaPropDto implements Serializable {

    @ApiModelProperty(value = "实体关联属性code")
    private String entityRelaPropCode;

    @ApiModelProperty(value = "实体关联属性名称")
    private String entityRelaPropName;

    @ApiModelProperty(value = "实体关联属性值")
    private String entityRelaPropValue;

}
