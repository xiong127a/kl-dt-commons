package com.zb.kl.kldtskeleton.managers;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.convert.Convert;
import com.alibaba.fastjson.JSON;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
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
        String abilityCode = null;
        for (String digitalSystemKey : digitalSystemKeys) {

            // DIGITAL:SYSTEM:[abilityCode]:[digitalSystemId]
            if (digitalSystemInstanceId.equals(digitalSystemKey.split(":")[3])) {
                digitalSystemConnParamObj = igniteCacheAble.getObjValue(digitalSystemKey);
                String[] parts = digitalSystemKey.split(":");;
                abilityCode = parts[2];
                break;
            }
        }

        if (null == digitalSystemConnParamObj){
            log.warn("缺少数据源定义[id={}]信息", digitalSystemInstanceId);
            return null;
        }
        digitalSystemConnParamObj = JSON.parseObject(digitalSystemConnParamObj.toString());
        DigitalSystem<?> digitalSystem = initDigitalSystem(abilityCode, digitalSystemConnParamObj, digitalSystemInstanceId);
        put(digitalSystemInstanceId, digitalSystem);

        log.info("Digital system [systemCode={}] init completed.", digitalSystemInstanceId);

        return digitalSystem;
    }

    @NotNull
    public DigitalSystem<?> initDigitalSystem(String abilityCode, Object digitalSystemConnParamObj, String digitalSystemInstanceId) {
        Map<String, Object> digitalSystemConnParam = objectMapper.convertValue(digitalSystemConnParamObj, new TypeReference<>() {
        });

        // vllm -> LLM (数据源类型 -> 数字系统服务)
        if ("VLLM".equals(digitalSystemConnParam.get("dbType"))) {
            digitalSystemConnParam.put("dbType", "LLM");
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
        digitalSystem.setAbilityCode(abilityCode);

//        if (null != digitalSystemInstanceId) {
//            cacheInstanceHost(digitalSystemInstanceId);
//        }

        return digitalSystem;
    }

    private void cacheInstanceHost(String digitalSystemInstanceId) {
        String ip = NetUtil.getFirstNonLoopbackAddress(true, false);

        igniteCacheAble.addValue(Constant.DATASOURCE_INSTANCE + digitalSystemInstanceId, ip);
    }

    public void removeInstanceHostCache(String digitalSystemInstanceId) {
        igniteCacheAble.delKey(Constant.DATASOURCE_INSTANCE + digitalSystemInstanceId);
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
