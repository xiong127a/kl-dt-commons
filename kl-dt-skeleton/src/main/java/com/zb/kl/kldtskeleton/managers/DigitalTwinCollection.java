package com.zb.kl.kldtskeleton.managers;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.convert.Convert;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.zb.kl.kldtcommons.enums.DigitalTwinStatus;
import com.zb.kl.kldtmetadata.metadata.TwinningDefinition;
import com.zb.kl.kldtskeleton.skeleton.DigitalTwin;
import com.zb.kl.kldtskeleton.utils.IgniteCacheAble;
import com.zb.kl.kldtskeleton.utils.SpringContextUtil;
import com.zb.kl.kldtskeleton.utils.ThreadLocalUtil;
import lombok.extern.slf4j.Slf4j;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @date 2024/5/17 17:34
 * @author chenghuikang
 * @version 1.0
 * @description
 **/

@Slf4j
public class DigitalTwinCollection extends ConcurrentHashMap<String, DigitalTwin> {
    private final ObjectMapper objectMapper = new ObjectMapper();

    private transient BaseManager<DigitalTwin, TwinningDefinition> digitalTwinManager;
    
    private final IgniteCacheAble igniteCacheAble = SpringContextUtil.getBean(IgniteCacheAble.class);

    @Override
    public DigitalTwin get(Object abilityTwinCode) {
        String abilityTwinCodeStr = Convert.toStr(abilityTwinCode);

        String abilityCode = ThreadLocalUtil.getAbilityCode();

        if (null != abilityCode && !abilityTwinCodeStr.contains(abilityCode)) {
            abilityTwinCodeStr = abilityCode + "-" + abilityTwinCodeStr + "-";
        }

        for (Entry<String, DigitalTwin> entry : entrySet()) {
            String key = entry.getKey();

            if (key.startsWith(abilityTwinCodeStr)) {
                return entry.getValue();
            }
        }

        /* no exists in this node */
        //存在并且在线状态
        //除去最后-标识
        if (null == digitalTwinManager) {
            try {
                digitalTwinManager = DigitalTwinManager.getInstance();
            } catch (Exception e) {
                log.error("Create  DigitalTwinJsonUtilInterface error !");

                return null;
            }
        }

        abilityTwinCodeStr = abilityTwinCodeStr.substring(0, abilityTwinCodeStr.length() - 1).replace("-", "_");
        String redisKey = "gateway:twinService:" + abilityTwinCodeStr;
        Map<String, String> entries = igniteCacheAble.getHashEntries(redisKey);

        RemoteDigitalTwin remoteDigitalTwin = new RemoteDigitalTwin();
        if (CollUtil.isNotEmpty(entries)) {

            for (Object host : entries.keySet()) {
                //12771259453344-ck_0421_2- 12771259453344:ck_0421_2
                String value = igniteCacheAble.getString("DEFINITION:CODE:" + abilityTwinCodeStr.replaceFirst("_", ":"));

                if (null != value) {
                    try {
                        TwinningDefinition twinningDefinition = objectMapper.readValue(value, TwinningDefinition.class);
                        DigitalTwin digitalTwin = digitalTwinManager.fromDocument(twinningDefinition);

                        BeanUtil.copyProperties(digitalTwin, remoteDigitalTwin);
                        remoteDigitalTwin.setHostAddress(Convert.toStr(host));
                        remoteDigitalTwin.setStatus(DigitalTwinStatus.START.getCode());

                        return remoteDigitalTwin;
                    } catch (Exception e) {
                        log.error("Deserialize or From definition create digital twin error !", e);

                        return null;
                    }
                }

            }
        }

        return null;
    }
}
