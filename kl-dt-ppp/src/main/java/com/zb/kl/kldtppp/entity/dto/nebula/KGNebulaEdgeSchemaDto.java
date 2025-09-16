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
public class KGNebulaEdgeSchemaDto implements Serializable {

    @Schema(description = "属性编码")
    private String propertyCode;

    @Schema(description = "属性名称")
    private String propertyName;

    @Schema(description = "字段类型")
    private String dataType;

    @Schema(description = "否可为空:NULL-可为空;NOT NULL-不可为空")
    private String allowNull;

    @Schema(description = "字段默认值,默认NULL")
    private String defaultValue;

}
