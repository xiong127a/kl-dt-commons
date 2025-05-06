package com.zb.kl.kldtskeleton.handlers.adapters;

import com.zb.kl.kldtcommons.entity.DigitalTwinEntity;
import com.zb.kl.kldtmetadata.types.DataSet;
import com.zb.kl.kldtmetadata.types.collections.KVCollection;
import com.zb.kl.kldtskeleton.entity.AssociationEntity;
import com.zb.kl.kldtskeleton.entity.DigitalThreadEntity2;
import com.zb.kl.kldtskeleton.managers.DigitalTwinManager;
import com.zb.kl.kldtskeleton.skeleton.AspectModel;
import com.zb.kl.kldtskeleton.skeleton.BaseSkeleton;
import com.zb.kl.kldtskeleton.skeleton.DigitalTwin;
import org.joda.time.DateTime;
import org.json.JSONArray;
import org.json.JSONObject;
import org.mozilla.javascript.*;
import org.w3c.dom.Document;

import java.util.List;
import java.util.Map;

public final class JavaScriptWrapFactory extends WrapFactory {

    public JavaScriptWrapFactory() {

        setJavaPrimitiveWrap(false);
    }

    @Override
    public Scriptable wrapAsJavaObject(Context cx, Scriptable scope, Object javaObject, Class staticType) {

        if (javaObject instanceof KVCollection) {

            return new DtKVCollectionAdapter(scope, javaObject, staticType);
        }

        if (javaObject instanceof DataSet) {

            return new DtDataSetAdapter(scope, javaObject, staticType);
        }

        if (javaObject instanceof JSONObject) {

            // TODO 转NativeJSON对象 可以成功，但是感觉没必要
//            return (Scriptable) NativeJSON.parse(cx, scope, javaObject.toString(), (context, scriptable, scriptable1, objects) -> objects[1]);
//            return (Scriptable) NativeJSON.parse(cx, scope, ((JSONObject) javaObject).toString(), null);

            return new DtJSONObjectAdapter(scope, javaObject, staticType);
        }

        if (javaObject instanceof JSONArray) {

            // TODO 转NativeJSON对象 没走到过这一步
//            return (Scriptable)NativeJSON.parse(cx, scope, javaObject.toString(), (context, scriptable, scriptable1, objects) -> objects);
//            return (Scriptable) NativeJSON.parse(cx, scope, ((JSONArray) javaObject).toString(), null);

            return new DtJSONArrayAdapter(scope, javaObject, staticType);
        }

        if (javaObject instanceof DigitalTwin) {

            return new DigitalTwinAdapter(scope, javaObject, staticType);
        }

        if (javaObject instanceof AspectModel) {

            return new AspectModelAdapter(scope, javaObject, staticType);
        }

        if (javaObject instanceof BaseSkeleton) {

            return new BaseEntityAdapter(scope, javaObject, staticType);
        }

        if (javaObject instanceof Map) {

            return new MapAdapter(scope, javaObject, staticType);
        }

        if (javaObject instanceof List) {

            //TODO 转换为NativeArray时，[{a:"a",b:"b"}] 处理失败
//            return new NativeArray(((List)javaObject).toArray());

            return new ListAdapter(scope, javaObject, staticType);
        }

        if (javaObject instanceof Document) {

            Object[] args = {javaObject};

            return cx.newObject(scope, "XML", args);
        }

        if (javaObject instanceof DateTime) {

            Object[] args = {Long.valueOf(((DateTime) javaObject).getMillis())};

            return cx.newObject(scope, "Date", args);
        }

        if (javaObject instanceof AssociationEntity) {

            return new AssociationEntityAdapter(scope, javaObject, staticType);
        }

        // 对象为数字线程时，包装程数字线程适配器
        if (javaObject instanceof DigitalThreadEntity2) {

            return new DigitalThreadEntityAdapter(scope, javaObject, staticType);
        }

        if (javaObject instanceof DigitalTwinEntity digitalTwinEntity) {
            DigitalTwin digitalTwin = DigitalTwinManager.getInstance().getEntity(digitalTwinEntity.getTwinCode());
            DigitalEntityAdapter entityAdapter = new DigitalEntityAdapter(scope, digitalTwin, staticType);
            entityAdapter.setEntityCode(digitalTwinEntity.getEntityCode());
            entityAdapter.setAbilityCode(digitalTwinEntity.getAbilityCode());
            return entityAdapter;
        }

        return new NativeJavaObject(scope, javaObject, staticType);
    }

}
