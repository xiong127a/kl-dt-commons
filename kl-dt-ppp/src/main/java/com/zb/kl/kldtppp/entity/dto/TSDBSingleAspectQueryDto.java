package com.zb.kl.kldtppp.entity.dto;

import com.zb.kl.kldtmetadata.metadata.PropertyDefinition;
import io.swagger.v3.oas.annotations.media.Schema;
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

    @Schema(description = "孪生体属性编码", required = true)
    private String twinPropCode;

    @Schema(description = "数字模型属性code,多个以英文逗号隔开", required = true)
    private String aspectPropertyCodes;

    private List<PropertyDefinition> propertyDefinitions;
}
