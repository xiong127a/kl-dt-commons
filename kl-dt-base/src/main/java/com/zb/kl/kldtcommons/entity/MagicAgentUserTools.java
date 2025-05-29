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
 * magic agent智能体工具集
 * </p>
 *
 */
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@Getter
@Setter
@Accessors(chain = true)
@TableName(value = "MAGIC_AGENT_USER_TOOLS")
@Schema(title = "magic agent智能体工具集", description = "magic agent智能体工具集")
public class MagicAgentUserTools implements Serializable {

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
     * 工具类型
     */
    @Schema(description = "工具类型:1-内置;2-自定义")
    @TableField("TOOL_TYPE")
    private String toolType;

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
     * 状态
     */
    @Schema(description = "工具状态:0-禁用;1-启用")
    @TableField("TOOL_STATE")
    private String toolState;

    /**
     * 工具类别
     */
    @Schema(description = "工具类别,Word,Excel,Ppt")
    @TableField("TOOL_CATEGORY")
    private String toolCategory;

}

