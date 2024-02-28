package com.zb.kl.kldtcommons.digital_system.instance.noah.adapter;

import com.zb.kl.kldtcommons.digital_system.definition.DigitalSystemAdapter;

import java.util.Map;

/**
 * @author: guo hao
 * @date: 2024/2/26 10:02
 * @description: flight plan adapter
 */
public interface FlightPlanAdapter extends DigitalSystemAdapter {

    /**
     * 分页查询航班计划
     * @param param
     * @return
     */
    Object listFlightPlanPage(Map<String, Object> param);

}
