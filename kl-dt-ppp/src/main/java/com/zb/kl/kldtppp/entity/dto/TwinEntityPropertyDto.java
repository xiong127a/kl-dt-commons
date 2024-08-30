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
@ApiModel(value = "孪生体实体属性", description = "孪生体实体属性")
public class TwinEntityPropertyDto implements Serializable {

    @ApiModelProperty(value = "属性编码")
    private String propertyCode;

    @ApiModelProperty(value = "属性名称")
    private String propertyName;

    @ApiModelProperty(value = "属性值")
    private String propertyValue;

}
