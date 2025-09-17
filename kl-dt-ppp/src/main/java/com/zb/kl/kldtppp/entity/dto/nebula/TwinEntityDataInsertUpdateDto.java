package com.zb.kl.kldtppp.entity.dto.nebula;

import io.swagger.v3.oas.annotations.media.Schema;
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
@Schema(title = "孪生体实体数据保存入参", description = "孪生体实体数据保存入参")
public class TwinEntityDataInsertUpdateDto implements Serializable {

    @Schema(description = "能力中心code")
    private String abilityCode;

    @Schema(description = "孪生体code")
    private String twinCode;

    @Schema(description = "孪生体实体id")
    private String entityId;

    @Schema(description = "孪生体实体编码")
    private String entityCode;

    @Schema(description = "孪生体实体名称")
    private String entityName;

    @Schema(description = "孪生体属性列表")
    private List<TwinEntityPropertyDto> propertyList;

}
