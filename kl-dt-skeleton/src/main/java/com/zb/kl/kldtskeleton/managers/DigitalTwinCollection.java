package com.zb.kl.kldtskeleton.managers;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.convert.Convert;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.zb.kl.kldtcommons.common.Constant;
import com.zb.kl.kldtcommons.common.exceptions.CommonException;
import com.zb.kl.kldtcommons.utils.NetUtil;
import com.zb.kl.kldtmetadata.metadata.TwinningDefinition;
import com.zb.kl.kldtskeleton.config.YmlPropConfig;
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

    private static final YmlPropConfig ymlPropConfig;

    static {
        objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());

        igniteCacheAble = SpringContextUtil.getBean(IgniteCacheAble.class);
        ymlPropConfig = SpringContextUtil.getBean(YmlPropConfig.class);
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
        if ("DT_Knowledge".equals(twinCode) || !"edge".equals(ymlPropConfig.getIgniteExecuteModel())) {
            Map<String, Integer> ipEntries = igniteCacheAble.getHashEntries(Constant.DIGITAL_TWIN + twinCode);
            if (null != ipEntries) {
                Set<String> ipSet = ipEntries.keySet();
                String twinIp = ipSet.toArray(new String[0])[0];
                String cacheIp = NetUtil.getFirstNonLoopbackAddress(true, false);

                //恢复孪生体
                if (twinIp.equals(cacheIp)) {
                    return null;
                }

                String value = igniteCacheAble.getString(Convert.toStr(twinCode));
                if (null != value) {
                    try {
                        Map<String, Object> map = objectMapper.readValue(value, new TypeReference<>() {
                        });
                        TwinningDefinition twinningDefinition = objectMapper.convertValue(map.get("twin"), TwinningDefinition.class);
                        DigitalTwin digitalTwin = DigitalTwinManager.getInstance().fromDocument(twinningDefinition);

                        RemoteDigitalTwin remoteDigitalTwin = BeanUtil.copyProperties(digitalTwin, RemoteDigitalTwin.class);
                        remoteDigitalTwin.setHostAddress(twinIp);

                        return remoteDigitalTwin;
                    } catch (Exception e) {
                        log.error("Failed to create the instance[twinCode={}] by obtaining the twin definition from the cache.", twinCode, e);

                        throw CommonException.error(String.format("Failed to create the instance[twinCode=%s] by obtaining the twin definition from the cache.", twinCode), e);
                    }
                }
            }
        }

        return null;
    }
}
