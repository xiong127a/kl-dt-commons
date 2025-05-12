package com.zb.kl.kldtskeleton.entity;

import io.swagger.v3.oas.annotations.media.Schema;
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
@Schema(title = "孪生体完整定义信息")
public class FullTwinDefinition implements Serializable {
    @Schema(description = "id")
    private String id;

    @Schema(description = "孪生体id")
    private String twinId;

    @Schema(description = "孪生体完整定义信息")
    private String definition;

    @Schema(description = "类型:0-CREATE;1-UPDATE;")
    private Integer type;

    @Schema(description = "创建时间,非默认")
    private Date createTime;

    @Schema(description = "更新时间,非默认")
    private Date updateTime;
}
