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
 * @CreateTime: 2025-07-21  14:07
 * @Description: TODO
 */
@Getter
@Setter
@Accessors(chain = true)
@TableName("zeebe_service_task_result")
public class ZeebeServiceTaskResult {
    /**
     * 实体id
     */
    @TableId("id")
    private String id;

    /**
     * BPMN 中定义的任务节点 ID（Element ID）
     */
    @TableField("element_id")
    private String elementId;

    /**
     * 流程实例 ID
     */
    @TableField("process_instance_key")
    private String processInstanceKey;

    /**
     * 自定义头信息
     */
    @TableField("headers")
    private String headers;

    /**
     * 变量信息
     */
    @TableField("variables")
    private String variables;

    /**
     * 任务结果
     */
    @TableField("task_result")
    private String taskResult;

    @TableField("CREATE_TIME")
    @JsonFormat(pattern = DatePattern.NORM_DATETIME_PATTERN, timezone = "Asia/Shanghai")
    private Date createTime;
}
