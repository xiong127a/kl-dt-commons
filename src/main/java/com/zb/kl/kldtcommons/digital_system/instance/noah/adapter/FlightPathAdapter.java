package com.zb.kl.kldtcommons.digital_system.instance.noah.adapter;

import com.zb.kl.kldtcommons.digital_system.definition.DigitalSystemAdapter;
import com.zb.kl.kldtcommons.metadata.DataSchemaDefinition;
import com.zb.kl.kldtcommons.types.DataSet;

/**
 * @author: guo hao
 * @date: 2024/3/4 17:13
 * @description: flight path adapter
 */
public interface FlightPathAdapter extends DigitalSystemAdapter {

    /**
     * process flight path
     */
    void processFlightPath();

    /**
     * call back aspect model
     * @param dataSet
     */
    default void callback(DataSet dataSet) {}

    /**
     * get data schema definition
     * @return
     */
    default DataSchemaDefinition getDataSchemaDefinition() {
        return null;
    }

}
