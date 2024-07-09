package com.zb.kl.kldtmetadata.utils;

import com.fasterxml.jackson.core.*;
import com.fasterxml.jackson.core.util.DefaultIndenter;
import com.fasterxml.jackson.core.util.DefaultPrettyPrinter;
import com.fasterxml.jackson.databind.*;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.zb.kl.kldtmetadata.metadata.DataSchemaDefinition;
import com.zb.kl.kldtmetadata.metadata.FieldDefinition;
import com.zb.kl.kldtmetadata.types.DataType;
import com.zb.kl.kldtmetadata.types.basictypes.IBasicType;
import com.zb.kl.kldtmetadata.types.collections.KVCollection;
import org.apache.commons.lang3.StringUtils;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.*;

public final class JSONUtilitiesBase {
    private static final String ARRAY_PROPERTY = "array";
    private final ObjectMapper _mapper;
    private final ObjectMapper _sortedMapper;
    private final JsonFactory _factory;
    private final ObjectReader _jsonObjectReader;
    private final ObjectReader _jsonArrayReader;
    private final ObjectWriter _jsonWriter;
    private final ObjectWriter _sortedJsonWriter;
    JSONUtilitiesBase _instance;
    private Logger _logger = LoggerFactory.getLogger(JSONUtilitiesBase.class);

    JSONUtilitiesBase(JsonFactory factory) {
        this._factory = factory;
        this._factory.enable(JsonParser.Feature.ALLOW_SINGLE_QUOTES);
        this._factory.enable(JsonParser.Feature.ALLOW_TRAILING_COMMA);
        this._mapper = new ObjectMapper(this._factory);
        this._mapper.configure(JsonParser.Feature.ALLOW_SINGLE_QUOTES, true);
        this._mapper.configure(JsonParser.Feature.ALLOW_TRAILING_COMMA, true);
        this._mapper.configure(JsonParser.Feature.ALLOW_UNQUOTED_FIELD_NAMES, true);
        this._mapper.configure(SerializationFeature.FAIL_ON_EMPTY_BEANS, false);
        this._mapper.configure(SerializationFeature.FLUSH_AFTER_WRITE_VALUE, true);
        this._mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
        this._mapper.registerModule(new JsonOrgModule());
        this._mapper.configure(JsonGenerator.Feature.AUTO_CLOSE_TARGET, false);
        this._jsonObjectReader = this._mapper.readerFor(JSONObject.class);
        this._jsonArrayReader = this._mapper.readerFor(JSONArray.class);
        this._jsonWriter = this._mapper.writer();
        this._sortedMapper = new ObjectMapper(this._factory);
        this._sortedMapper.configure(SerializationFeature.FAIL_ON_EMPTY_BEANS, false);
        this._sortedMapper.configure(JsonParser.Feature.ALLOW_SINGLE_QUOTES, true);
        this._sortedMapper.configure(JsonParser.Feature.ALLOW_TRAILING_COMMA, true);
        this._sortedMapper.configure(SerializationFeature.FLUSH_AFTER_WRITE_VALUE, true);
        this._sortedMapper.configure(JsonGenerator.Feature.AUTO_CLOSE_TARGET, false);
        this._sortedMapper.registerModule(new JsonOrgModule());
        this._sortedMapper.registerModule(new DtJsonModule());
        this._sortedJsonWriter = this._sortedMapper.writer();
    }

    ObjectMapper getObjectMapper() {
        return this._mapper;
    }

    ObjectNode createObjectNode() {
        return this._mapper.createObjectNode();
    }

    ArrayNode createArrayNode() {
        return this._mapper.createArrayNode();
    }

    JsonNode convertJSONObject(JSONObject jsonObject) {
        return this.getObjectMapper().valueToTree(jsonObject);
    }

    JSONObject convertJsonNodeObject(JsonNode jsonNode) {
        try {
            return this.getObjectMapper().treeToValue(jsonNode, JSONObject.class);
        } catch (JsonProcessingException e) {
            return null;
        }
    }

    JsonNode convertJSONArray(JSONArray jsonArray) {
        return this.getObjectMapper().valueToTree(jsonArray);
    }

    JSONArray convertJsonNodeArray(String tagName, JsonNode jsonNode) {
        try {
            return this.getObjectMapper().treeToValue(jsonNode, JSONArray.class);
        } catch (JsonProcessingException e) {
            return null;
        }
    }

    ObjectWriter getDefaultWriter() {
        return this._jsonWriter;
    }

    ObjectReader getReader() {
        return this._jsonObjectReader;
    }

    ObjectReader getArrayReader() {
        return this._jsonArrayReader;
    }

    private JSONObject createJSON() {
        return new JSONObject();
    }

    private JSONArray createJSONArray() {
        return new JSONArray();
    }

    boolean isJSONArray(String content) {
        return StringUtils.isNotBlank(content) && content.indexOf('[') == 0;
    }

    JSONArray readJSONArray(String content) {
        try {
            return this.getArrayReader().readValue(content);
        } catch (Exception e) {
            return this.createJSONArray();
        }
    }

    JSONObject wrapJSONArray(JSONArray jsonArray) throws JSONException {
        JSONObject jsonContainer = this.createJSON();
        jsonContainer.put(ARRAY_PROPERTY, jsonArray);
        return jsonContainer;
    }

    JSONObject readJSON(String content) {

        try {

            if (StringUtils.isNotBlank(content)) {

                if (this.isJSONArray(content)) {

                    JSONArray jsonArray = this.getArrayReader().readValue(content);
                    JSONObject jsonContainer = this.createJSON();
                    jsonContainer.put(ARRAY_PROPERTY, jsonArray);

                    return jsonContainer;
                }

                return this.getReader().readValue(content);
            }
        } catch (Exception e) {

            throw new JSONException(e);
        }

        return this.createJSON();
    }

    private ObjectWriter getWriterWithPrettyPrint() {
        DefaultPrettyPrinter pp = new DefaultPrettyPrinter();
        pp.indentObjectsWith(new DefaultIndenter(DefaultIndenter.SYSTEM_LINEFEED_INSTANCE.getIndent(), "\n"));
        ObjectWriter writerWithPrettyPrint = this._sortedJsonWriter.with(pp);
        return writerWithPrettyPrint;
    }

    String writeJSON(JSONObject jsonObject) {
        try {
            return this.getDefaultWriter().writeValueAsString(jsonObject);
        } catch (Exception e) {
            return null;
        }
    }

    String writeJSONSorted(SortedJSONObject sortedJsonObject) {
        try {
            return this._sortedJsonWriter.writeValueAsString(sortedJsonObject);
        } catch (Exception e) {
            throw new JSONException(e.getMessage(), e);
        }
    }

    private void writeJSON(JSONObject jsonObject, JsonGenerator generator) throws Exception {
        this.getDefaultWriter().writeValue(generator, jsonObject);
    }

    String writeJSONArray(JSONArray jsonArray) {
        try {
            return this.getDefaultWriter().writeValueAsString(jsonArray);
        } catch (Exception e) {
            return null;
        }
    }

    private void printJSON(PrintWriter writer, JSONObject jsonObject) throws Exception {
        this.getDefaultWriter().writeValue(writer, jsonObject);
        writer.println();
    }

    private void printJSONFormatted(PrintWriter writer, JSONObject jsonObject) throws Exception {
        this.getWriterWithPrettyPrint().writeValue(writer, jsonObject);
        writer.println();
    }

    private JsonGenerator createGenerator(Writer writer) throws Exception {
        JsonGenerator generator = this._factory.createGenerator(writer);
        try (generator) {
            return generator.configure(JsonGenerator.Feature.FLUSH_PASSED_TO_STREAM, true);
        } catch (IOException e) {
            this._logger.error("Failed to construct JsonGenerator: " + e.getMessage());
        }
        return null;
    }

    private JsonGenerator createGenerator(OutputStream stream) throws Exception {
        JsonGenerator generator = this._factory.createGenerator(stream);
        try (generator) {
            return generator.configure(JsonGenerator.Feature.FLUSH_PASSED_TO_STREAM, true);
        } catch (IOException e) {
            this._logger.error("Failed to construct JsonGenerator: " + e.getMessage());
        }
        return null;
    }

    private JsonParser createParser(Reader reader) throws Exception {
        return this._factory.createParser(reader);
    }

    private JsonParser createParser(InputStream stream) throws Exception {
        return this._factory.createParser(stream);
    }

    JsonParser createParser(String string) throws Exception {
        return this._factory.createParser(string);
    }

    KVCollection readKVCollectionFromString(String jsonString, DataSchemaDefinition dataSchema) throws Exception {
        JsonParser parser = this._factory.createParser(jsonString);
        return this.readKVCollectionFromParser(parser, dataSchema);
    }

    KVCollection readKVCollectionFromParser(JsonParser parser, DataSchemaDefinition dataSchema) throws Exception {

        KVCollection rawValues = new KVCollection();
        JsonToken t = parser.nextToken();
        if (t == JsonToken.START_OBJECT) {
            t = parser.nextToken();
        }
        while (t == JsonToken.FIELD_NAME) {
            String fieldName = parser.getCurrentName();
            FieldDefinition fieldDefinition = dataSchema.getFieldDefinition(fieldName);
            Object rawValue = null;
            t = parser.nextToken();
            try {
                switch (t) {
                    case START_OBJECT:
                        rawValue = parser.readValueAs(JSONObject.class);
                        break;
                    case START_ARRAY:
                        rawValue = parser.readValueAs(JSONArray.class);
                        break;
                    case VALUE_STRING:
                        rawValue = parser.getText();
                        break;
                    case VALUE_TRUE:
                        rawValue = true;
                        break;
                    case VALUE_FALSE:
                        rawValue = false;
                        break;
                    case VALUE_NUMBER_INT:
                    case VALUE_NUMBER_FLOAT:
                        rawValue = parser.getNumberValue();
                        break;
                    default:
                        break;
                }
            } catch (Exception e) {
                this._logger.error("Failed to construct JSONObject: " + e.getMessage());
            }
            if (fieldDefinition != null && rawValue != null) {
                try {
                    rawValues.put(fieldName, DataType.convertToPrimitive(rawValue, fieldDefinition.getDataType()));
                } catch (Exception eConvert) {
                    this._logger.error("Unable to convert field " + fieldName + " to " + fieldDefinition.getDataType());
                }
            }
            t = parser.nextToken();
        }
        KVCollection values = new KVCollection();
        for (FieldDefinition field : dataSchema.getFields()) {
            IBasicType oValue = rawValues.get(field.getName());
            if (oValue != null) {
                IBasicType newValue = null;
                if (oValue.getDataType() == DataType.lookup(field.getDataType())) {
                    values.put(field.getName(), oValue);
                    continue;
                }
                try {
                    newValue = DataType.convertToPrimitive(oValue, field.getDataType());
                    if (newValue == null) {
                        continue;
                    }
                    values.put(field.getName(), newValue);
                } catch (Exception eConvert) {
                    if (field.getDefaultValue() == null) {
                        continue;
                    }
                    values.put(field.getName(), field.getDefaultValue());
                }
                continue;
            }
            if (field.getDefaultValue() == null) {
                continue;
            }
            values.put(field.getName(), field.getDefaultValue());
        }
        return values;
    }

    private KVCollection readCompressedKVCollectionFromString(String jsonString, DataSchemaDefinition dataSchema) throws Exception {
        JsonParser parser = this._factory.createParser(jsonString);
        return this.readKVCollectionFromParser(parser, dataSchema);
    }

    private KVCollection readCompressedKVCollectionFromParser(JsonParser parser, DataSchemaDefinition dataSchema) throws Exception {
        FieldDefinition field;
        FieldDefinition[] fields = dataSchema.getFields().toArray(new FieldDefinition[0]);
        KVCollection rawValues = new KVCollection();
        JsonToken t = parser.nextToken();
        if (t == JsonToken.START_OBJECT) {
            t = parser.nextToken();
        }
        while (t == JsonToken.FIELD_NAME) {
            String compressedFieldName = parser.getCurrentName();
            int fieldIndex = Integer.parseInt(compressedFieldName.substring(1));
            field = fields[fieldIndex];
            Object rawValue = null;
            t = parser.nextToken();
            try {
                switch (t) {
                    case START_OBJECT:
                        rawValue = parser.readValueAs(JSONObject.class);
                        break;
                    case START_ARRAY:
                        rawValue = parser.readValueAs(JSONArray.class);
                        break;
                    case VALUE_STRING:
                        rawValue = parser.getText();
                        break;
                    case VALUE_TRUE:
                        rawValue = true;
                        break;
                    case VALUE_FALSE:
                        rawValue = false;
                        break;
                    case VALUE_NUMBER_INT:
                    case VALUE_NUMBER_FLOAT:
                        rawValue = parser.getNumberValue();
                        break;
                    default:
                        break;
                }
            } catch (Exception e) {
                this._logger.error("Failed to construct JSONObject: " + e.getMessage());
            }
            if (field != null && rawValue != null) {
                try {
                    rawValues.put(field.getName(), DataType.convertToPrimitive(rawValue, field.getDataType()));
                } catch (Exception eConvert) {
                    this._logger.error("Unable to convert field " + field.getName() + " to " + field.getDataType());
                }
            }
            t = parser.nextToken();
        }
        KVCollection values = new KVCollection();
        for (int i = 0; i < fields.length; ++i) {
            field = fields[i];
            IBasicType oValue = rawValues.get(field.getName());
            if (oValue != null) {
                IBasicType newValue = null;
                if (oValue.getDataType() == DataType.fromFriendlyName(field.getDataType())) {
                    values.put(field.getName(), oValue);
                    continue;
                }
                try {
                    newValue = DataType.convertToPrimitive(oValue, field.getDataType());
                    if (newValue == null) {
                        continue;
                    }
                    values.put(field.getName(), newValue);
                } catch (Exception eConvert) {
                    if (field.getDefaultValue() == null) {
                        continue;
                    }
                    values.put(field.getName(), field.getDefaultValue());
                }
                continue;
            }
            if (field.getDefaultValue() == null) {
                continue;
            }
            values.put(field.getName(), field.getDefaultValue());
        }
        return values;
    }


    JsonNode getChildNodeByTagName(ObjectNode rootNode, String tagName) {
        try {
            JsonNode tagNode = null;
            rootNode.findPath(tagName);
            if (rootNode.has(tagName)) {
                tagNode = rootNode.get(tagName);
            }
            if (tagNode != null && !tagNode.isMissingNode()) {
                return tagNode;
            }
        } catch (Exception tagNode) {
            // empty catch block
        }
        return null;
    }

    public JSONObject getJSONObjectValue(IBasicType<?, ?> iprimitive) {
        if (iprimitive != null) {
            if (iprimitive.getDataType() == DataType.JSON) {
                return (JSONObject) iprimitive.getValue();
            }
            return this.readJSON(iprimitive.getStringValue());
        }
        return null;
    }

}

