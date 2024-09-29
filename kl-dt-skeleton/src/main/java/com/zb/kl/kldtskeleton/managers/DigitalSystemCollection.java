package com.zb.kl.kldtskeleton.managers;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.convert.Convert;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.zb.kl.kldtcommons.common.Constant;
import com.zb.kl.kldtmetadata.metadata.DigitalSystemDefinition;
import com.zb.kl.kldtskeleton.digital_system.definition.DigitalSystem;
import com.zb.kl.kldtskeleton.parser.managers.InternalDigitalSystemManager;
import com.zb.kl.kldtskeleton.utils.IgniteCacheAble;
import lombok.extern.slf4j.Slf4j;
import org.jetbrains.annotations.NotNull;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.io.Serial;
import java.util.Map;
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

    @Override
    public DigitalSystem<?> get(Object key) {
        for (Entry<String, DigitalSystem<?>> digitalSystemEntry : entrySet()) {

            if (digitalSystemEntry.getKey().equals(key)) {
                return digitalSystemEntry.getValue();
            }
        }

        String[] abilityCodeDsCodeArr = String.valueOf(key).split("#");
        Object digitalSystemConnParamObj = igniteCacheAble.getHashValue(Constant.DIGITAL_SYSTEM + abilityCodeDsCodeArr[0], abilityCodeDsCodeArr[1]);
        if (null == digitalSystemConnParamObj) {
            log.warn("Digital system [{}] connection params doesn't existed.", key);

            return null;
        }

        DigitalSystem<?> digitalSystem = initDigitalSystem(digitalSystemConnParamObj);
        put(String.valueOf(key), digitalSystem);

        log.info("Digital system [systemCode={}] init completed.", key);

        return digitalSystem;
    }

    @NotNull
    public DigitalSystem<?> initDigitalSystem(Object digitalSystemConnParamObj) {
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
        return digitalSystem;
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
