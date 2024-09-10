package com.zb.kl.kldtcommons.entity.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @date 2024/9/10 14:48
 * @author chenghuikang
 * @version 1.0
 * @description
 **/

@ApiModel("实体关系设置传输对象")
@EqualsAndHashCode(callSuper = true)
@Data
public class EntitySetRelationDto extends EntityRelationDto{
    @ApiModelProperty("关联孪生体编码")
    private String relationTwinCode;
}
