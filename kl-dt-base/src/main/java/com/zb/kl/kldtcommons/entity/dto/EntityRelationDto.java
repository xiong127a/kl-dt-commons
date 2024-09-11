package com.zb.kl.kldtcommons.entity.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @date 2024/9/10 15:13
 * @author chenghuikang
 * @version 1.0
 * @description
 **/

@ApiModel("实体关系删除传输对象")
@EqualsAndHashCode(callSuper = true)
@Data
public class EntityRelationDto extends EntityServiceExecuteDto {
    @ApiModelProperty("关系编码")
    private String relationCode;

    @ApiModelProperty("关联实体编码")
    private String relationEntityCode;
}
