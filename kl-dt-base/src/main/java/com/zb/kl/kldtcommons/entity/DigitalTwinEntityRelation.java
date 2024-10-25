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
 * @CreateTime: 2024-10-24  17:13
 * @Description: TODO
 */
@Getter
@Setter
@Accessors(chain = true)
@TableName("digital_twin_entity_relation")
public class DigitalTwinEntityRelation {
    /**
     * 孪生体实体id
     */
    @TableId("id")
    private String id;

    /**
     * 孪生体实体code
     */
    @TableField("entity_code")
    private String entityCode;

    /**
     * 能力code
     */
    @TableField("ability_code")
    private String abilityCode;

    /**
     * 组织实体Id
     */
    @TableField("organization_id")
    private String organizationId;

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

    public String toString() {
        return "DigitalTwinEntityRelation{" +
                "id = " + id +
                ", entityCode = " + entityCode +
                ", abilityCode = " + abilityCode +
                ", organizationId = " + organizationId +
                ", createTime = " + createTime +
                ", updateTime = " + updateTime +
                "}";
    }
}
