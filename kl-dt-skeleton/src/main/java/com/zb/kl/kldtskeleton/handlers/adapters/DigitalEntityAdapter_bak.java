package com.zb.kl.kldtskeleton.handlers.adapters;

import com.zb.kl.kldtcommons.common.exceptions.CommonException;
import com.zb.kl.kldtcommons.entity.DigitalTwinEntity;
import com.zb.kl.kldtskeleton.managers.DigitalTwinManager;
import com.zb.kl.kldtskeleton.skeleton.DigitalTwin;
import lombok.extern.slf4j.Slf4j;
import org.mozilla.javascript.NativeJavaObject;
import org.mozilla.javascript.Scriptable;

import java.io.Serial;

/**
 * 实体适配器，js代码片段执行时将js DigitalEntity对象包装成java DigitalEntityAdapter对象
 *
 * @date 2024/10/8 11:55
 * @author chenghuikang
 * @version 1.0
 * @description
 **/

@Deprecated
@Slf4j
public class DigitalEntityAdapter_bak extends NativeJavaObject {
    @Serial
    private static final long serialVersionUID = 5084566061814475021L;

    public DigitalEntityAdapter_bak(Scriptable scope, Object javaObject, Class staticType) {
        super(scope, javaObject, staticType);
    }

    @Override
    public Object get(String name, Scriptable start) {
        DigitalTwinEntity digitalTwinEntity = getEntity();

        DigitalTwin digitalTwin = DigitalTwinManager.getInstance().getEntity(digitalTwinEntity.getTwinCode());

        if (null == digitalTwin){
            log.error("The twin object[{}] was not retrieved.",digitalTwinEntity.getTwinCode());

            throw CommonException.error(String.format("The twin object[%s] was not retrieved.",digitalTwinEntity.getTwinCode()));
        }

        VirtualFunction virtualFunction = new VirtualFunction(digitalTwin, name);
        virtualFunction.setAbilityCode(digitalTwinEntity.getAbilityCode());
        virtualFunction.setEntityCode(digitalTwinEntity.getEntityCode());

        return virtualFunction;
    }

    @Override
    public String getClassName() {
        return "DigitalEntity";
    }


    @Override
    public String toString() {

        return javaObject.toString();
    }

    private DigitalTwinEntity getEntity() {

        return (DigitalTwinEntity) javaObject;
    }
}
