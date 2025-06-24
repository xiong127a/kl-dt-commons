package com.zb.kl.kldtcommons.entity;

import cn.hutool.core.date.DatePattern;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.Accessors;
import lombok.experimental.SuperBuilder;

import java.io.Serializable;
import java.util.Date;

/**
 * <p>
 * 功能分解任务表
 * </p>
 *
 */
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@Getter
@Setter
@Accessors(chain = true)
@TableName(value = "MAGIC_AGENT_TASK_TOOLS")
@Schema(title = "软件功能分解任务表", description = "软件功能分解任务表")
public class MagicAgentTaskTools implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键id
     */
    @Schema(description = "主键id")
    @TableId("ID")
    private String id;

    /**
     * 用户id
     */
    @Schema(description = "用户id")
    @TableField("USER_ID")
    private String userId;

    /**
     * ENTITY_CODE
     */
    @Schema(description = "实体code")
    @TableField("ENTITY_CODE")
    private String entityCode;

    /**
     * 创建时间
     */
    @Schema(description = "创建时间")
    @TableField(value = "CREATE_TIME")
    @JsonFormat(pattern = DatePattern.NORM_DATETIME_PATTERN, timezone = "Asia/Shanghai")
    private Date createTime;

    /**
     * 更新时间
     */
    @Schema(description = "更新时间")
    @TableField(value = "UPDATE_TIME")
    @JsonFormat(pattern = DatePattern.NORM_DATETIME_PATTERN, timezone = "Asia/Shanghai")
    private Date updateTime;

    /**
     * 服务类型
     */
    @Schema(description = "服务类型：1-本地服务/边缘服务，2-远程服务，3-通用服务")
    @TableField("SERVICE_TYPE")
    private String serviceType;

    /**
     * 工具code
     */
    @Schema(description = "工具code,自定义,唯一")
    @TableField("TOOL_CODE")
    private String toolCode;

    /**
     * 工具id
     */
    @Schema(description = "工具id")
    @TableField("TOOL_ID")
    private String toolId;

    /**
     * 工具名称
     */
    @Schema(description = "工具名称")
    @TableField("TOOL_NAME")
    private String toolName;

    /**
     * log日志绝对路径
     */
    @Schema(description = "log日志绝对路径")
    @TableField("FILE_PATH")
    private String filePath;

    /**
     * minio上log日志路径
     */
    @Schema(description = "minio上log日志路径")
    @TableField("MINIO_FILE_PATH")
    private String minioFilePath;

    /**
     * 工具描述
     */
    @Schema(description = "工具描述")
    @TableField("TOOL_DESC")
    private String toolDesc;

    /**
     * 工具参数
     */
    @Schema(description = "工具参数")
    @TableField("TOOL_PARMS")
    private String toolParms;

    /**
     * 工具类别
     */
    @Schema(description = "工具类别,Word,Excel,Ppt")
    @TableField("TOOL_CATEGORY")
    private String toolCategory;

    /**
     * 状态
     */
    @Schema(description = "工具状态:0-禁用;1-启用")
    @TableField("TOOL_STATE")
    private String toolState;

    /**
     * 状态
     */
    @Schema(description = "任务状态:1-分解中;2-已完成;3-失败")
    @TableField("TASK_STATE")
    private String taskState;

    /**
     * 执行结果
     */
    @Schema(description = "执行结果")
    @TableField("RESULT")
    private String result;

    /**
     * 任务分解线程id
     */
    @Schema(description = "任务分解线程id,用于取消执行中的任务")
    @TableField("THREAD_ID")
    private String threadId;

}

