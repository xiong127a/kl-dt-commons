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
    @TableField("twin_id")
    private String twinId;

    /**
     * 孪生体code
     */
    @TableField("twin_code")
    private String twinCode;

    /**
     * 孪生体Name
     */
    @TableField("twin_name")
    private String twinName;

    /**
     * 实体类型 1-组织实体;2-孪生体实体;
     */
    @TableField("entity_type")
    private Integer entityType;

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
     * 是否删除: 0-未删除;1-删除;
     */
    @TableField("DELETE_FLAG")
    private Integer deleteFlag;

    /**
     * 管理中心标识 0-非管理中心;1-管理中心
     */
    @TableField("manage_center_flag")
    private Integer manageCenterFlag;

    /**
     * 关系code
     */
    @TableField("relation_code")
    private String relationCode;

    /**
     * 关系名称
     */
    @TableField("relation_name")
    private String relationName;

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

    @TableField("USER_ID")
    private String userId;


    @TableField(exist = false)
    private String entityCodeWhere;

    @TableField(exist = false)
    private String imageUrl;

    /**
     * 审核状态  1-未审核; 2-已审核; 3-相似;
     */
    @TableField("audit")
    private Integer audit;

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
