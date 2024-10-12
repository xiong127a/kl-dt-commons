package com.zb.kl.kldtppp.entity.dto;

import com.zb.kl.kldtmetadata.metadata.PropertyDefinition;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serial;
import java.util.List;

/**
 * @date 2024/10/10 16:19
 * @author chenghuikang
 * @version 1.0
 * @description
 **/

@EqualsAndHashCode(callSuper = true)
@Data
public class TSDBSingleAspectQueryDto extends TSDBCommonQueryDto {
    @Serial
    private static final long serialVersionUID = -475164213942294125L;

    @ApiModelProperty(value = "孪生体属性编码", required = true)
    private String twinPropCode;

    @ApiModelProperty(value = "数字模型属性code,多个以英文逗号隔开", required = true)
    private String aspectPropertyCodes;

    private List<PropertyDefinition> propertyDefinitions;
}
