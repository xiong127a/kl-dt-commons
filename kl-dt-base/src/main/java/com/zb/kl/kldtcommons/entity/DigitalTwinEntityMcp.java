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
 * MCP对外设置
 *
 * @author qianyue
 * @since 2025-09-05
 */
@Getter
@Setter
@Accessors(chain = true)
//@TableName("DIGITAL_TWIN_ENTITY_MCP")
public class DigitalTwinEntityMcp {
    @TableId("ID")
    String id;
    @TableField("ENTITY_ID")
    String entityId;
    @TableField("ENTITY_CODE")
    String entityCode;
    @TableField("MCP_INFO")
    String mcpInfo;
    @TableField("CREATE_TIME")
    @JsonFormat(pattern = DatePattern.NORM_DATETIME_PATTERN, timezone = "Asia/Shanghai")
    Date createTime;
    @TableField("UPDATE_TIME")
    @JsonFormat(pattern = DatePattern.NORM_DATETIME_PATTERN, timezone = "Asia/Shanghai")
    Date updateTime;
}
