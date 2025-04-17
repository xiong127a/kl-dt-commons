package com.zb.kl.kldtskeleton.js;

import com.zb.kl.kldtmetadata.types.data.queries.queryparam.QueryParamList;
import org.joda.time.DateTime;
import org.mozilla.javascript.Context;
import org.mozilla.javascript.NativeJavaObject;
import org.mozilla.javascript.Scriptable;
import org.mozilla.javascript.WrapFactory;
import org.w3c.dom.Document;


public final class JavaScriptWrapFactory extends WrapFactory {

    public JavaScriptWrapFactory() {

        setJavaPrimitiveWrap(false);
    }

    @Override
    public Scriptable wrapAsJavaObject(Context cx, Scriptable scope, Object javaObject, Class staticType) {

        if (javaObject instanceof Document) {

            Object[] args = {javaObject};

            return cx.newObject(scope, "XML", args);
        }

        if (javaObject instanceof DateTime) {

            Object[] args = {Long.valueOf(((DateTime) javaObject).getMillis())};

            return cx.newObject(scope, "Date", args);
        }

        if(javaObject instanceof QueryParamList){

        }

        if (javaObject instanceof QueryParamList paramList) {

            return new QueryParamListAdapter(scope, paramList, staticType);
        }

        return new NativeJavaObject(scope, javaObject, staticType);
    }

}
