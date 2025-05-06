package com.zb.kl.kldtmetadata.metadata;

import com.zb.kl.kldtmetadata.types.ModelType;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serial;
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
public class DigitalSystemDefinition extends BaseModelDefinition {

    @Serial
    private static final long serialVersionUID = 1129847813895426435L;
    /**
     * 事件集合
     */
    private List<EventDefinition> events;

    private DigitalSystemData digitalSystemData;

    private transient Map<String, Object> digitalSystemConnParam;

    @Override
    public ModelType getModelType() {
        return ModelType.DigitalSystem;
    }
}


