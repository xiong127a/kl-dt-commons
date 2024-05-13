package com.zb.kl.kldtcommons.digital_system.instance.noah.adapter;

import cn.hutool.core.util.StrUtil;
import com.zb.kl.kldtcommons.digital_system.definition.ConnectionParam;
import com.zb.kl.kldtcommons.digital_system.definition.DigitalSystemAdapter;
import com.zb.kl.kldtcommons.digital_system.instance.noah.adapter.impl.BaseAdapter;
import com.zb.kl.kldtcommons.entity.LocalStoreInfo;
import com.zb.kl.kldtcommons.metadata.DataSchemaDefinition;
import com.zb.kl.kldtcommons.metadata.FieldDefinition;
import com.zb.kl.kldtcommons.skeleton.AspectModel;
import com.zb.kl.kldtcommons.types.DataSet;
import com.zb.kl.kldtcommons.types.DataType;
import com.zb.kl.kldtcommons.types.collections.KVCollection;
import com.zb.kl.kldtcommons.types.collections.KVCollectionList;
import com.zb.kl.kldtcommons.utils.ThreadLocalUtil;

/**
 * @author: guo hao
 * @date: 2024/3/4 17:13
 * @description: flight path adapter
 */
public abstract class FlightPathAdapter<T extends AspectModel, E extends ConnectionParam> extends BaseAdapter implements DigitalSystemAdapter<E> {
    private static final DataSchemaDefinition DATA_SCHEMA_DEFINITION = new DataSchemaDefinition();

    static {
        DATA_SCHEMA_DEFINITION.addFieldDefinition(new FieldDefinition("flightId", DataType.STRING.name()));
        DATA_SCHEMA_DEFINITION.addFieldDefinition(new FieldDefinition("longitude", DataType.DOUBLE.name()));
        DATA_SCHEMA_DEFINITION.addFieldDefinition(new FieldDefinition("latitude", DataType.DOUBLE.name()));
        DATA_SCHEMA_DEFINITION.addFieldDefinition(new FieldDefinition("height", DataType.DOUBLE.name()));
    }

    private T aspectModel;

    public void setAspectModel(T aspectModel) {
        this.aspectModel = aspectModel;
    }

    public T getAspectModel() {
        return aspectModel;
    }

    /**
     * process flight path
     */
    public abstract void processFlightPath();

    /**
     * get entity id column name
     * @return
     */
    public abstract String getEntityIdColumnName();

    /**
     * 销毁线程池
     */
    public abstract void destroyExecuteService();

    /**
     * call back aspect model
     * @param dataSet
     */
    public void callback(DataSet dataSet) {
        String entityId = dataSet.getFirstRow().getStringValue(getEntityIdColumnName());

        if (StrUtil.isBlank(entityId)) {
            return;
        }

        ThreadLocalUtil.setLocalStoreInfo(LocalStoreInfo.builder()
                .entityId(entityId)
                .digitalTwinName(aspectModel.getDigitalTwin().getName())
                .digitalTwinPropertyName(aspectModel.getDigitalTwinPropertyName())
                .build());

        try {
            aspectModel.callBack(dataSet, getEntityIdColumnName());
        } finally {
            ThreadLocalUtil.clear();
        }
    }

    /**
     * get data schema definition
     * @return
     */
    public DataSchemaDefinition getDataSchemaDefinition() {
        return DATA_SCHEMA_DEFINITION;
    }

}
