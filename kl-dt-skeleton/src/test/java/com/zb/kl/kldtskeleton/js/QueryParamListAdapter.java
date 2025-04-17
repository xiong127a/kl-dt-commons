package com.zb.kl.kldtskeleton.js;

import lombok.extern.slf4j.Slf4j;
import org.mozilla.javascript.NativeJavaObject;
import org.mozilla.javascript.Scriptable;

/**
 * @Author: wyt
 * @CreateTime: 2025-04-17  14:37
 * @Description: TODO
 */
@Slf4j
public class QueryParamListAdapter extends NativeJavaObject {
    public QueryParamListAdapter(Scriptable scope, Object javaObject, Class staticType) {
        super(scope, javaObject, staticType);
    }

    @Override
    public Object get(String name, Scriptable start) {
        return super.get(name, start);
    }

    @Override
    public boolean has(String name, Scriptable start) {
        return super.has(name, start);
    }

    @Override
    public void put(String name, Scriptable start, Object value) {
        super.put(name, start, value);
    }

    @Override
    public void delete(String name) {
        super.delete(name);
    }
}
