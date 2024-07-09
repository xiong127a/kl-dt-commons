package com.zb.kl.kldtmetadata.utils;

//import com.fasterxml.jackson.core.Version;

import com.fasterxml.jackson.core.json.PackageVersion;
import com.fasterxml.jackson.databind.module.SimpleModule;
import com.fasterxml.jackson.datatype.jsonorg.JSONArrayDeserializer;
import org.json.JSONArray;

public class DtJsonModule extends SimpleModule {

    private static final long serialVersionUID = 1L;
    private static final String NAME = "DtJsonOrgModule";

    public DtJsonModule() {
        super(NAME, PackageVersion.VERSION);
        this.addDeserializer(JSONArray.class, JSONArrayDeserializer.instance);
        this.addDeserializer(SortedJSONObject.class, SortedJSONObjectDeserializer.INSTANCE);
        this.addSerializer(JSONArraySerializer.INSTANCE);
        this.addSerializer(SortedJSONObjectSerializer.INSTANCE);
    }
}

