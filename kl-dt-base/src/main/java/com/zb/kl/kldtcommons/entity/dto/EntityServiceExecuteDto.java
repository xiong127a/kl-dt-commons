package com.zb.kl.kldtcommons.entity.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * @date 2024/9/10 14:20
 * @author chenghuikang
 * @version 1.0
 * @description
 **/

@Schema(title = "实体服务执行传输对象")
@Data
public class EntityServiceExecuteDto {
    @Schema(description = "能力中心编码", example = "14396105435168")
    private String abilityCode;

    @Schema(description = "孪生体编码")
    private String twinCode;

    @Schema(description = "实体编码")
    private String entityCode;

    private String entityName;

    private Integer type;

    private String params;

    private String targetTwinCode;

    private Boolean recursive;

    private Boolean includeDeleted;
}
