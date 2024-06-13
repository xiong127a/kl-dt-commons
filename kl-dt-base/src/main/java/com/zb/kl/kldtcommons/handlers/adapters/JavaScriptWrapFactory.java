package com.zb.kl.kldtcommons.handlers.adapters;

import com.zb.kl.kldtcommons.managers.RemoteDigitalTwin;
import com.zb.kl.kldtcommons.skeleton.AspectModel;
import com.zb.kl.kldtcommons.skeleton.BaseSkeleton;
import com.zb.kl.kldtcommons.skeleton.DigitalTwin;
import com.zb.kl.kldtcommons.types.DataSet;
import com.zb.kl.kldtcommons.types.collections.KVCollection;
import org.joda.time.DateTime;
import org.json.JSONArray;
import org.json.JSONObject;
import org.mozilla.javascript.Context;
import org.mozilla.javascript.NativeJavaObject;
import org.mozilla.javascript.Scriptable;
import org.mozilla.javascript.WrapFactory;
import org.mozilla.javascript.NativeJSON;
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

            return (Scriptable) NativeJSON.parse(cx, scope, ((JSONObject) javaObject).toString(), null);
            //return new DtJSONObjectAdapter(scope, javaObject, staticType);
        }

        if (javaObject instanceof JSONArray) {

            return (Scriptable) NativeJSON.parse(cx, scope, ((JSONArray) javaObject).toString(), null);
            //return new DtJSONArrayAdapter(scope, javaObject, staticType);
        }

        if (javaObject instanceof RemoteDigitalTwin) {

            return new RemoteDigitalTwinAdapter(scope, javaObject, staticType);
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

          return new ListAdapter(scope, javaObject, staticType);
        }

        if (javaObject instanceof Document) {

          Object[] args = {(Document) javaObject};

          return cx.newObject(scope, "XML", args);
        }

        if (javaObject instanceof DateTime) {

          Object[] args = {new Long(((DateTime) javaObject).getMillis())};

          return cx.newObject(scope, "Date", args);
        }

        return new NativeJavaObject(scope, javaObject, staticType);
    }

}
