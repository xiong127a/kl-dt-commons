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
 * @Author: wyt
 * @CreateTime: 2025-04-08  18:08
 * @Description: TODO
 */

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@TableName("builder_twinning")
public class BuilderTwinning {
    @TableId("ID")
    private String id;
    @TableField("CODE")
    private String code;
    @TableField("PARENT_ID")
    private String parentId;
    @TableField("CENTER")
    private String center;
    @TableField("OWNER")
    private String owner;
    @TableField("VERSION_ID")
    private String versionId;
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
    @TableField("DATA")
    private String data;

}
