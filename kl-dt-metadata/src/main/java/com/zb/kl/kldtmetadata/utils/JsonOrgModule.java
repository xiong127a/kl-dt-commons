package com.zb.kl.kldtmetadata.utils;

import com.fasterxml.jackson.core.json.PackageVersion;
import com.fasterxml.jackson.databind.module.SimpleModule;
import com.fasterxml.jackson.datatype.jsonorg.JSONArrayDeserializer;
import com.fasterxml.jackson.datatype.jsonorg.JSONObjectDeserializer;
import com.fasterxml.jackson.datatype.jsonorg.JSONObjectSerializer;
import org.json.JSONArray;
import org.json.JSONObject;

public class JsonOrgModule extends SimpleModule {

    private static final String NAME = "JsonOrgModule";

    public JsonOrgModule() {

        super(NAME, PackageVersion.VERSION);
        this.addDeserializer(JSONArray.class, JSONArrayDeserializer.instance);
        this.addDeserializer(JSONObject.class, JSONObjectDeserializer.instance);
        this.addSerializer(JSONArraySerializer.INSTANCE);
        this.addSerializer(JSONObjectSerializer.instance);
    }
}

