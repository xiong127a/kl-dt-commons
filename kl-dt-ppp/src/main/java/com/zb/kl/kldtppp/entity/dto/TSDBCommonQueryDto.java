package com.zb.kl.kldtppp.entity.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;

/**
 * @date 2024/8/27 17:41
 * @author chenghuikang
 * @version 1.0
 * @description
 **/
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class TSDBCommonQueryDto implements Serializable {
    @Serial
    private static final long serialVersionUID = 7246817671619528890L;

    /**
     * 开始时间，必填
     */
    @ApiModelProperty(value = "开始时间，必填", required = true)
    private long start;

    /**
     * 结束时间，必填
     */
    @ApiModelProperty(value = "结束时间")
    private long end;

    /**
     * 是否毫秒，非必填，默认false
     */
    @ApiModelProperty(value = "是否毫秒，非必填，默认false")
    private boolean msResolution;

    /**
     * 查询聚合方法 <avg|max|min|mult|sum|count|dev|median|ret|exp:(a+b+c)/3.0>，默认ret(数据原值数组)
     */
    @ApiModelProperty(value = "查询聚合方法<avg|max|min|sum|count>等")
    private String aggregator;

    /**
     * 降频采样时间间隔
     */
    @ApiModelProperty(value = "降频采样时间间隔")
    private String interval;

    /**
     * 降频采样聚合方法
     */
    @ApiModelProperty(value = "降频采样聚合方法")
    private String aggregate;

    /**
     * 降频采样缺少的值补齐的方法
     */
    @ApiModelProperty(value = "降频采样缺少的值补齐的方法")
    private String fillPolicy;

    /**
     * 过滤器的类型，可以访问 /api/config/filters 接口查看支持的所有类型，这里 literal_or 表示value是一个枚举
     */
    @ApiModelProperty(value = "过滤器的类型")
    private String type;

    /**
     * 指定过滤的key
     */
    @ApiModelProperty(value = "指定过滤的key")
    private String tagk;

    /**
     * 和type相对应，这里表示对web01和web02都进行匹配
     */
    @ApiModelProperty(value = "和type相对应，这里表示对web01和web02都进行匹配")
    private String filter;

    /**
     * 是否对匹配到的数据进行分组
     */
    @ApiModelProperty(value = "是否对匹配到的数据进行分组")
    private Boolean groupBy;

    @ApiModelProperty(value = "能力中心code", required = true)
    private String abilityCode;

    @ApiModelProperty(value = "孪生体编码", required = true)
    private String twinCode;

    @ApiModelProperty(value = "实体code", required = true)
    private String entityCode;
}
