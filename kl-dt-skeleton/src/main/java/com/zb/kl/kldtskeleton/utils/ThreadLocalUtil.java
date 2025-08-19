package com.zb.kl.kldtskeleton.utils;

import com.zb.kl.kldtskeleton.entity.LocalStoreInfo;
import org.slf4j.MDC;

import java.util.HashMap;
import java.util.Map;

/**
 * @date 2024/3/11 17:18
 * @author chenghuikang
 * @version 1.0
 * @description
 **/
public class ThreadLocalUtil {
    private static final ThreadLocal<LocalStoreInfo> THREAD_LOCAL = new ThreadLocal<>();

    public static LocalStoreInfo getLocalStoreInfo() {
        return THREAD_LOCAL.get();
    }

    public static void setLocalStoreInfo(LocalStoreInfo localStoreInfo) {
        THREAD_LOCAL.set(localStoreInfo);

        // MDC中设置参数
        if (null != localStoreInfo.getAbilityCode() && !localStoreInfo.getAbilityCode().isEmpty()) {
            MDC.put("abilityCode", localStoreInfo.getAbilityCode());
        }
        if (null != localStoreInfo.getTwinCode() && !localStoreInfo.getTwinCode().isEmpty()) {
            MDC.put("twinCode", localStoreInfo.getTwinCode());
        }
        if (null != localStoreInfo.getEntityCode() && !localStoreInfo.getEntityCode().isEmpty()) {
            MDC.put("entityCode", localStoreInfo.getEntityCode());
        }
        if (null != localStoreInfo.getServiceCode() && !localStoreInfo.getServiceCode().isEmpty()) {
            MDC.put("serviceCode", localStoreInfo.getServiceCode());
        }
        if (null != localStoreInfo.getSessionId() && !localStoreInfo.getSessionId().isEmpty()) {
            MDC.put("sessionId", localStoreInfo.getSessionId());
        }
        if (null != localStoreInfo.getGatewayUrl() && !localStoreInfo.getGatewayUrl().isEmpty()) {
            MDC.put("gatewayUrl", localStoreInfo.getGatewayUrl());
        }
    }

    public static boolean isIntact() {

        if (null == THREAD_LOCAL.get()) {
            return false;
        }

        return getLocalStoreInfo().isIntact();
    }

    public static boolean hasAbilityCode() {

        if (null == THREAD_LOCAL.get()) {
            return false;
        }

        return getLocalStoreInfo().hasAbilityCode();
    }

    public static boolean hasEntityCode() {

        if (null == THREAD_LOCAL.get()) {
            return false;
        }

        return getLocalStoreInfo().hasEntityCode();
    }

    public static boolean isDigitalTwinInfoIntact() {

        if (null == THREAD_LOCAL.get()) {
            return false;
        }

        return getLocalStoreInfo().isDigitalTwinInfoIntact();
    }

    public static String getEntityCode() {
        return THREAD_LOCAL.get() != null ? THREAD_LOCAL.get().getEntityCode() : null;
    }

    public static void setEntityCode(String entityCode) {
        getLocalStoreInfo().setEntityCode(entityCode);
        if (null != entityCode && !entityCode.isEmpty()) {
            MDC.put("entityCode", entityCode);
        }
    }

    public static String getEntityDataId() {
        return THREAD_LOCAL.get().getEntityDataId();
    }

    public static String getTwinCode() {
        return THREAD_LOCAL.get().getTwinCode();
    }

    public static void setTwinCode(String twinCode) {
        getLocalStoreInfo().setTwinCode(twinCode);

        if (null != twinCode && !twinCode.isEmpty()) {
            MDC.put("twinCode", twinCode);
        }
    }

    public static String getAbilityCode() {
        return getLocalStoreInfo() != null ? getLocalStoreInfo().getAbilityCode() : null;
    }

    public static void setAbilityCode(String abilityCode) {
        getLocalStoreInfo().setAbilityCode(abilityCode);

        if (null != abilityCode && !abilityCode.isEmpty()) {
            MDC.put("abilityCode", abilityCode);
        }
    }

    public static String getSessionId() {
        return getLocalStoreInfo() != null ? getLocalStoreInfo().getSessionId() : null;
    }

    public static void setSessionId(String sessionId) {
        getLocalStoreInfo().setAbilityCode(sessionId);

        if (null != sessionId && !sessionId.isEmpty()) {
            MDC.put("sessionId", sessionId);
        }
    }

    public static String getGatewayUrl() {
        return getLocalStoreInfo() != null ? getLocalStoreInfo().getGatewayUrl() : null;
    }

    public static void setGatewayUrl(String gatewayUrl) {
        getLocalStoreInfo().setGatewayUrl(gatewayUrl);

        if (null != gatewayUrl && !gatewayUrl.isEmpty()) {
            MDC.put("gatewayUrl", gatewayUrl);
        }
    }

    public static void setExtraInfo(String key, Object value) {
        Map<String, Object> extraInfo = getLocalStoreInfo().getExtraInfo();
        if (extraInfo == null) {
            extraInfo = new HashMap<>();
        }
        extraInfo.put(key, value);
        getLocalStoreInfo().setExtraInfo(extraInfo);
    }

    public static Object getExtraInfo(String key) {
        return getLocalStoreInfo().getExtraInfo() != null ? getLocalStoreInfo().getExtraInfo().get(key) : null;
    }

    public static void clear() {
        THREAD_LOCAL.remove();
    }

    public static String print() {
        if (null == getLocalStoreInfo()) {
            return "";
        }

        return getLocalStoreInfo().toString();
    }
}
