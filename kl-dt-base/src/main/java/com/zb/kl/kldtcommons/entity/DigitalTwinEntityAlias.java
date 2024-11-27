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
 * @date 2024/11/26 15:58
 * @author wyt
 * @version 1.0
 * @description 实体别名
 **/

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@TableName("digital_twin_entity_alias")
public class DigitalTwinEntityAlias {
    /**
     * 孪生体实体别名id
     */
    @TableId("id")
    private String id;

    /**
     * 孪生体实体id
     */
    @TableField("entity_id")
    private String entityId;

    /**
     * 孪生体实体code
     */
    @TableField("entity_code")
    private String entityCode;
    /**
     * 孪生体实体名称
     */
    @TableField("entity_name")
    private String entityName;

    /**
     * 孪生体id
     */
    @TableField("alias")
    private String alias;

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