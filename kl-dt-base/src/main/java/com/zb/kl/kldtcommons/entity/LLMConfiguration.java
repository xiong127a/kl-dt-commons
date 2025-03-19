package com.zb.kl.kldtcommons.entity;

import cn.hutool.core.date.DatePattern;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.util.Date;

/**
 * @Author: wyt
 * @CreateTime: 2025-03-19  14:42
 * @Description: TODO
 */
@Getter
@Setter
@Accessors(chain = true)
@TableName("LLM_CONFIGURATION")
public class LLMConfiguration {
    @TableId("ID")
    String id;
    @TableId("ENTITY_ID")
    String entityId;
    @TableId("ENTITY_CODE")
    String entityCode;
    @TableId("SETTING_INFO")
    String settingInfo;
    @TableId("CREATE_TIME")
    @JsonFormat(pattern = DatePattern.NORM_DATETIME_PATTERN, timezone = "Asia/Shanghai")
    Date createTime;
    @TableId("UPDATE_TIME")
    @JsonFormat(pattern = DatePattern.NORM_DATETIME_PATTERN, timezone = "Asia/Shanghai")
    Date updateTime;
}
