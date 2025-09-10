package com.zb.kl.kldtskeleton.utils;

import com.zb.kl.kldtcommons.common.Constant;
import com.zb.kl.kldtcommons.utils.response.Response;

import java.util.List;
import java.util.Map;

/**
 * @date 2025/6/27 17:03
 * @author chenghuikang
 * @version 1.0
 * @description
 **/
public class ParamsVerifyUtil {
    // 添加实体服务
    public static final List<String> ADD_TWIN_ENTITY_SERVICES = List.of("addTwinEntity", "addOrganizationEntity");
    // 是否存在实体服务
    public static final String HAS_TWIN_ENTITY_SERVICE = "hasTwinEntity";
    public static final List<String> ABILITY_CODE_REQUIRED_SERVICES = List.of("addOrganizationEntity", "getRelationEntityCode", "addTwinEntity",
            "SetPropertyValue", "setPropertyValues", "getIntPropertyValue", "getDouPropertyValue", "getFloPropertyValue", "getAspectPropertiesValueHis", "getPropertiesValueHis",
            "getAspectValues", "getAllValues", "filter", "count", "dataQueryList", "addDataTable", "fireEvent");
    // 实体编码为必填参数的服务集合
    public static final List<String> ENTITY_CODE_REQUIRED_SERVICES = List.of("addOrganizationEntity", "updateOrganizationEntity", "listAllTools",
            "getConfigurationData", "setConfigurationData", "setRelationEntityCode", "removeRelationEntityCode", "getRelationEntityCode",
            "saveEntityRelationIntoGraph", "removeEntityRelationFromGraph", "getRelCodeByRelTwinCodeAndRelName", "addTwinEntity", "entityCode",
            "hasTwinEntity", "saveOrUpdateTwinEntityIntoGraph", "removeTwinEntityFromGraph", "getRelaEntitiesFromGraph", "SetPropertyValue",
            "setPropertyValues", "getIntPropertyValue", "getDouPropertyValue", "getFloPropertyValue", "getAspectPropertiesValueHis",
            "getPropertiesValueHis", "getAspectValues", "getAllValues", "dataQueryList", "addDataTable", "dataTableDelete", "fireEvent",
            "getMcpConfig", "executeTaskBlock", "listTools", "executeTool", "executeTask", "checkToolExistsByEntityCodeAndToolName",
            "saveMagicAgentUserTool", "findToolsPageByEntiyCodeAndUserId", "sendMessage", "chatNoStream", "chatNoStreamOrigin", "chatStream",
            "select", "selectPage", "selectBySql", "selectPageBySql", "pageServiceRecords", "listFlightPlanPage", "destroyDatasource",
            "agentCard");


    public static Response<?> verifyTwinCode(Object abilityObj, Object entityCodeObj, String twinCode, IgniteCacheAble igniteCacheAble) {
        if (null == entityCodeObj) {
            return null;
        }
        String baseInfoCacheKey = Constant.ENTITY_BASE_INFO_PRE + entityCodeObj;
        Map<Object, Object> entityBaseInfo = igniteCacheAble.getHashEntries(baseInfoCacheKey);
        if (null == entityBaseInfo) {
            return null;
        }
        if (entityBaseInfo.containsKey("lineage")) {
            List<String> lineage = (List<String>) entityBaseInfo.get("lineage");
            if (null != lineage && !lineage.isEmpty() && !lineage.contains(twinCode)) {
                return Response.failure(String.format("传入的孪生体[twinCode=%s]不在实体所属孪生体血缘链[lineage=%s]", twinCode, lineage));
            }
        }
        if (null == abilityObj) {
            return null;
        }
        if (entityBaseInfo.containsKey("abilityCode") && !abilityObj.equals(entityBaseInfo.get("abilityCode"))) {
            return Response.failure(String.format("传入的能力中心[abilityCode=%s]与该实体所属能力中心[belongAbilityCode=%s]不一致",
                    abilityObj, entityBaseInfo.get("abilityCode")));

        }
        return null;
    }

    public static boolean verifyIntact(String serviceCode) {
        if (ABILITY_CODE_REQUIRED_SERVICES.contains(serviceCode)) {
            return ThreadLocalUtil.hasAbilityCode();
        }
        if (ENTITY_CODE_REQUIRED_SERVICES.contains(serviceCode)) {
            return ThreadLocalUtil.hasEntityCode();
        }
        return true;
    }

}
