package com.zb.kl.kldtcommons.entity.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.Map;

/**
 * @date 2024/9/10 14:31
 * @author chenghuikang
 * @version 1.0
 * @description
 **/

@Schema(title = "实体属性值设置传输对象")
@EqualsAndHashCode(callSuper = true)
@Data
public class EntitySetPropertyValuesDto extends EntityServiceExecuteDto {
    @Schema(description = "属性名称")
    private String propertyName;

    @Schema(description = "字段名称")
    private String aspectPropertyNames;

    @Schema(description = "属性值")
    private Map<String,Object> aspectPropValues;
}

