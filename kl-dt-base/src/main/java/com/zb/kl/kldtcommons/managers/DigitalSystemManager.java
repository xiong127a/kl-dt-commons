package com.zb.kl.kldtcommons.managers;

import com.zb.kl.kldtcommons.digital_system.definition.DigitalSystem;
import com.zb.kl.kldtcommons.metadata.DigitalSystemDefinition;
import lombok.extern.slf4j.Slf4j;


/**
 * @date 2024/2/5 14:28
 * @author chenghuikang
 * @version 1.0
 * @description 数字系统管理器
 **/

@Slf4j
public class DigitalSystemManager extends BaseManager<DigitalSystem, DigitalSystemDefinition> {

    private static final class DigitalSystemManagerHolder {
        static final DigitalSystemManager DIGITAL_SYSTEM_MANAGER = new DigitalSystemManager();
    }

    public static DigitalSystemManager getInstance() {
        return DigitalSystemManagerHolder.DIGITAL_SYSTEM_MANAGER;
    }

    @Override
    public DigitalSystem fromDocument(DigitalSystemDefinition definition) throws Exception{
        if (null == definition) {
            throw new Exception("Invalid document for create Digital system. document can't be null.");
        }

        return DigitalSystem.fromDocument(definition);
    }

    @Override
    public void createEntity(DigitalSystem entity) throws Exception {
        //todo 将code放入管理器中
        entityCollections.put(entity.getId(),entity);
        entityCollections.put(entity.getDigitalSystemCode(),entity);

    }
}
