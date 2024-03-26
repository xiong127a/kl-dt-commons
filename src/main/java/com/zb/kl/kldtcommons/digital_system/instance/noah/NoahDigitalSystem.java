package com.zb.kl.kldtcommons.digital_system.instance.noah;

import com.zb.kl.kldtcommons.digital_system.checker.DigitalSystemCheckerProvider;
import com.zb.kl.kldtcommons.digital_system.checker.NoahDigitalSystemChecker;
import com.zb.kl.kldtcommons.digital_system.definition.AbstractDigitalSystemAdapterProvider;
import com.zb.kl.kldtcommons.digital_system.definition.DigitalSystemAdapter;
import com.zb.kl.kldtcommons.digital_system.annocation.DigitalSystem;
import com.zb.kl.kldtcommons.digital_system.instance.noah.adapter.FlightPathAdapter;
import com.zb.kl.kldtcommons.digital_system.instance.noah.adapter.FlightPlanAdapter;
import com.zb.kl.kldtcommons.digital_system.instance.noah.adapter.impl.FlightPathAdapterImpl;
import com.zb.kl.kldtcommons.digital_system.instance.noah.adapter.impl.FlightPlanAdapterImpl;

import java.util.concurrent.locks.ReadWriteLock;
import java.util.concurrent.locks.ReentrantReadWriteLock;

/**
 * @author: guo hao
 * @date: 2024/2/26 14:53
 * @description: noah digital system instance
 */
@DigitalSystem(code = "NOAH", isDigitalSystem = true, isDigitalSystemConnParam = false)
public class NoahDigitalSystem extends AbstractDigitalSystemAdapterProvider<NoahDigitalSystemConnParam> {

    private static final ReadWriteLock LOCK = new ReentrantReadWriteLock();

    @Override
    public void init(NoahDigitalSystemConnParam connParam) {

        this.setConnParam(connParam);

        connParam.init();

        this.adaptersClazzMap.put(FlightPlanAdapter.class, FlightPlanAdapterImpl.class);
        this.adaptersClazzMap.put(FlightPathAdapter.class, FlightPathAdapterImpl.class);
//        this.addAdapter(FlightPlanAdapter.class, new FlightPlanAdapterImpl(this.getConnParam()));
//        this.addAdapter(FlightPathAdapter.class, new FlightPathAdapterImpl(this.getConnParam()));
    }

    @Override
    public boolean checkConnected() {
        NoahDigitalSystemChecker checker = (NoahDigitalSystemChecker) DigitalSystemCheckerProvider.getDigitalSystemChecker(this.getDbType());
        return checker.checkConnect(this.getConnParam());
    }


    @Override
    public DigitalSystemAdapter getAdapterInstance(Class<? extends DigitalSystemAdapter> adapterClazz, String digitalTwinName, String propertyName) throws Exception {

        /*for (Map.Entry<Class<? extends DigitalSystemAdapter>, DigitalSystemAdapter> entry : listAllAdapter().entrySet()) {
            if (entry.getKey().isAssignableFrom(adapterClazz)) {
                return entry.getValue();
            }
        }*/

        LOCK.readLock().lock();

        String adapterImplKey = generateAdapterImplKey(digitalTwinName, propertyName, adapterClazz);
        DigitalSystemAdapter adapter = listAllAdapter().get(adapterImplKey);
        if (null == adapter) {
            LOCK.readLock().unlock();
            LOCK.writeLock().lock();
            try {
                adapter = listAllAdapter().get(adapterImplKey);
                if (null == adapter) {

                    Class<? extends DigitalSystemAdapter> implClazz = adaptersClazzMap.get(adapterClazz);
                    if (null != implClazz) {
                        adapter = implClazz.newInstance();
                        adapter.init(getConnParam(), digitalTwinName, propertyName);
                        addAdapter(digitalTwinName, propertyName, adapterClazz, adapter);
                    }
                }

                LOCK.readLock().lock();
            } finally {
                LOCK.writeLock().unlock();
            }
        }

        try {
            if (null != adapter) {
                return adapter;
            }

            throw new RuntimeException("No adapter for clazz " + adapterClazz);
        } finally {
            LOCK.readLock().unlock();
        }
    }
}
