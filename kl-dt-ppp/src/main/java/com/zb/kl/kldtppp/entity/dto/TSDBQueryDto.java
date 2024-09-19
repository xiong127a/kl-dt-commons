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
     * 计算函数 <avg|max|min|mult|sum|count|dev|median|ret|exp:(a+b+c)/3.0>，默认ret(数据原值数组)
     */
    private String aggregator;

    @NotBlank
    private String abilityCode;

    @NotBlank
    private String entityCode;

    @NotBlank
    private String entityPropCode;

    @NotEmpty
    private List<PropertyDefinition> propertyDefinitions;
}
