package com.zb.kl.kldtcommons.entity;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * <p>
 * 孪生体实体-对象
 * </p>
 *
 * @author guoxinchao
 * @since 2024-01-26 16:57:49
 */
@Data
@Schema(title = "孪生体实体查询对象", description = "孪生体实体查询对象")
public class TwinEntityQuery implements Serializable {
    @Serial
    private static final long serialVersionUID = 6290261401371767659L;

    @Schema(description = "用户id")
    private String userId;

    @Schema(description = "实体类型 1-组织实体;2-孪生体实体；3-管理中心实体；4-融合实体；")
    private Integer entityType;

    @Schema(description = "孪生体实体名称")
    private String name;

    @Schema(description = "能力中心Code")
    private String abilityCode;

    @Schema(description = "孪生体id")
    private String twinId;

    @Schema(description = "孪生体编码")
    private String twinCode;

    @Schema(description = "编排孪生体id")
    private String arrangeTwinId;

    @Schema(description = "组织id")
    private String organizationId;

    @Schema(description = "组织code")
    private String organizationCode;

    @Schema(description = "别名")
    private String alias;

    @Schema(description = "排序字段")
    private String sortField;

    @Schema(description = "血缘完整路径")
    private String lineagesPath;

    @Schema(description = "当前页数", example = "1")
    private Long pageNo;

    @Schema(description = "每页显示条数", example = "10")
    private Long pageSize;

    private String propertyCode;

    /**
     * 审核状态  1-未审核; 2-已审核; 3-相似;
     */
    private Integer audit;
}