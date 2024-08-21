package com.zb.kl.kldtskeleton.managers;

import com.zb.kl.kldtmetadata.metadata.DigitalSystemDefinition;
import com.zb.kl.kldtskeleton.digital_system.definition.DigitalSystem;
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
    public DigitalSystem fromDocument(DigitalSystemDefinition definition) throws Exception {
        if (null == definition) {
            throw new Exception("Invalid document for create Digital system. document can't be null.");
        }

        return DigitalSystem.fromDocument(definition);
    }

    @Override
    public void createEntity(DigitalSystem entity) throws Exception {
        //此处使用数字系统id作为唯一key，因为同一类型的连接可能有多个，如KAFKA连接可能有多个,topic不一样
        entityCollections.put(entity.getId(), entity);
    }
}
