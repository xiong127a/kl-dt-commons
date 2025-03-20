package com.zb.kl.kldtcommons.entity;

import cn.hutool.core.date.DatePattern;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.Date;

/**
 * <p>
 * magic agent智能体工具集
 * </p>
 *
 */
@Getter
@Setter
@Accessors(chain = true)
@TableName(value = "MAGIC_AGENT_USER_TOOLS")
@ApiModel(value = "magic agent智能体工具集", description = "magic agent智能体工具集")
public class MagicAgentUserTools implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键id
     */
    @ApiModelProperty("主键id")
    @TableId("ID")
    private String id;

    /**
     * 用户id
     */
    @ApiModelProperty("用户id")
    @TableField("USER_ID")
    private String userId;

    /**
     * 创建时间
     */
    @ApiModelProperty("创建时间")
    @TableField(value = "CREATE_TIME")
    @JsonFormat(pattern = DatePattern.NORM_DATETIME_PATTERN, timezone = "Asia/Shanghai")
    private Date createTime;

    /**
     * 工具类型
     */
    @ApiModelProperty("工具类型:1-内置;2-自定义")
    @TableField("TOOL_TYPE")
    private String toolType;

    /**
     * 工具code
     */
    @ApiModelProperty("工具code,自定义,唯一")
    @TableField("TOOL_CODE")
    private String toolCode;

    /**
     * 工具id
     */
    @ApiModelProperty("工具id")
    @TableField("TOOLS_ID")
    private String toolsId;

    /**
     * 工具名称
     */
    @ApiModelProperty("工具名称")
    @TableField("TOOLS_NAME")
    private String toolsName;

    /**
     * 工具描述
     */
    @ApiModelProperty("工具描述")
    @TableField("TOOLS_DESC")
    private String toolsDesc;

    /**
     * 状态
     */
    @ApiModelProperty("工具状态:0-禁用;1-启用")
    @TableField("TOOL_STATE")
    private String toolState;

    /**
     * 工具类别
     */
    @ApiModelProperty("工具类别,Word,Excel,Ppt")
    @TableField("TOOLS_CATEGORY")
    private String toolsCategory;

}

