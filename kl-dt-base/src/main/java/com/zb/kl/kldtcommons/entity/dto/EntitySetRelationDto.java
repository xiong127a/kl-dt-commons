package com.zb.kl.kldtcommons.entity.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @date 2024/9/10 14:48
 * @author chenghuikang
 * @version 1.0
 * @description
 **/

@Schema(title = "实体关系设置传输对象")
@EqualsAndHashCode(callSuper = true)
@Data
public class EntitySetRelationDto extends EntityRelationDto{
    @Schema(description = "关联孪生体编码")
    private String relationTwinCode;
}
