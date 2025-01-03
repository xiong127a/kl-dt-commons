package com.zb.kl.kldtskeleton.managers;

import com.zb.kl.kldtcommons.entity.DigitalTwinEntity;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @date 2025/1/3 14:15
 * @author chenghuikang
 * @version 1.0
 * @description
 **/
public class DigitalEntitiesManager {

    private static volatile DigitalEntitiesManager SINGLETON;

    public static DigitalEntitiesManager getInstance() {
        if (null == SINGLETON) {
            synchronized (DigitalEntitiesManager.class) {
                if (null == SINGLETON) {
                    SINGLETON = new DigitalEntitiesManager();
                }
            }
        }

        return SINGLETON;
    }

    private final Map<String, DigitalTwinEntity> entityCollections = new ConcurrentHashMap<>();

    public Map<String, DigitalTwinEntity> getEntityCollection() {
        return entityCollections;
    }

    public void createEntity(DigitalTwinEntity entity) {
        entityCollections.put(entity.getEntityCode(), entity);
    }

    public void remove(String entityCode) {
        entityCollections.remove(entityCode);
    }
}
