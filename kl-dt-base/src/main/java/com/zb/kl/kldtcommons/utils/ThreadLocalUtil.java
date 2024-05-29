package com.zb.kl.kldtcommons.utils;

import com.zb.kl.kldtcommons.entity.LocalStoreInfo;

/**
 * @date 2024/3/11 17:18
 * @author chenghuikang
 * @version 1.0
 * @description
 **/
public class ThreadLocalUtil {
    private static final ThreadLocal<LocalStoreInfo> THREAD_LOCAL = new ThreadLocal<>();

    public static void setLocalStoreInfo(LocalStoreInfo localStoreInfo){
        THREAD_LOCAL.set(localStoreInfo);
    }

    public static LocalStoreInfo getLocalStoreInfo(){
        return THREAD_LOCAL.get();
    }

    public static String getEntityId(){
        return THREAD_LOCAL.get().getEntityId();
    }

    public static void setEntityId(String entityId){
        getLocalStoreInfo().setEntityId(entityId);
    }

    public static String getDigitalTwinPropertyName(){
        return getLocalStoreInfo().getDigitalTwinPropertyName();
    }

    public static void setDigitalTwinPropertyName(String digitalTwinPropertyName){
        getLocalStoreInfo().setDigitalTwinPropertyName(digitalTwinPropertyName);
    }

    public static String getDigitalName(){
        return getLocalStoreInfo().getDigitalTwinName();
    }

    public static String getDigitalNameAndEntityId(){
        return getLocalStoreInfo().getDigitalTwinName() + ":" + getLocalStoreInfo().getEntityId();
    }

    public static String getAbilityCenterCode(){
        return getLocalStoreInfo() != null ? getLocalStoreInfo().getAbilityCenterCode() : null;
    }

    public static void setAbilityCenterCode(String abilityCenterCode){
        getLocalStoreInfo().setAbilityCenterCode(abilityCenterCode);
    }
    public static void clear(){
        THREAD_LOCAL.remove();
    }
}
