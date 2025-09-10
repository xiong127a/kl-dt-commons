package com.zb.kl.kldtcommons.common;

/**
 * @author: guo hao
 * @date: 2024/2/27 11:39
 * @description: constant
 */
public class Constant {

    public static final String SIGN_0 = ":";
    public static final String SIGN_1 = "//";
    //redis,存储初始化后的孪生体服务所在机器IP
    public static final String DT_GATEWAY_CLUSTER = "dt_gateway_cluster_";
    /**
     * 已创建孪生体实体code
     */
    public static final String DIGITAL_TWIN_ENTITY_CODE = "ENTITY:CODE";
    /**
     * 已创建孪生体code
     */
    public static final String DIGITAL_TWIN_CREATED_CODE = "TWIN:CODE";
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
    public static final String ENTITY_MAPPING_PRE = "ENTITY:DATA:MAPPING:";
    /**
     * 孪生体 实体code-实体基本信息映射关系
     */
    public static final String ENTITY_BASE_INFO_PRE = "ENTITY:BASE:INFO:";
    /**
     * 孪生体 孪生体code-所在节点映射关系
     */
    public static final String DIGITAL_TWIN = "DIGITAL:TWIN:";
    /**
     * 数据源 数数据源实例id-所在节点映射关系
     */
    public static final String DATASOURCE_INSTANCE = "DATASOURCE:";
    /**
     * 数据源定义信息
     */
    public static final String DIGITAL_SYSTEM = "DIGITAL:SYSTEM:";
    /**
     * 公共领域code
     */
    public static final String PUBLIC_DOMAIN_CODE = "public_domain_code";

    //kl-dt-engine成功状态为100000，不是0
    public static final Integer ENGINE_SUCCESS_CODE = 100000;

    // 属性值更改事件
    public static final String DIGITAL_TWIN_ANY_PROPERTY_EVENT = "EVENT_digitalTwinAnyProperty";
    // 属性值更改事件
    public static final String DIGITAL_TWIN_PROPERTY_CHANGE_EVENT = "EVENT_digitalTwinPropertyChange";
    // 属性值更新事件
    public static final String DIGITAL_TWIN_PROPERTY_UPDATE_EVENT = "EVENT_digitalTwinPropertyUpdate";
    // 孪生体上下线事件
    public static final String DIGITAL_TWIN_ONLINE_OFFLINE_EVENT = "EVENT_digitalTwinOnLineOffLine";
    // 孪生体实体关系变化事件
    public static final String DIGITAL_TWIN_RELATION_CHANGE_EVENT = "EVENT_digitalTwinRelationChange";
    // 孪生体实体服务事件
    public static final String DIGITAL_TWIN_ENTITY_SERVICE_EVENT = "EVENT_digitalTwinEntityService";
    // 孪生体实体生命周期事件
    public static final String DIGITAL_TWIN_ENTITY_LIFE_CYCLE_EVENT = "EVENT_digitalTwinEntityLifeCycle";

    // 孪生体实体事件
    public static final String ORGANIZATION_SUBENTITY_CHANGED_EVENT = "EVENT_addOrgEntity";

    public static final String ORGANIZATION = "DT_organization";

    public static final String REF_entity_belong_org = "REF_entity_belong_org";
    public static final String REF_org_include_entity = "REF_org_include_entity";

    public static final String addOrganizationEntity = "addOrganizationEntity";
    public static final String updateOrganizationEntity = "updateOrganizationEntity";

    public static final String DOLPHIN_IP = "192.168.6.104";
    //存活引擎节点缓存key
    public static final String ALIVE_ENGINE_NODE_IP = "ALIVE_ENGINE_NODE";

    //引擎异步向网关发送数据时,使用事件
    public static final String GATEWAY_CALLBACK_EVENT = "gatewayCallBack";
    public static final String KNOWLEDGEBASE_ITEM_CREATE_EVENT = "EVENT_knowledgeBase_item_create_event";
    public static final String KNOWLEDGEBASE_GAIN_COMPLETED_EVENT = "EVENT_knowledgeBase_gain_completed_event";
    public static final String KNOWLEDGEBASE_ITEM_DELETE_EVENT = "EVENT_knowledgeBase_item_delete_event";
    public static final String KNOWLEDGEBASE_ITEM_UPDATE_EVENT = "EVENT_knowledgeBase_item_update_event";

    private Constant() {
        throw new IllegalStateException("Utility class");
    }

}
