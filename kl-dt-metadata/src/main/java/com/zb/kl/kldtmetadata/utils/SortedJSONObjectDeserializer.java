package com.zb.kl.kldtmetadata.utils;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonToken;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.deser.std.StdDeserializer;
import com.fasterxml.jackson.datatype.jsonorg.JSONArrayDeserializer;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;

public class SortedJSONObjectDeserializer extends StdDeserializer<SortedJSONObject> {

    public static final SortedJSONObjectDeserializer INSTANCE = new SortedJSONObjectDeserializer();
    private static final long serialVersionUID = 1L;

    public SortedJSONObjectDeserializer() {
        super(SortedJSONObject.class);
    }

    public SortedJSONObject deserialize(JsonParser jp, DeserializationContext ctxt) throws IOException {
        SortedJSONObject ob = new SortedJSONObject();
        JsonToken t = jp.getCurrentToken();
        if (t == JsonToken.START_OBJECT) {
            t = jp.nextToken();
        }
        while (t == JsonToken.FIELD_NAME) {
            block15:
            {
                String fieldName = jp.getCurrentName();
                t = jp.nextToken();
                try {
                    switch (t) {
                        case START_ARRAY:
                            ob.put(fieldName, JSONArrayDeserializer.instance.deserialize(jp, ctxt));
                            break block15;
                        case START_OBJECT:
                            ob.put(fieldName, this.deserialize(jp, ctxt));
                            break block15;
                        case VALUE_STRING:
                            ob.put(fieldName, jp.getText());
                            break block15;
                        case VALUE_NULL:
                            ob.put(fieldName, JSONObject.NULL);
                            break block15;
                        case VALUE_TRUE:
                            ob.put(fieldName, Boolean.TRUE);
                            break block15;
                        case VALUE_FALSE:
                            ob.put(fieldName, Boolean.FALSE);
                            break block15;
                        case VALUE_NUMBER_INT:
                            ob.put(fieldName, jp.getNumberValue());
                            break block15;
                        case VALUE_NUMBER_FLOAT:
                            ob.put(fieldName, jp.getNumberValue());
                            break block15;
                        case VALUE_EMBEDDED_OBJECT:
                            ob.put(fieldName, jp.getEmbeddedObject());
                            break block15;
                        default:
                            break;
                    }
                } catch (JSONException e) {
                    throw ctxt.mappingException("Failed to construct SortedJSONObject: " + e.getMessage());
                }
                throw ctxt.mappingException("Urecognized or unsupported JsonToken type: " + t);
            }
            t = jp.nextToken();
        }
        return ob;
    }

}

