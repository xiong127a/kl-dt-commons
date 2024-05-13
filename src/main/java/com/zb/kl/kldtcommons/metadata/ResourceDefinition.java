package com.zb.kl.kldtcommons.metadata;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.zb.kl.kldtcommons.types.ModelType;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;


/**
 * 数字模型定义
 *
 * @author qianyue
 * @since 2024-01-09
 */
@Slf4j
@Data
@ToString(callSuper = true)
@EqualsAndHashCode(callSuper = true)
public class ResourceDefinition extends BaseModelDefinition {

    private String category;

    @JsonIgnore
    private String className;

    @Override
    public ModelType getModelType() {
        return ModelType.Resource;
    }

    public static ResourceDefinition from(String text) {
        return JSON.parseObject(text, ResourceDefinition.class);
    }


    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

}
