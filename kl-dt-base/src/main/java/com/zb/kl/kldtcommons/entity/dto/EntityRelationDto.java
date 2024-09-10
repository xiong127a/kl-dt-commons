package com.zb.kl.kldtcommons.entity.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @date 2024/9/10 15:13
 * @author chenghuikang
 * @version 1.0
 * @description
 **/

@EqualsAndHashCode(callSuper = true)
@Data
public class EntityRelationDto extends EntityServiceExecuteDto {
    @ApiModelProperty("关系编码")
    private String relationCode;

    @ApiModelProperty("关联实体编码")
    private String relationEntityCode;
}
