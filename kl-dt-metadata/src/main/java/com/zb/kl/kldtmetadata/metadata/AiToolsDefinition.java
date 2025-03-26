package com.zb.kl.kldtmetadata.metadata;

import com.alibaba.fastjson.JSON;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.zb.kl.kldtmetadata.types.ModelType;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.List;


/**
 * AI工具定义
 *
 */
@Slf4j
@Data
@ToString(callSuper = true)
@EqualsAndHashCode(callSuper = true)
public class AiToolsDefinition extends BaseModelDefinition {

    private String category;

    @JsonIgnore
    private String className;

    private List<AiToolsServiceDefinition> aiToolsServices = new ArrayList<>();

    public static AiToolsDefinition from(String text) {
        return JSON.parseObject(text, AiToolsDefinition.class);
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
