package com.zb.kl.kldtconnector.noah.adapter;

import cn.hutool.core.util.StrUtil;
import com.zb.kl.kldtmetadata.metadata.DataSchemaDefinition;
import com.zb.kl.kldtmetadata.metadata.FieldDefinition;
import com.zb.kl.kldtmetadata.types.DataSet;
import com.zb.kl.kldtmetadata.types.DataType;
import com.zb.kl.kldtskeleton.digital_system.definition.ConnectionParam;
import com.zb.kl.kldtskeleton.digital_system.definition.DigitalSystemAdapter;
import com.zb.kl.kldtskeleton.entity.LocalStoreInfo;
import com.zb.kl.kldtskeleton.skeleton.AspectModel;
import com.zb.kl.kldtskeleton.utils.ThreadLocalUtil;
import com.zb.kl.kldtconnector.noah.adapter.impl.BaseAdapter;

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

    public T getAspectModel() {
        return aspectModel;
    }

    public void setAspectModel(T aspectModel) {
        this.aspectModel = aspectModel;
    }

    /**
     * process flight path
     */
    public abstract void processFlightPath();

    /**
     * get entity id column name
     * @return
     */
    public abstract String getEntityCodeColumnName();

    /**
     * 销毁线程池
     */
    public abstract void destroyExecuteService();

    /**
     * call back aspect model
     * @param dataSet
     */
    public void callback(DataSet dataSet) {
        String entityDataId = dataSet.getFirstRow().getStringValue(getEntityCodeColumnName());

        if (StrUtil.isBlank(entityDataId)) {
            return;
        }

        ThreadLocalUtil.setLocalStoreInfo(LocalStoreInfo.builder()
                .entityDataId(entityDataId)
                .twinCode(aspectModel.getDigitalTwin().getCode())
                .build());

        try {
            if (null != aspectModel) {
                aspectModel.callBack(dataSet, getEntityCodeColumnName());
            }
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
