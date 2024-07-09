package com.zb.kl.kldtmetadata.metadata;

import com.alibaba.fastjson.JSON;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.zb.kl.kldtmetadata.types.ModelType;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import lombok.extern.slf4j.Slf4j;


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

    public static ResourceDefinition from(String text) {
        return JSON.parseObject(text, ResourceDefinition.class);
    }

    @Override
    public ModelType getModelType() {
        return ModelType.Resource;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

}
