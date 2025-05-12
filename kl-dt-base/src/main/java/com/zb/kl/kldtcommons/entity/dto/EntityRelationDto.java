package com.zb.kl.kldtcommons.entity.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @date 2024/9/10 15:13
 * @author chenghuikang
 * @version 1.0
 * @description
 **/

@Schema(title = "实体关系删除传输对象")
@EqualsAndHashCode(callSuper = true)
@Data
public class EntityRelationDto extends EntityServiceExecuteDto {
    @Schema(description = "关系编码")
    private String relationCode;

    @Schema(description = "关联实体编码")
    private String relationEntityCode;
}
