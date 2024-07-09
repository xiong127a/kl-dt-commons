package com.zb.kl.kldtconnector.noah.adapter;

import com.zb.kl.kldtskeleton.digital_system.definition.DigitalSystemAdapter;
import com.zb.kl.kldtskeleton.digital_system.definition.DigitalSystemConnParam;
import com.zb.kl.kldtskeleton.skeleton.AspectModel;
import com.zb.kl.kldtmetadata.types.DataSet;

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
