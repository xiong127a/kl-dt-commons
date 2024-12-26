package com.zb.kl.kldtcommons.entity.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.Map;

/**
 * @date 2024/9/10 14:31
 * @author chenghuikang
 * @version 1.0
 * @description
 **/

@ApiModel("实体属性值设置传输对象")
@EqualsAndHashCode(callSuper = true)
@Data
public class EntitySetPropertyValuesDto extends EntityServiceExecuteDto {
    @ApiModelProperty("属性名称")
    private String propertyName;

    @ApiModelProperty("字段名称")
    private String aspectPropertyNames;

    @ApiModelProperty(name = "属性值", dataType = "Map")
    private Map<String,Object> aspectPropValues;
}

