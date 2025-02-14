package com.zb.kl.kldtskeleton.managers;

import com.zb.kl.kldtcommons.entity.DigitalTwinEntity;
import com.zb.kl.kldtskeleton.mapper.DigitalTwinEntityMapper;
import com.zb.kl.kldtskeleton.utils.SpringContextUtil;

import java.io.Serial;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @date 2025/2/14 15:36
 * @author chenghuikang
 * @version 1.0
 * @description
 **/
public class DigitalEntityCollection extends ConcurrentHashMap<String, DigitalTwinEntity> {
    @Serial
    private static final long serialVersionUID = 5824559486218942332L;

    private final DigitalTwinEntityMapper digitalTwinEntityMapper = SpringContextUtil.getBean(DigitalTwinEntityMapper.class);

    @Override
    public DigitalTwinEntity get(Object entityCode) {
        for (Entry<String, DigitalTwinEntity> entry : entrySet()) {
            if (entry.getKey().equals(entityCode)) {
                return entry.getValue();
            }
        }

        DigitalTwinEntity digitalTwinEntity = digitalTwinEntityMapper.queryEntityByCode(entityCode.toString());
        if (null == digitalTwinEntity) {
            return null;
        }

        put(digitalTwinEntity.getEntityCode(), digitalTwinEntity);
        return digitalTwinEntity;
    }
}
