package com.zb.kl.kldtskeleton.entity;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Date;

/**
 * @date 2024/7/31 10:16
 * @author chenghuikang
 * @version 1.0
 * @description
 **/
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Data
@ApiModel("孪生体完整定义信息")
public class FullTwinDefinition implements Serializable {
    @ApiModelProperty("id")
    private String id;

    @ApiModelProperty("孪生体id")
    private String twinId;

    @ApiModelProperty("孪生体完整定义信息")
    private String definition;

    @ApiModelProperty("类型:0-CREATE;1-UPDATE;")
    private Integer type;

    @ApiModelProperty("创建时间,非默认")
    private Date createTime;

    @ApiModelProperty("更新时间,非默认")
    private Date updateTime;
}
