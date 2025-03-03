package com.zb.kl.kldtmetadata.types.relation;

import com.zb.kl.kldtmetadata.types.ModelType;

/**
 * 节点父类
 *
 * @author qianyue
 * @since 2024-03-08
 */
public class RNode {

    /**
     * 模型id
     */
    private String id;

    /**
     * 模型名字
     */
    private String code;

    /**
     * 模型类型
     */
    private ModelType modelType;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public ModelType getModelType() {
        return modelType;
    }

    public void setModelType(ModelType modelType) {
        this.modelType = modelType;
    }

    public String alias() {
        return String.format("%s::%s::%s", this.getId(), this.getCode(), this.getModelType().name());
    }

    public static String alias(String id, String code, ModelType modelType) {
        return String.format("%s::%s::%s", id, code, modelType.name());
    }
}
