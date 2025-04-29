package com.zb.kl.kldtcommons.entity.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @date 2024/9/10 14:20
 * @author chenghuikang
 * @version 1.0
 * @description
 **/

@ApiModel("实体服务执行传输对象")
@Data
public class EntityServiceExecuteDto {
    @ApiModelProperty(value = "能力中心编码", example = "14396105435168")
    private String abilityCode;

    @ApiModelProperty("孪生体编码")
    private String twinCode;

    @ApiModelProperty("实体编码")
    private String entityCode;

    private Integer type;

    private String params;

    private String targetTwinCode;

    private Boolean recursive;

    private Boolean includeDeleted;
}
