package com.zb.kl.kldtmetadata.utils;

import com.fasterxml.jackson.core.JsonFactory;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.ObjectReader;
import com.fasterxml.jackson.databind.ObjectWriter;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.zb.kl.kldtmetadata.metadata.DataSchemaDefinition;
import com.zb.kl.kldtmetadata.types.basictypes.IBasicType;
import com.zb.kl.kldtmetadata.types.collections.KVCollection;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

public final class JSONUtilities {

    public static final String ARRAY_PROPERTY = "array";
    private static final JSONUtilitiesBase _baseInstance;

    static {
        _baseInstance = new JSONUtilitiesBase(new JsonFactory());
    }

    private JSONUtilities() {
    }

    public static ObjectMapper getObjectMapper() {
        return _baseInstance.getObjectMapper();
    }

    public static ObjectNode createObjectNode() {
        return _baseInstance.createObjectNode();
    }

    public static ArrayNode createArrayNode() {
        return _baseInstance.createArrayNode();
    }

    public static JsonNode convertJSONObject(JSONObject jsonObject) {
        return _baseInstance.convertJSONObject(jsonObject);
    }

    public static JSONObject convertJsonNodeObject(JsonNode jsonNode) {
        return _baseInstance.convertJsonNodeObject(jsonNode);
    }

    public static JsonNode convertJSONArray(JSONArray jsonArray) {
        return _baseInstance.convertJSONArray(jsonArray);
    }

    public static JSONArray convertJsonNodeArray(String tagName, JsonNode jsonNode) {
        return _baseInstance.convertJsonNodeArray(tagName, jsonNode);
    }

    public static ObjectWriter getDefaultWriter() {
        return _baseInstance.getDefaultWriter();
    }

    public static ObjectReader getReader() {
        return _baseInstance.getReader();
    }

    public static ObjectReader getArrayReader() {
        return _baseInstance.getArrayReader();
    }

    public static JSONObject createJSON() {
        return new JSONObject();
    }

    public static JSONArray createJSONArray() {
        return new JSONArray();
    }

    public static boolean isJSONArray(String content) {
        return _baseInstance.isJSONArray(content);
    }

    public static JSONArray readJSONArray(String content) {
        return _baseInstance.readJSONArray(content);
    }

    public static JSONObject wrapJSONArray(JSONArray jsonArray) throws JSONException {
        return _baseInstance.wrapJSONArray(jsonArray);
    }

    public static JSONObject readJSON(String content) {
        return _baseInstance.readJSON(content);
    }

    /*public static String writeJSONFormatted(JSONObject jsonObject) {
      return _baseInstance.writeJSONFormatted(jsonObject);
    }*/
    public static String writeJSONSorted(JSONObject jsonObject) {
        SortedJSONObject sortedJson = new SortedJSONObject(jsonObject);
        return _baseInstance.writeJSONSorted(sortedJson);
    }

    public static String writeJSON(JSONObject jsonObject) {
        return _baseInstance.writeJSON(jsonObject);
    }

    public static String writeJSONArray(JSONArray jsonArray) {
        return _baseInstance.writeJSONArray(jsonArray);
    }

    public static JsonParser createParser(String string) throws Exception {
        return _baseInstance.createParser(string);
    }

    public static KVCollection readCompressedKVCollectionFromString(String jsonString, DataSchemaDefinition dataSchema) throws Exception {
        return _baseInstance.readKVCollectionFromString(jsonString, dataSchema);
    }

    public static KVCollection readKVCollectionFromParser(JsonParser parser, DataSchemaDefinition dataSchema) throws Exception {
        return _baseInstance.readKVCollectionFromParser(parser, dataSchema);
    }

    public static JsonNode getChildNodeByTagName(ObjectNode rootNode, String tagName) {
        return _baseInstance.getChildNodeByTagName(rootNode, tagName);
    }

    public static JSONObject getJSONObjectValue(IBasicType iprimitive, boolean createIfNull) {
        JSONObject jsonObject = _baseInstance.getJSONObjectValue(iprimitive);
        if (jsonObject == null && createIfNull) {
            jsonObject = JSONUtilities.createJSON();
        }
        return jsonObject;
    }

  /*public static Element getJSONContentElement(Document doc, JSONObject jsonContent) throws JSONException {
    Element eJSONContent = doc.createElement("content");
    CDATASection content = doc.createCDATASection(JSONUtilities.writeJSONFormatted(jsonContent));
    eJSONContent.appendChild(content);
    return eJSONContent;
  }*/

    public static void validateJSON(String content) throws Exception {
        if (!(content.charAt(0) == '{' && content.endsWith("}") || content.charAt(0) == '[' && content.endsWith("]"))) {
            throw new Exception("JSON must begin and end with either {} or [].");
        }
        ObjectMapper mapper = new ObjectMapper();
        mapper.readTree(content);
    }
}

