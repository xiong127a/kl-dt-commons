package com.zb.kl.kldtcommons.entity;

import cn.hutool.core.date.DatePattern;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.util.Date;

/**
 * 孪生体实体配置
 *
 * @author qianyue
 * @since 2025-05-29 17:00
 */
@Getter
@Setter
@Accessors(chain = true)
@TableName("DIGITAL_TWIN_ENTITY_CONFIG")
public class DigitalTwinEntityConfig {
    @TableId("ID")
    String id;
    @TableField("ENTITY_ID")
    String entityId;
    @TableField("ENTITY_CODE")
    String entityCode;
    @TableField("CONFIG_INFO")
    String configInfo;
    @TableField("CREATE_TIME")
    @JsonFormat(pattern = DatePattern.NORM_DATETIME_PATTERN, timezone = "Asia/Shanghai")
    Date createTime;
    @TableField("UPDATE_TIME")
    @JsonFormat(pattern = DatePattern.NORM_DATETIME_PATTERN, timezone = "Asia/Shanghai")
    Date updateTime;
}
