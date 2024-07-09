package com.zb.kl.kldtmetadata.utils;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.fasterxml.jackson.databind.jsontype.TypeSerializer;
import com.fasterxml.jackson.databind.ser.std.StdSerializer;
import com.fasterxml.jackson.datatype.jsonorg.JSONObjectSerializer;
import org.json.JSONArray;
import org.json.JSONObject;

import java.io.IOException;
import java.lang.reflect.Type;

public class JSONArraySerializer extends StdSerializer<JSONArray> {

    public static final JSONArraySerializer INSTANCE = new JSONArraySerializer();

    public JSONArraySerializer() {
        super(JSONArray.class);
    }

    public void serialize(JSONArray value, JsonGenerator jgen, SerializerProvider provider) throws IOException {
        jgen.writeStartArray();
        this.serializeContents(value, jgen, provider);
        jgen.writeEndArray();
    }

    public void serializeWithType(JSONArray value, JsonGenerator jgen, SerializerProvider provider, TypeSerializer typeSer) throws IOException {
        typeSer.writeTypePrefixForArray(value, jgen);
        this.serializeContents(value, jgen, provider);
        typeSer.writeTypeSuffixForArray(value, jgen);
    }

    public JsonNode getSchema(SerializerProvider provider, Type typeHint) throws JsonMappingException {
        return this.createSchemaNode("array", true);
    }

    private void serializeContents(JSONArray value, JsonGenerator jgen, SerializerProvider provider) throws IOException {
        int len = value.length();
        for (int i = 0; i < len; ++i) {
            Object ob = value.opt(i);
            if (ob == null || ob == JSONObject.NULL) {
                jgen.writeNull();
                continue;
            }
            Class<?> cls = ob.getClass();
            if (cls == SortedJSONObject.class) {
                SortedJSONObjectSerializer.INSTANCE.serialize((SortedJSONObject) ob, jgen, provider);
                continue;
            }
            if (cls == JSONObject.class) {
                JSONObjectSerializer.instance.serialize((JSONObject) ob, jgen, provider);
                continue;
            }
            if (cls == JSONArray.class) {
                this.serialize((JSONArray) ob, jgen, provider);
                continue;
            }
            if (cls == String.class) {
                jgen.writeString((String) ob);
                continue;
            }
            if (cls == Integer.class) {
                jgen.writeNumber(((Integer) ob).intValue());
                continue;
            }
            if (cls == Long.class) {
                jgen.writeNumber(((Long) ob).longValue());
                continue;
            }
            if (cls == Boolean.class) {
                jgen.writeBoolean(((Boolean) ob).booleanValue());
                continue;
            }
            if (cls == Double.class) {
                jgen.writeNumber(((Double) ob).doubleValue());
                continue;
            }
            if (JSONObject.class.isAssignableFrom(cls)) {
                JSONObjectSerializer.instance.serialize((JSONObject) ob, jgen, provider);
                continue;
            }
            if (JSONArray.class.isAssignableFrom(cls)) {
                this.serialize((JSONArray) ob, jgen, provider);
                continue;
            }
            if (JSONArray.class.isAssignableFrom(cls)) {
                INSTANCE.serialize((JSONArray) ob, jgen, provider);
                continue;
            }
            provider.defaultSerializeValue(ob, jgen);
        }
    }
}

