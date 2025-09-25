package com.zb.kl.kldtppp.entity.dto.nebula;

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
@NoArgsConstructor
@AllArgsConstructor
@Data
@Schema(title = "孪生体实体属性", description = "孪生体实体属性")
public class TwinEntityPropertyDto implements Serializable {

    @Schema(description = "属性编码")
    private String propertyCode;

    @Schema(description = "属性名称")
    private String propertyName;

    @Schema(description = "属性数据类型:int、string、datetime")
    private String propertyDataType;

    @Schema(description = "属性值")
    private String propertyValue;

    @Schema(description = "默认值")
    private String defaultValue;

}
