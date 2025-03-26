package com.zb.kl.kldtcommons.entity;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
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
@ApiModel(value = "孪生体实体查询对象", description = "孪生体实体查询对象")
public class TwinEntityQuery implements Serializable {
    @Serial
    private static final long serialVersionUID = 6290261401371767659L;

    @ApiModelProperty("用户id")
    private String userId;

    @ApiModelProperty("实体类型 1-组织实体;2-孪生体实体；3-管理中心实体；4-融合实体；")
    private Integer entityType;

    @ApiModelProperty("孪生体实体名称")
    private String name;

    @ApiModelProperty("能力中心Code")
    private String abilityCode;

    @ApiModelProperty("孪生体id")
    private String twinId;

    @ApiModelProperty("孪生体编码")
    private String twinCode;

    @ApiModelProperty("编排孪生体id")
    private String arrangeTwinId;

    @ApiModelProperty("组织id")
    private String organizationId;

    @ApiModelProperty("组织code")
    private String organizationCode;

    @ApiModelProperty("别名")
    private String alias;

    @ApiModelProperty("排序字段")
    private String sortField;

    @ApiModelProperty("血缘完整路径")
    private String lineagesPath;

    @ApiModelProperty(value = "当前页数", example = "1")
    private Long pageNo;

    @ApiModelProperty(value = "每页显示条数", example = "10")
    private Long pageSize;
}