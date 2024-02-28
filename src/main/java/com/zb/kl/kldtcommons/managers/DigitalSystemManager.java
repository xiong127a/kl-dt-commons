package com.zb.kl.kldtcommons.managers;

import com.zb.kl.kldtcommons.common.exceptions.CommonException;
import com.zb.kl.kldtcommons.digital_system.definition.DigitalSystem;
import com.zb.kl.kldtcommons.digital_system.definition.DigitalSystemConnParam;
import com.zb.kl.kldtcommons.metadata.DigitalSystemDefinition;
import lombok.extern.slf4j.Slf4j;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @date 2024/2/5 14:28
 * @author chenghuikang
 * @version 1.0
 * @description 数字系统管理器
 **/

@Slf4j
public class DigitalSystemManager extends BaseManager<DigitalSystem, DigitalSystemDefinition> {
    private final Map<String, DigitalSystem<DigitalSystemConnParam>> entityCollections = new ConcurrentHashMap<>();

    private static final class DigitalSystemManagerHolder {
        static final DigitalSystemManager DIGITAL_SYSTEM_MANAGER = new DigitalSystemManager();
    }

    public static DigitalSystemManager getInstance() {
        return DigitalSystemManagerHolder.DIGITAL_SYSTEM_MANAGER;
    }

    @Override
    public DigitalSystem fromDocument(DigitalSystemDefinition definition) {
        return DigitalSystem.fromDocument(definition);
    }

    @Override
    protected void createEntityReally(DigitalSystem digitalSystem) {
        entityCollections.put(digitalSystem.getDigitalSystemCode(), digitalSystem);
    }

    @Override
    protected DigitalSystem getEntityReally(DigitalSystem digitalSystem) {
        return entityCollections.get(digitalSystem.getDigitalSystemCode());
    }

    @Override
    protected void deleteEntityReally(DigitalSystem digitalSystem) {
        checkInputParam(digitalSystem);

        if (!hasEntityReally(digitalSystem)) {
            log.error("DigitalSystemManager not exist digitalSystem code {}", digitalSystem.getClass());

            return;
        }

        entityCollections.remove(digitalSystem.getDigitalSystemCode());
    }

    @Override
    protected void updateEntityReally(DigitalSystem digitalSystem) {
        createEntityReally(digitalSystem);
    }

    @Override
    protected boolean hasEntityReally(DigitalSystem digitalSystem) {
        checkInputParam(digitalSystem);

        return entityCollections.containsKey(digitalSystem.getDigitalSystemCode());
    }

    private void checkInputParam(DigitalSystem digitalSystem) {
        if (digitalSystem.getDigitalSystemCode() == null) {
            log.error("digitalSystemCode not be blank !");

            throw CommonException.error("digitalSystemCode not be blank !");
        }
    }
}
