package com.zb.kl.kldtskeleton.managers;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.convert.Convert;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.zb.kl.kldtcommons.common.Constant;
import com.zb.kl.kldtcommons.utils.NetUtil;
import com.zb.kl.kldtmetadata.metadata.TwinningDefinition;
import com.zb.kl.kldtskeleton.skeleton.DigitalTwin;
import com.zb.kl.kldtskeleton.utils.IgniteCacheAble;
import com.zb.kl.kldtskeleton.utils.SpringContextUtil;
import lombok.extern.slf4j.Slf4j;

import java.io.Serial;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @date 2024/5/17 17:34
 * @author chenghuikang
 * @version 1.0
 * @description
 **/

@Slf4j
public class DigitalTwinCollection extends ConcurrentHashMap<String, DigitalTwin> {
    @Serial
    private static final long serialVersionUID = 5092054489178983686L;

    private static final ObjectMapper objectMapper;

    private static final IgniteCacheAble igniteCacheAble;

    static {
        objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());

        igniteCacheAble = SpringContextUtil.getBean(IgniteCacheAble.class);
    }

    @Override
    public DigitalTwin get(Object twinCode) {
        for (Entry<String, DigitalTwin> digitalTwinEntry : entrySet()) {

            if (twinCode.equals(digitalTwinEntry.getKey())) {
                return digitalTwinEntry.getValue();
            }
        }

        //TODO Optimize with manager and version number
        /* no exists in this node */
        Map<Object, Object> ipEntries = igniteCacheAble.getHashEntries(Constant.DIGITAL_TWIN + twinCode);
        if (null != ipEntries) {
            Set<Object> ipSet = ipEntries.keySet();
            String twinIp = Convert.toStr(ipSet.toArray(new Object[0])[0]);
            String cacheIp = NetUtil.getFirstNonLoopbackAddress(true, false);
            if (null != twinIp && !twinIp.equals(cacheIp)) {
                RemoteDigitalTwin remoteDigitalTwin = new RemoteDigitalTwin();
                String value = igniteCacheAble.getString(Convert.toStr(twinCode));

                if (null != value) {
                    try {
                        Map<String, Object> map = objectMapper.readValue(value, new TypeReference<>() {
                        });
                        TwinningDefinition twinningDefinition =objectMapper.convertValue(map.get("twin"), TwinningDefinition.class);
                        DigitalTwin digitalTwin = DigitalTwinManager.getInstance().fromDocument(twinningDefinition);

                        BeanUtil.copyProperties(digitalTwin, remoteDigitalTwin);
                        remoteDigitalTwin.setHostAddress(twinIp);

                        return remoteDigitalTwin;
                    } catch (Exception e) {
                        log.error("Deserialize or From definition create digital twin error !", e);
                    }
                }
            }
        }

        return null;
    }
}
