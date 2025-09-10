package com.zb.kl.kldtskeleton.managers;

import com.zb.kl.kldtmetadata.metadata.DigitalSystemDefinition;
import com.zb.kl.kldtskeleton.digital_system.definition.DigitalSystem;
import com.zb.kl.kldtskeleton.utils.SpringContextUtil;
import lombok.extern.slf4j.Slf4j;

import java.util.Map;


/**
 * @date 2024/2/5 14:28
 * @author chenghuikang
 * @version 1.0
 * @description 数字系统管理器
 **/

@Slf4j
public class DigitalSystemManager extends BaseManager<DigitalSystem<?, ?>, DigitalSystemDefinition> {
    private final DigitalSystemCollection digitalSystemCollection = SpringContextUtil.getBean(DigitalSystemCollection.class);

    private static volatile DigitalSystemManager SINGLETON;

    public static DigitalSystemManager getInstance() {
        if (null == SINGLETON) {
            synchronized (DigitalSystemManager.class) {
                if (null == SINGLETON) {
                    SINGLETON = new DigitalSystemManager();
                }
            }
        }

        return SINGLETON;
    }

    @Override
    public DigitalSystem<?, ?> fromDocument(DigitalSystemDefinition definition) throws Exception {
        if (null == definition) {
            throw new Exception("Invalid document for create Digital system. document can't be null.");
        }

        return DigitalSystem.fromDocument(definition);
    }

    @Override
    public void createEntity(DigitalSystem<?, ?> entity) throws Exception {
        //此处使用数字系统id作为唯一key，因为同一类型的连接可能有多个，如KAFKA连接可能有多个,topic不一样
        digitalSystemCollection.put(entity.getId(), entity);
    }

    @Override
    public DigitalSystem<?, ?> getEntity(String entityKey) {
        return digitalSystemCollection.get(entityKey);
    }

    @Override
    public Map<String, DigitalSystem<?, ?>> getEntityCollection() {
        return digitalSystemCollection;
    }
}
