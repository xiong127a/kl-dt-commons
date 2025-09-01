package com.zb.kl.kldtppp.entity.dto.nebula;

import io.swagger.v3.oas.annotations.media.Schema;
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
@Schema(title = "孪生体实体关联属性", description = "孪生体实体关联属性")
public class TwinEntityRelaPropDto implements Serializable {

    @Schema(description = "实体关联属性code")
    private String entityRelaPropCode;

    @Schema(description = "实体关联属性名称")
    private String entityRelaPropName;

    @Schema(description = "实体关联属性值")
    private String entityRelaPropValue;

}
