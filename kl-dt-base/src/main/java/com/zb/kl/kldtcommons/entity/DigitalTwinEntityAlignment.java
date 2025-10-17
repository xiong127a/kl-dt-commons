package com.zb.kl.kldtcommons.entity;

import cn.hutool.core.date.DatePattern;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import lombok.experimental.FieldDefaults;

import java.util.Date;

/**
 * @Author: wyt
 * @CreateTime: 2025-09-18  14:42
 * @Description: 实体对齐
 */
@Getter
@Setter
@Accessors(chain = true)
@FieldDefaults(level = AccessLevel.PRIVATE)
@TableName("digital_twin_entity_alignment")
public class DigitalTwinEntityAlignment {
    @TableId("id")
    private String id;
    @TableField("target_entity_id")
    private String targetEntityId;
    @TableField("target_entity_code")
    private String targetEntityCode;
    @TableField("target_entity_name")
    private String targetEntityName;
    @TableField("entity_blend")
    private String entityBlend;
    @TableField("twin_code")
    private String twinCode;
    @TableField("twin_id")
    private String twinId;
    @TableField("twin_name")
    private String twinName;

    @TableField("ability_code")
    private String abilityCode;

    /**
     * 状态标识 0-未开始 1-未合并 2-已合并
     */
    @TableField("status_flag")
    private Integer statusFlag;

    @TableField("create_time")
    @JsonFormat(pattern = DatePattern.NORM_DATETIME_PATTERN, timezone = "Asia/Shanghai")
    private Date createTime;
    @TableField("update_time")
    @JsonFormat(pattern = DatePattern.NORM_DATETIME_PATTERN, timezone = "Asia/Shanghai")
    private Date updateTime;
}
