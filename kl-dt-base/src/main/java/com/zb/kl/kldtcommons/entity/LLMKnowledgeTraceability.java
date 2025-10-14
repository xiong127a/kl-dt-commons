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
@TableName("LLM_KNOWLEDGE_TRACEABILITY")
public class LLMKnowledgeTraceability {
    @TableId("ID")
    private String id;
    @TableField("ENTITY_CODE")
    private String entityCode;
    @TableField("TWIN_CODE")
    private String twinCode;
    @TableField("USER_ID")
    private String userId;
    @TableField("SESSION_ID")
    private String sessionId;
    //任务ID
    @TableField("TASK_ID")
    private String taskId;
    //用户问题
    @TableField("USER_QUESTION")
    private String userQuestion;
    //知识溯源信息
    @TableField("TRACEABILITY")
    private String traceability;

    @JsonFormat(pattern = DatePattern.NORM_DATETIME_PATTERN, timezone = "Asia/Shanghai")
    @TableField("CREATE_TIME")
    private Date createTime;
    @JsonFormat(pattern = DatePattern.NORM_DATETIME_PATTERN, timezone = "Asia/Shanghai")
    @TableField("UPDATE_TIME")
    private Date updateTime;
}
