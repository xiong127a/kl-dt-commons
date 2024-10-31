package com.zb.kl.kldtskeleton.utils;

import com.zb.kl.kldtskeleton.entity.LocalStoreInfo;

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
    }

    public static boolean isIntact() {

        if (null == THREAD_LOCAL.get()) {
            return false;
        }

        return getLocalStoreInfo().isIntact();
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
    }

    public static String getEntityDataId() {
        return THREAD_LOCAL.get().getEntityDataId();
    }

    public static void setEntityDataId(String entityDataId) {
        getLocalStoreInfo().setEntityDataId(entityDataId);
    }

    public static String getTwinCode() {
        return THREAD_LOCAL.get().getTwinCode();
    }

    public static void setTwinCode(String twinCode) {
        getLocalStoreInfo().setTwinCode(twinCode);
    }

    public static String getAbilityCode() {
        return getLocalStoreInfo() != null ? getLocalStoreInfo().getAbilityCode() : null;
    }

    public static void setAbilityCode(String abilityCode) {
        getLocalStoreInfo().setAbilityCode(abilityCode);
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
