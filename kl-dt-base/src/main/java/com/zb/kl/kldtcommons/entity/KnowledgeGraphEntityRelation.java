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
 * @CreateTime: 2025-03-18  18:06
 * @Description: TODO
 */
@Getter
@Setter
@Accessors(chain = true)
@TableName("KNOWLEDGE_GRAPH_ENTITY_RELATION")
public class KnowledgeGraphEntityRelation {
    @TableId("ID")
    private String id;
    @TableField("ABILITY_CODE")
    private String abilityCode;
    @TableField("TWIN_CODE")
    private String twinCode;
    @TableField("ENTITY_CODE")
    private String entityCode;
    @TableField("ENTITY_RELATION")
    private String entityRelation;
    @JsonFormat(pattern = DatePattern.NORM_DATETIME_PATTERN, timezone = "Asia/Shanghai")
    @TableField("CREATE_TIME")
    private Date createTime;
    @JsonFormat(pattern = DatePattern.NORM_DATETIME_PATTERN, timezone = "Asia/Shanghai")
    @TableField("UPDATE_TIME")
    private Date updateTime;
}
