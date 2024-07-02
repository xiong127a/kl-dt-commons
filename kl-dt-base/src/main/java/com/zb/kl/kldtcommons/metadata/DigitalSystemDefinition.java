package com.zb.kl.kldtcommons.metadata;

import com.zb.kl.kldtcommons.digital_system.definition.DigitalSystemData;
import com.zb.kl.kldtcommons.types.ModelType;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;
import java.util.Map;

/**
 * 数字系统定义
 * @since 2024/2/22 11:49
 * @author chenghuikang
 * @author qianyue
 * @version 1.0
 **/
@EqualsAndHashCode(callSuper = true)
@Data
public class DigitalSystemDefinition extends BaseModelDefinition{

    /**
     * 事件集合
     */
    private List<EventDefinition> events;

    private DigitalSystemData digitalSystemData;

    private transient Map<String,Object> digitalSystemConnParam;

    @Override
    public ModelType getModelType() {
        return ModelType.DigitalSystem;
    }
}


