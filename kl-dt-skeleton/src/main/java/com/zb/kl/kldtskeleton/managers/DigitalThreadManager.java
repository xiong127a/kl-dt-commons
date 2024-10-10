package com.zb.kl.kldtskeleton.managers;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.zb.kl.kldtcommons.common.exceptions.CommonException;
import com.zb.kl.kldtskeleton.entity.DigitalThreadEntity2;
import lombok.extern.slf4j.Slf4j;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @date 2024/10/9 15:52
 * @author chenghuikang
 * @version 1.0
 * @description
 **/

@Slf4j
public class DigitalThreadManager {
    private static volatile DigitalThreadManager SINGLETON;

    public static DigitalThreadManager getInstance() {
        if (null == SINGLETON) {
            synchronized (DigitalThreadManager.class) {
                if (null == SINGLETON) {
                    SINGLETON = new DigitalThreadManager();
                }
            }
        }

        return SINGLETON;
    }

    private final Map<String, DigitalThreadEntity2> entityCollections = new ConcurrentHashMap<>();

    private final ObjectMapper objectMapper = new ObjectMapper();

    public void createEntity(DigitalThreadEntity2 digitalThread) {
        entityCollections.put("#" + digitalThread.getCode(), digitalThread);
    }

    public void removeEntity(String digitalThreadCode) throws JsonProcessingException {
        if (!entityCollections.containsKey(digitalThreadCode)) {
            log.error("Collection[entityCollection={}] not contains this digitalThreadCode[digitalThreadCode={}].",
                    objectMapper.writeValueAsString(entityCollections), digitalThreadCode);

            throw CommonException.error(String.format("Collection[entityCollection=%s] not contains this digitalThreadCode[digitalThreadCode=%s].",
                    objectMapper.writeValueAsString(entityCollections), digitalThreadCode));
        }

        entityCollections.remove(digitalThreadCode);
    }

    public Map<String, DigitalThreadEntity2> getEntityCollection() {
        return entityCollections;
    }
}
