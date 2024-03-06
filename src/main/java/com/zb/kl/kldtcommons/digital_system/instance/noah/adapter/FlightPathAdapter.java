package com.zb.kl.kldtcommons.digital_system.instance.noah.adapter;

import com.zb.kl.kldtcommons.digital_system.definition.DigitalSystemAdapter;

import java.util.Map;

/**
 * @author: guo hao
 * @date: 2024/3/4 17:13
 * @description: flight path adapter
 */
public interface FlightPathAdapter extends DigitalSystemAdapter {

    /**
     * process flight path
     * @param mapping
     * @param groupId
     */
    void processFlightPath(Map<String, String> mapping, String groupId);

    /**
     * call back aspect model
     * @param map
     */
    default void callBack(Map<String, Object> map) {}

}
