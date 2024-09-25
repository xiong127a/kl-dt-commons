package com.zb.kl.kldtppp.entity.dto;

import com.zb.kl.kldtmetadata.metadata.PropertyDefinition;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.io.Serial;
import java.io.Serializable;
import java.util.List;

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
public class TSDBQueryDto implements Serializable {
    @Serial
    private static final long serialVersionUID = 7246817671619528890L;

    /**
     * 开始时间，必填
     */
    @NotNull
    private long start;

    /**
     * 结束时间，必填
     */
    private long end;

    /**
     * 是否毫秒，非必填，默认false
     */
    private boolean msResolution;

    /**
     * 查询聚合方法 <avg|max|min|mult|sum|count|dev|median|ret|exp:(a+b+c)/3.0>，默认ret(数据原值数组)
     */
    private String aggregator;

    /**
     * 降频采样时间间隔
     */
    private String interval;

    /**
     * 降频采样聚合方法
     */
    private String aggregate;

    /**
     * 降频采样缺少的值补齐的方法
     */
    private String fillPolicy;

    /**
     * 过滤器的类型，可以访问 /api/config/filters 接口查看支持的所有类型，这里 literal_or 表示value是一个枚举
     */
    private String type;

    /**
     * 指定过滤的key
     */
    private String tagk;

    /**
     * 和type相对应，这里表示对web01和web02都进行匹配
     */
    private String filter;

    /**
     * 是否对匹配到的数据进行分组
     */
    private Boolean groupBy;

    private String abilityCode;

    @NotBlank
    private String entityCode;

    @NotBlank
    private String entityPropCode;

    @NotEmpty
    private List<PropertyDefinition> propertyDefinitions;
}
