package com.zb.kl.kldtcommons.digital_system.instance.noah;

import cn.hutool.core.date.DateTime;
import com.zb.kl.kldtcommons.digital_system.checker.DigitalSystemCheckerProvider;
import com.zb.kl.kldtcommons.digital_system.checker.NoahDigitalSystemChecker;
import com.zb.kl.kldtcommons.digital_system.definition.AbstractDigitalSystemAdapterProvider;
import com.zb.kl.kldtcommons.digital_system.definition.DigitalSystem;
import com.zb.kl.kldtcommons.digital_system.definition.DigitalSystemAdapter;
import com.zb.kl.kldtcommons.entity.DtEvent;
import com.zb.kl.kldtcommons.entity.EventRouter;
import com.zb.kl.kldtcommons.entity.PublisherReference;
import com.zb.kl.kldtcommons.metadata.EventDefinition;
import com.zb.kl.kldtcommons.metadata.annotations.KLDigitalSystem;
import com.zb.kl.kldtcommons.digital_system.instance.noah.adapter.FlightPathAdapter;
import com.zb.kl.kldtcommons.digital_system.instance.noah.adapter.FlightPlanAdapter;
import com.zb.kl.kldtcommons.digital_system.instance.noah.adapter.impl.FlightPathAdapterImpl;
import com.zb.kl.kldtcommons.digital_system.instance.noah.adapter.impl.FlightPlanAdapterImpl;
import com.zb.kl.kldtcommons.metadata.annotations.KLEventDefinition;
import com.zb.kl.kldtcommons.metadata.annotations.KLEventDefinitions;
import com.zb.kl.kldtcommons.metadata.annotations.KLFieldDefinition;
import com.zb.kl.kldtcommons.types.collections.KVCollection;

import java.util.Map;
import java.util.concurrent.locks.ReadWriteLock;
import java.util.concurrent.locks.ReentrantReadWriteLock;

/**
 * @author: guo hao
 * @date: 2024/2/26 14:53
 * @description: noah digital system instance
 */
@KLEventDefinitions(events = {
        @KLEventDefinition(
                name = "Demo event 1",
                description = "demo event 1",
                fields = {
                        @KLFieldDefinition(
                                name = "param1",
                                description = "param1",
                                dataType = "STRING",
                                extraInfos = {"aaaaaa:bbbbbb"},
                                ordinal = 0
                        ),
                        @KLFieldDefinition(
                                name = "param2",
                                description = "param2",
                                dataType = "STRING",
                                extraInfos = {"aaaaaa:cccccc"},
                                ordinal = 1
                        )
                }
        ),
        @KLEventDefinition(
                name = "demo event 2",
                description = "demo event 2"
        )
})
@KLDigitalSystem(name = "NOAH")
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
    public DigitalSystemAdapter getAdapterInstance(Class<? extends DigitalSystemAdapter> adapterClazz, String abilityId, String digitalTwinId, String propertyId, DigitalSystem digitalSystem) throws Exception {

        /*for (Map.Entry<Class<? extends DigitalSystemAdapter>, DigitalSystemAdapter> entry : listAllAdapter().entrySet()) {
            if (entry.getKey().isAssignableFrom(adapterClazz)) {
                return entry.getValue();
            }
        }*/

        LOCK.readLock().lock();

        String adapterImplKey = generateAdapterImplKey(abilityId, digitalTwinId, propertyId, adapterClazz);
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
                        adapter.init(getConnParam(), abilityId, digitalTwinId, propertyId, digitalSystem);

                        addAdapter(abilityId, digitalTwinId, propertyId, adapterClazz, adapter);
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
