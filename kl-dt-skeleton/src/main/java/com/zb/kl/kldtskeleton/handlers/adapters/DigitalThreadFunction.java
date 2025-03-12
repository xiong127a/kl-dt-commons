package com.zb.kl.kldtskeleton.handlers.adapters;

import cn.hutool.core.convert.Convert;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.common.collect.Maps;
import com.zb.kl.kldtcommons.common.exceptions.CommonException;
import com.zb.kl.kldtmetadata.utils.JSONUtilities;
import com.zb.kl.kldtskeleton.config.YmlPropConfig;
import com.zb.kl.kldtskeleton.handlers.ValueConverter;
import com.zb.kl.kldtskeleton.resource.utils.HttpUtilities;
import com.zb.kl.kldtskeleton.utils.SpringContextUtil;
import com.zb.kl.kldtskeleton.utils.ThreadLocalUtil;
import lombok.extern.slf4j.Slf4j;
import org.json.JSONObject;
import org.mozilla.javascript.*;

import java.util.Map;

/**
 * js 代码片段中调用数字线程服务时，包装成远程函数进行调用
 *
 * @date 2024/10/8 17:53
 * @author chenghuikang
 * @version 1.0
 * @description
 **/

@Slf4j
public class DigitalThreadFunction implements Function {
    private final String digitalThreadCode;

    private final ObjectMapper objectMapper = new ObjectMapper();

    public DigitalThreadFunction(String digitalThreadCode) {
        this.digitalThreadCode = digitalThreadCode;
    }

    @Override
    public Object call(Context cx, Scriptable scope, Scriptable thisObj, Object[] args) {
        try {
            if (args.length > 0) {

                if (args.length != 1) {

                    throw new Exception("Too many parameters for service [startDigitalThreadByCode] on [DigitalThreadCode={}].");
                }

                Object paramValue = Context.jsToJava(args[0], ScriptRuntime.ObjectClass);
                if (null != paramValue) {

                    if (paramValue instanceof NativeObject) {

                        JSONObject jsonObject = ValueConverter.nativeObjectToJSON((NativeObject) paramValue, scope);
                        if (log.isDebugEnabled()) {

                            log.debug("Calling service [startDigitalThreadByCode] on [DigitalThreadCode={}]  with data [{}].",
                                    digitalThreadCode, JSONUtilities.writeJSON(jsonObject));
                        }
                    }
                }

                Map<String, Object> requestMap = Maps.newHashMap();
                requestMap.put("abilityCode", ThreadLocalUtil.getAbilityCode());
                requestMap.put("digitalThreadCode", digitalThreadCode);
                requestMap.put("startParams", paramValue);

                String responseStr = HttpUtilities.postWithTrace(SpringContextUtil.getBean(YmlPropConfig.class).getGatewayUrl()
                        + "/twin/startDigitalThreadByCode", objectMapper.writeValueAsString(requestMap));
                Map<String, Object> responseMap = objectMapper.readValue(responseStr, new TypeReference<>() {
                });

                if (!"0".equals(Convert.toStr(responseMap.get("code")))) {
                    log.error("Request digitalThread[DigitalThreadCode={}] error [ResponseStr={}].", digitalThreadCode, responseStr);

                    throw new Exception(String.format("Request digitalThread[DigitalThreadCode=%s] error [ResponseStr=%s].", digitalThreadCode, responseStr));
                }
            }
        } catch (JsonProcessingException ex) {
            log.error("The request to execute the number thread[digitalThreadCode={}] failed.", digitalThreadCode, ex);

            throw CommonException.error(String.format("The request to execute the number thread[digitalThreadCode=%s] failed.",
                    digitalThreadCode), ex);
        } catch (Exception e) {
            log.error("Execute DigitalThread[digitalThreadCode={}].", digitalThreadCode, e);

            throw CommonException.error(String.format("Execute DigitalThread[digitalThreadCode=%s].",
                    digitalThreadCode), e);
        }

        //数字线程执行不用获取结果
        return null;
    }

    @Override
    public Scriptable construct(Context cx, Scriptable scope, Object[] args) {
        return null;
    }

    @Override
    public String getClassName() {
        return null;
    }

    @Override
    public Object get(String name, Scriptable start) {
        return null;
    }

    @Override
    public Object get(int index, Scriptable start) {
        return null;
    }

    @Override
    public boolean has(String name, Scriptable start) {
        return false;
    }

    @Override
    public boolean has(int index, Scriptable start) {
        return false;
    }

    @Override
    public void put(String name, Scriptable start, Object value) {

    }

    @Override
    public void put(int index, Scriptable start, Object value) {

    }

    @Override
    public void delete(String name) {

    }

    @Override
    public void delete(int index) {

    }

    @Override
    public Scriptable getPrototype() {
        return null;
    }

    @Override
    public void setPrototype(Scriptable prototype) {

    }

    @Override
    public Scriptable getParentScope() {
        return null;
    }

    @Override
    public void setParentScope(Scriptable parent) {

    }

    @Override
    public Object[] getIds() {
        return new Object[0];
    }

    @Override
    public Object getDefaultValue(Class<?> hint) {
        return null;
    }

    @Override
    public boolean hasInstance(Scriptable instance) {
        return false;
    }
}
