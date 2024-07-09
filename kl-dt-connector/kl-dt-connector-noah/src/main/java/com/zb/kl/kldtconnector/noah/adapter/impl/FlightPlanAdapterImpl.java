package com.zb.kl.kldtconnector.noah.adapter.impl;

import com.zb.kl.kldtskeleton.digital_system.definition.DigitalSystem;
import com.zb.kl.kldtmetadata.types.DataSet;
import com.zb.kl.kldtconnector.noah.NoahDigitalSystem;
import com.zb.kl.kldtconnector.noah.NoahDigitalSystemConnParam;
import com.zb.kl.kldtconnector.noah.adapter.FlightPlanAdapter;
import com.zb.kl.kldtconnector.noah.model.FlightPlanAspectModel;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

/**
 * @author: guo hao
 * @date: 2024/2/26 10:18
 * @description: flight plan adapter impl
 */
public class FlightPlanAdapterImpl extends BaseAdapter implements FlightPlanAdapter<FlightPlanAspectModel, NoahDigitalSystemConnParam> {

    private static final Log logger = LogFactory.getLog(FlightPlanAdapterImpl.class);

    private static final String FLIGHT_PLAN_PAGE = "/ds-server/noah-ds-api/kldttest";

    private NoahDigitalSystemConnParam connParam;
    private NoahDigitalSystem noahDigitalSystem;

    public FlightPlanAdapterImpl() {
        // constructor
    }

    @Override
    public String getAspectModelName() {
        return null;
    }

    @Override
    public void init(NoahDigitalSystemConnParam connParam, String abilityId, String digitalTwinId, String propId, DigitalSystem digitalSystem) {
        this.connParam = connParam;
        this.noahDigitalSystem = (NoahDigitalSystem) digitalSystem;
    }

    @Override
    public DataSet listFlightPlanPage(int currentPage, int pageSize) {
        logger.info("enter FlightPlanAdapterImpl.listFlightPlanPage() param{ current=" + currentPage + ", size=" + pageSize + "}");
        return noahDigitalSystem.listFlightPlanPage(currentPage, pageSize);
    }
}
