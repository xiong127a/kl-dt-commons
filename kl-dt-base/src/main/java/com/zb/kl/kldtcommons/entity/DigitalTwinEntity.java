package com.zb.kl.kldtcommons.entity;

import cn.hutool.core.date.DatePattern;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.zb.kl.kldtcommons.entity.dto.Alias;
import com.zb.kl.kldtcommons.entity.dto.Organization;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.List;

/**
 * @date 2024/3/14 15:37
 * @author chenghuikang
 * @version 1.0
 * @description
 **/

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@TableName("digital_twin_entity")
public class DigitalTwinEntity {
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
     * 孪生体名称
     */
    @TableField("twin_name")
    private String twinName;

    /**
     * 流程code
     */
    @TableField("process_code")
    private String processCode;

    /**
     * 实体id,实体唯一标识
     */
    @TableField("entity_data_id")
    private String entityDataId;

    /**
     * 实体id列名
     */
    @TableField("entity_data_column_name")
    private String entityDataColumnName;

    /**
     * 孪生体属性名称(数字模型在孪生体上属性名称)
     */
    @TableField("twin_prop_name")
    private String twinPropName;

    /**
     * 孪生体能力中心code
     */
    @TableField("ability_code")
    private String abilityCode;

    /**
     * 描述
     */
    @TableField("description")
    private String description;

    /**
     * 图片地址
     */
    @TableField("file_url")
    private String fileUrl;

    /**
     * 组织id
     */
    @TableField("organization_id")
    private String organizationId;

    /**
     * 实体类型 1-组织实体;2-元素实体;3-管理中心实体;4-融合实体;5-实体对齐数据
     */
    @TableField("entity_type")
    private Integer entityType;

    /**
     * 生成方式:1-数据驱动生成;2-用户页面添加;
     */
    @TableField("generate_type")
    private Integer generateType;

    /**
     * 关系code
     */
    @TableField("RELATION_CODE")
    private String relationCode;

    /**
     * 关系code
     */
    @TableField("RELATION_Name")
    private String relationName;

    /**
     * 组织code
     */
    @TableField("ORGANIZATION_CODE")
    private String organizationCode;

    /**
     * 血缘完整路径 例如（/DigitalTwin/DT_CSSW/DT_CSXW）
     */
    @TableField("lineages_path")
    private String lineagesPath;

    @TableField("USER_ID")
    private String userId;

    @TableField("USER_NAME")
    private String userName;

    /**
     * 删除标识: 0-未删除;1-删除;
     */
    @TableField("DELETE_FLAG")
    private Integer deleteFlag;

    /**
     * 审核状态  1-未审核; 2-已审核; 3-已废弃;
     */
    @TableField("audit")
    private Integer audit;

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

    @TableField(exist = false)
    private String imageUrl;

    @TableField(exist = false)
    private String organizationName;
    @TableField(exist = false)
    private List<String> orgIds;
    @TableField(exist = false)
    private List<String> idList;


    @TableField(exist = false)
    private List<Alias> aliasList;
    @TableField(exist = false)
    private Integer manageCenterFlag;
    @TableField(exist = false)
    private List<String> orgNames;
    @TableField(exist = false)
    private List<Organization> orgList;
    @TableField(exist = false)
    private JSONObject settingInfo;
}