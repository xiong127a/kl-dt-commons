package com.zb.kl.kldtcommons.digital_system.instance.noah;

import com.zb.kl.kldtcommons.digital_system.checker.DigitalSystemCheckerProvider;
import com.zb.kl.kldtcommons.digital_system.checker.NoahDigitalSystemChecker;
import com.zb.kl.kldtcommons.digital_system.definition.AbstractDigitalSystemAdapterProvider;
import com.zb.kl.kldtcommons.digital_system.definition.DigitalSystemAdapter;
import com.zb.kl.kldtcommons.digital_system.annocation.DigitalSystem;
import com.zb.kl.kldtcommons.digital_system.instance.noah.adapter.FlightPlanAdapter;
import com.zb.kl.kldtcommons.digital_system.instance.noah.adapter.impl.FlightPlanAdapterImpl;

/**
 * @author: guo hao
 * @date: 2024/2/26 14:53
 * @description: noah digital system instance
 */
@DigitalSystem(code = "NOAH", isDigitalSystem = true, isDigitalSystemConnParam = false)
public class NoahDigitalSystem extends AbstractDigitalSystemAdapterProvider<NoahDigitalSystemConnParam> {

    @Override
    public void init(NoahDigitalSystemConnParam connParam) {

        this.setConnParam(connParam);

        this.addAdapter(FlightPlanAdapter.class);

        connParam.init();
    }

    @Override
    public boolean checkConnected() {
        NoahDigitalSystemChecker checker = (NoahDigitalSystemChecker) DigitalSystemCheckerProvider.getDigitalSystemChecker(this.getDbType());
        return checker.checkConnect(this.getConnParam());
    }

    @Override
    public DigitalSystemAdapter getAdapterInstance(Class<? extends DigitalSystemAdapter> adapterClazz) {
        return new FlightPlanAdapterImpl(this.getConnParam());
    }
}
