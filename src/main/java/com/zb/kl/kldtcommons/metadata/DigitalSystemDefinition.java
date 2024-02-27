package com.zb.kl.kldtcommons.metadata;

import com.zb.kl.kldtcommons.digital_system.definition.DigitalSystemData;
import com.zb.kl.kldtcommons.types.ModelType;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.Map;

/**
 * @date 2024/2/22 11:49
 * @author chenghuikang
 * @version 1.0
 * @description
 **/

@EqualsAndHashCode(callSuper = true)
@Data
public class DigitalSystemDefinition extends BaseDefinition{
    private DigitalSystemData digitalSystemData;

    private Map<String,Object> digitalSystemConnParam;

    @Override
    public ModelType getModelType() {
        return ModelType.DigitalSystem;
    }
}
