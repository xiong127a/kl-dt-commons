package com.zb.kl.kldtppp.entity.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 通过nGQL查询图数据库
 */
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Data
@Schema(title = "通过nGQL查询图数据库", description = "通过nGQL查询图数据库")
public class NGQLQueryDto implements Serializable {

    @Schema(description = "Nebula空间名称")
    private String spaceName;

    @Schema(description = "nGQL语句")
    private String nGQL;

}
