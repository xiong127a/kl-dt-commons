package com.zb.kl.kldtcommons.entity.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @date 2024/9/12 19:15
 * @author chenghuikang
 * @version 1.0
 * @description
 **/

@ApiModel("实体属性值设置传输对象")
@EqualsAndHashCode(callSuper = true)
@Data
public class EntitySetPropertyValueDto extends EntityServiceExecuteDto {
    @ApiModelProperty("属性名称")
    private String propertyCode;

    @ApiModelProperty(name = "数字模型字段名称")
    private String aspectPropCode;

    @ApiModelProperty(name = "非结构化数据存储地址值")
    private String value;

    @ApiModelProperty(name = "时间戳")
    private Long timestamp;
}
