package com.zb.kl.kldtmetadata.utils;

import com.fasterxml.jackson.core.JsonGenerationException;
import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.fasterxml.jackson.databind.jsontype.TypeSerializer;
import com.fasterxml.jackson.databind.ser.std.StdSerializer;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.lang.reflect.Type;
import java.util.Iterator;

public final class SortedJSONObjectSerializer extends StdSerializer<SortedJSONObject> {

    public static final SortedJSONObjectSerializer INSTANCE = new SortedJSONObjectSerializer();

    private SortedJSONObjectSerializer() {
        super(SortedJSONObject.class);
    }

    public void serialize(SortedJSONObject value, JsonGenerator jgen, SerializerProvider provider) throws IOException {
        jgen.writeStartObject();
        this.serializeContents(value, jgen, provider);
        jgen.writeEndObject();
    }

    public void serializeWithType(SortedJSONObject value, JsonGenerator jgen, SerializerProvider provider, TypeSerializer typeSer) throws IOException {
        typeSer.writeTypePrefixForObject(value, jgen);
        this.serializeContents(value, jgen, provider);
        typeSer.writeTypeSuffixForObject(value, jgen);
    }

    public JsonNode getSchema(SerializerProvider provider, Type typeHint) throws JsonMappingException {
        return this.createSchemaNode("object", true);
    }

    private void serializeContents(SortedJSONObject value, JsonGenerator jgen, SerializerProvider provider) throws IOException {
        Iterator<String> it = value.keys();
        while (it.hasNext()) {
            Object ob;
            String key = it.next();
            try {
                ob = value.get(key);
            } catch (JSONException e) {
                throw new JsonGenerationException(e);
            }
            if (ob == null || ob == JSONObject.NULL) {
                if (!provider.isEnabled(SerializationFeature.WRITE_NULL_MAP_VALUES)) {
                    continue;
                }
                jgen.writeNullField(key);
                continue;
            }
            jgen.writeFieldName(key);
            Class<?> cls = ob.getClass();
            if (cls == SortedJSONObject.class) {
                this.serialize((SortedJSONObject) ob, jgen, provider);
                continue;
            }
            if (cls == JSONArray.class) {
                JSONArraySerializer.INSTANCE.serialize((JSONArray) ob, jgen, provider);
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
            if (SortedJSONObject.class.isAssignableFrom(cls)) {
                this.serialize((SortedJSONObject) ob, jgen, provider);
                continue;
            }
            if (JSONArray.class.isAssignableFrom(cls)) {
                JSONArraySerializer.INSTANCE.serialize((JSONArray) ob, jgen, provider);
                continue;
            }
            provider.defaultSerializeValue(ob, jgen);
        }
    }
}

