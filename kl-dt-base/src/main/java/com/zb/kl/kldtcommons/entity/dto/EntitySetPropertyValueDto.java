package com.zb.kl.kldtcommons.entity.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @date 2024/9/12 19:15
 * @author chenghuikang
 * @version 1.0
 * @description
 **/

@Schema(title = "实体属性值设置传输对象")
@EqualsAndHashCode(callSuper = true)
@Data
public class EntitySetPropertyValueDto extends EntityServiceExecuteDto {
    @Schema(description = "属性名称")
    private String propertyCode;

    @Schema(description = "数字模型字段名称")
    private String aspectPropCode;

    @Schema(description = "非结构化数据存储地址值")
    private String value;

    @Schema(description = "时间戳")
    private Long timestamp;
}
