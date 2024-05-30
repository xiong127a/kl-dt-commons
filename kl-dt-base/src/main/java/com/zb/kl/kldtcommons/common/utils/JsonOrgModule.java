package com.zb.kl.kldtcommons.common.utils;

import com.fasterxml.jackson.core.json.PackageVersion;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.JsonSerializer;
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
    this.addDeserializer(JSONArray.class, (JsonDeserializer) JSONArrayDeserializer.instance);
    this.addDeserializer(JSONObject.class, (JsonDeserializer) JSONObjectDeserializer.instance);
    this.addSerializer((JsonSerializer) JSONArraySerializer.INSTANCE);
    this.addSerializer((JsonSerializer) JSONObjectSerializer.instance);
  }
}

