package com.zb.kl.kldtcommons.digital_system.instance.noah.adapter;

import com.zb.kl.kldtcommons.digital_system.definition.DigitalSystemAdapter;
import com.zb.kl.kldtcommons.digital_system.definition.DigitalSystemConnParam;
import com.zb.kl.kldtcommons.skeleton.AspectModel;
import com.zb.kl.kldtcommons.types.DataSet;

import java.util.Map;

/**
 * @author: guo hao
 * @date: 2024/2/26 10:02
 * @description: flight plan adapter
 */
public interface FlightPlanAdapter<F extends AspectModel, N extends DigitalSystemConnParam> extends DigitalSystemAdapter<N> {

    /**
     * 分页查询航班计划
     * @param param
     * @return
     */
    DataSet listFlightPlanPage(int currentPage, int pageSize);

}
