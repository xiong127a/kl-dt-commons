package com.zb.kl.kldtskeleton.managers;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.convert.Convert;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.zb.kl.kldtcommons.common.Constant;
import com.zb.kl.kldtcommons.common.exceptions.CommonException;
import com.zb.kl.kldtmetadata.metadata.DigitalSystemDefinition;
import com.zb.kl.kldtskeleton.digital_system.definition.DigitalSystem;
import com.zb.kl.kldtskeleton.parser.managers.InternalDigitalSystemManager;
import com.zb.kl.kldtskeleton.utils.IgniteCacheAble;
import com.zb.kl.kldtskeleton.utils.ThreadLocalUtil;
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
        String digitalSystemKey = ThreadLocalUtil.getAbilityCode() + "#" + key;
        for (Entry<String, DigitalSystem<?>> digitalSystemEntry : entrySet()) {

            if (digitalSystemEntry.getKey().equals(digitalSystemKey)) {
                return digitalSystemEntry.getValue();
            }
        }

        Object digitalSystemConnParamObj = igniteCacheAble.getHashValue(Constant.DIGITAL_SYSTEM + ThreadLocalUtil.getAbilityCode(), key);
        if (null == digitalSystemConnParamObj) {
            log.error("Digital system [{}] connection params doesn't existed.", key);

            throw CommonException.error(String.format("Digital system [%s] connection params doesn't existed.", key));
        }

        DigitalSystem<?> digitalSystem = initDigitalSystem(digitalSystemConnParamObj);
        put(digitalSystemKey, digitalSystem);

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
}
