package com.zb.kl.kldtskeleton.handlers.adapters;

import com.zb.kl.kldtskeleton.entity.DigitalThreadEntity2;
import lombok.extern.slf4j.Slf4j;
import org.mozilla.javascript.NativeJavaObject;
import org.mozilla.javascript.Scriptable;

import java.io.Serial;

/**
 * 实体关系适配器，js代码片段执行时将js DigitalThreadEntity对象包装成java DigitalThreadEntityAdapter对象
 *
 * @date 2024/10/8 11:55
 * @author chenghuikang
 * @version 1.0
 * @description
 **/
@Slf4j
public class DigitalThreadEntityAdapter extends NativeJavaObject {
    @Serial
    private static final long serialVersionUID = 2421780605414689843L;

    public DigitalThreadEntityAdapter(Scriptable scope, Object javaObject, Class staticType) {
        super(scope, javaObject, staticType);
    }

    // 获取数字线程服务时，包装成数字线程函数
    @Override
    public Object get(String name, Scriptable start) {
        DigitalThreadEntity2 digitalThread = getEntity();

        DigitalThreadFunction digitalThreadFunction = new DigitalThreadFunction(digitalThread.getCode());

        return digitalThreadFunction;
    }

    @Override
    public String getClassName() {
        return "DigitalThreadEntity";
    }


    @Override
    public String toString() {

        return javaObject.toString();
    }

    private DigitalThreadEntity2 getEntity() {

        return (DigitalThreadEntity2) javaObject;
    }
}
