package com.zb.kl.kldtcommons.common;

/**
 * @author: guo hao
 * @date: 2024/2/27 11:39
 * @description: constant
 */
public class Constant {

    private Constant() {
        throw new IllegalStateException("Utility class");
    }

    public static final String SIGN_0 = ":";

    public static final String SIGN_1 = "//";

    public static final String MODEL_TYPE = "modelType";

    public static final String ASPECT_MODEL = "AspectModel";

    public static final String DIGITAL_TWIN = "DigitalTwin";

    //redis,存储初始化后的孪生体服务所在机器IP
    public static final String DT_GATEWAY_CLUSTER = "dt_gateway_cluster_";

    /**
     * 已创建孪生体实体code
     */
    public static final String DIGITAL_TWIN_ENTITY_CODE = "DIGITAL:TWIN:ENTITY:CODE";

    /**
     * 已创建孪生体code
     */
    public static final String DIGITAL_TWIN_CREATED_CODE = "DIGITAL:TWIN:CREATED:CODE";

    /**
     * 孪生体更新时刘成使用数据
     */
    public static final String DIGITAL_TWIN_UPDATE = "update_";

    /**
     * 孪生体实体数据redis前缀
     */
    public static final String DIGITAL_TWIN_ENTITY_PRE = "ENTITY:DATA:";

    /**
     *服务关联的孪生体、属性面、属性
     */
    public static final String RULE_PROPERTY_RELATION = "rule_property_relation_";

    /**
     * 孪生体关联实体信息前缀
     */
    public static final String RELATION_ENTITY_PRE = "ENTITY:RELATION:";

    /**
     * 孪生体 实体code-数据code映射关系
     */
    public static final String RELATION_ENTITY_MAPPING_PRE = "ENTITY:DATA:MAPPING:";

    /**
     * 孪生体 定义
     */
    public static final String DEFINITION_CODE = "DEFINITION:CODE:";

    //kl-dt-engine成功状态为100000，不是0
    public static final Integer ENGINE_SUCCESS_CODE = 100000;

}
