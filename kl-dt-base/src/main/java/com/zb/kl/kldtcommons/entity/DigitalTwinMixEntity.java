package com.zb.kl.kldtcommons.entity;

import cn.hutool.core.date.DatePattern;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * @date 2024/3/14 15:37
 * @author chenghuikang
 * @version 1.0
 * @description
 **/

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@TableName("digital_twin_mix_entity")
public class DigitalTwinMixEntity {
    /**
     * 孪生体实体id
     */
    @TableId("id")
    private String id;
    /**
     * 孪生体实体code
     */
    @TableField("mix_entity_code")
    private String mixEntityCode;
    /**
     * 孪生体实体code
     */
    @TableField("primary_entity_code")
    private String primaryEntityCode;
    /**
     * 孪生体实体code
     */
    @TableField("secondary_entity_code")
    private String secondaryEntityCode;
    /**
     * 创建时间
     */
    @JsonFormat(pattern = DatePattern.NORM_DATETIME_PATTERN, timezone = "Asia/Shanghai")
    @TableField("create_time")
    private Date createTime;
    /**
     * 更新时间
     */
    @JsonFormat(pattern = DatePattern.NORM_DATETIME_PATTERN, timezone = "Asia/Shanghai")
    @TableField("update_time")
    private Date updateTime;
}