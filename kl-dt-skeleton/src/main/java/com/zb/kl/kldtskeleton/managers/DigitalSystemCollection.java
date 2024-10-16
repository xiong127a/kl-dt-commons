package com.zb.kl.kldtskeleton.managers;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.convert.Convert;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.common.collect.Lists;
import com.zb.kl.kldtcommons.common.Constant;
import com.zb.kl.kldtcommons.utils.NetUtil;
import com.zb.kl.kldtmetadata.metadata.DigitalSystemDefinition;
import com.zb.kl.kldtskeleton.digital_system.definition.DigitalSystem;
import com.zb.kl.kldtskeleton.parser.managers.InternalDigitalSystemManager;
import com.zb.kl.kldtskeleton.utils.IgniteCacheAble;
import lombok.extern.slf4j.Slf4j;
import org.jetbrains.annotations.NotNull;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.io.Serial;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @date 2024/9/5 16:18
 * @author chenghuikang
 * @version 1.0
 * @description
 **/

@Component
@Slf4j
public class DigitalSystemCollection extends ConcurrentHashMap<String, DigitalSystem<?>> {
    @Serial
    private static final long serialVersionUID = -1372194753052126953L;

    @Resource
    private ObjectMapper objectMapper;

    @Resource
    private InternalDigitalSystemManager digitalSystemParser;

    @Resource
    private IgniteCacheAble igniteCacheAble;

    /**
     * key: datasourceInstanceId
     *      eg: 24
     */
    @Override
    public DigitalSystem<?> get(Object key) {
        //JS DigitalSystems["24"] 这种写法报错，前面拼接一个#符号解决这个问题，然后把#符号去掉
        String digitalSystemInstanceId = String.valueOf(key).replace("#", "");
        for (Entry<String, DigitalSystem<?>> digitalSystemEntry : entrySet()) {

            if (digitalSystemEntry.getKey().equals(key)) {
                return digitalSystemEntry.getValue();
            }
        }

        Set<String> digitalSystemKeys = igniteCacheAble.scanKeys(Constant.DIGITAL_SYSTEM);
        Object digitalSystemConnParamObj = null;
        for (String digitalSystemKey : digitalSystemKeys) {
            digitalSystemConnParamObj = igniteCacheAble.getHashValue(digitalSystemKey, digitalSystemInstanceId);

            if (null != digitalSystemConnParamObj) {
                break;
            }
        }

        if (null == digitalSystemConnParamObj) {
            log.warn("Digital system [{}] connection params doesn't existed.", key);

            return null;
        }

        DigitalSystem<?> digitalSystem = initDigitalSystem(digitalSystemConnParamObj, digitalSystemInstanceId);
        put(digitalSystemInstanceId, digitalSystem);

        log.info("Digital system [systemCode={}] init completed.", digitalSystemInstanceId);

        return digitalSystem;
    }

    @NotNull
    public DigitalSystem<?> initDigitalSystem(Object digitalSystemConnParamObj, String digitalSystemInstanceId) {
        Map<String, Object> digitalSystemConnParam;
        try {
            digitalSystemConnParam = objectMapper.readValue(Convert.toStr(digitalSystemConnParamObj), new TypeReference<>() {
            });
        } catch (JsonProcessingException e) {
            log.error("Deserialize digitalSystemConnParam error", e);

            throw new RuntimeException(e);
        }
        DigitalSystemDefinition digitalSystemDefinition = digitalSystemParser.get(Convert.toStr(digitalSystemConnParam.get("dbType")));
        DigitalSystemDefinition newDefinition = BeanUtil.copyProperties(digitalSystemDefinition, DigitalSystemDefinition.class);

        newDefinition.setDigitalSystemConnParam(digitalSystemConnParam);
        DigitalSystem<?> digitalSystem;
        try {
            digitalSystem = DigitalSystem.fromDocument(newDefinition);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        digitalSystem.initializeEntity();

        if (null != digitalSystemInstanceId) {
            cacheInstanceHost(digitalSystemInstanceId);
        }

        return digitalSystem;
    }

    private void cacheInstanceHost(String digitalSystemInstanceId) {
        String host = NetUtil.getFirstNonLoopbackAddress(true, false);
        List<String> hosts = igniteCacheAble.getHashValue(Constant.DIGITAL_SYSTEM_IP, digitalSystemInstanceId);
        if (CollUtil.isNotEmpty(hosts)) {
            hosts.add(host);
        } else {
            hosts = Lists.newArrayList(host);
        }

        igniteCacheAble.addHashValue(Constant.DIGITAL_SYSTEM_IP, digitalSystemInstanceId, hosts);
    }

    public void removeInstanceHostCache(String digitalSystemInstanceId) {
        String host = NetUtil.getFirstNonLoopbackAddress(true, false);
        List<String> hosts = igniteCacheAble.getHashValue(Constant.DIGITAL_SYSTEM_IP, digitalSystemInstanceId);
        if (CollUtil.isNotEmpty(hosts)) {
            hosts.remove(host);

            if (CollUtil.isNotEmpty(hosts)) {
                igniteCacheAble.addHashValue(Constant.DIGITAL_SYSTEM_IP, digitalSystemInstanceId, hosts);
            } else {
                igniteCacheAble.hashDel(Constant.DIGITAL_SYSTEM_IP, digitalSystemInstanceId);
            }
        }
    }

    @Override
    public boolean containsKey(Object key) {
        for (Entry<String, DigitalSystem<?>> entry : entrySet()) {
            if (entry.getKey().equals(key)) {
                return true;
            }
        }

        return false;
    }
}
