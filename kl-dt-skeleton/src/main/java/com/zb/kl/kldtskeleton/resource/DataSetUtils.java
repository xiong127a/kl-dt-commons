package com.zb.kl.kldtskeleton.resource;


import com.zb.kl.kldtmetadata.metadata.annotations.KLResources;
import com.zb.kl.kldtmetadata.metadata.annotations.KLServiceDefinition;
import com.zb.kl.kldtmetadata.metadata.annotations.KLServiceParameter;
import com.zb.kl.kldtmetadata.metadata.annotations.KLServiceResult;
import com.zb.kl.kldtmetadata.types.DataSet;
import com.zb.kl.kldtmetadata.types.DataType;
import com.zb.kl.kldtmetadata.types.data.filters.*;
import com.zb.kl.kldtskeleton.skeleton.ResourceModel;
import org.json.JSONObject;

import java.util.Arrays;

@KLResources(code = "DataSetUtils", description = "DataSet utils")
public class DataSetUtils extends ResourceModel {
    private static final String INVALID_LOG = "Invalid Field Name In Filter: ";

    @KLServiceDefinition(code = "createDataSet", name = "createDataSet", description = "Create an empty DataSet")
    @KLServiceResult(code = "result", name = "result", description = "Resultant data", dataType = "DATASET")
    public DataSet createDataSet() {

        return new DataSet();
    }

    @KLServiceDefinition(code = "fromJSON", name = "fromJSON", description = "Convert JSON into a DataSet")
    @KLServiceResult(code = "result", name = "result", description = "Resultant data", dataType = "DATASET")
    public DataSet fromJSON(
            @KLServiceParameter(code = "json", name = "json", description = "JSON content", dataType = "JSON") JSONObject json
    ) throws Exception {

        return DataSet.fromJSON(json);
        //return JSONObject.parseObject(JSONObject.toJSONString(json), DataSet.class);
    }

    @KLServiceDefinition(code = "clone", name = "clone", description = "Clone a data set")
    @KLServiceResult(code = "result", name = "result", description = "Resultant data", dataType = "DATASET")
    public DataSet clone(
            @KLServiceParameter(code = "dataset", name = "dataset", description = "Data set to clone", dataType = "DATASET") DataSet dataset
    ) throws Exception {

        if (null != dataset) {

            return dataset.clone();
        }

        return new DataSet();
    }

    @KLServiceDefinition(code = "topN", name = "topN", description = "Returns the top n rows")
    @KLServiceResult(code = "result", name = "result", description = "Resultant data set", dataType = "DATASET")
    public DataSet topN(
            @KLServiceParameter(code = "dataset", name = "dataset", description = "Data set to truncate", dataType = "DATASET") DataSet dataset,
            @KLServiceParameter(code = "maxItems", name = "maxItems", description = "Number of rows to return", dataType = "INT", extraInfos = {"defaultValue:10"}
            ) Integer maxItems) throws Exception {
        return dataset.topNToNewDataSet(maxItems.intValue());
    }

    @KLServiceDefinition(code = "setFilter", name = "setFilter", description = "Set of values filter")
    @KLServiceResult(code = "result", name = "result", description = "Resultant data", dataType = "DATASET")
    public DataSet setFilter(
            @KLServiceParameter(code = "dataset", name = "dataset", description = "Data set to filter", dataType = "DATASET") DataSet dataset,
            @KLServiceParameter(code = "fieldCode", name = "fieldCode", description = "Field code on which to filter", dataType = "STRING") String fieldCode,
            @KLServiceParameter(code = "matchValues", name = "matchValues", description = "Semicolon separated list of values to match", dataType = "STRING") String matchValues,
            @KLServiceParameter(code = "inclusive", name = "inclusive", description = "Include or exclude matching rows", dataType = "BOOLEAN", extraInfos = {"defaultValue:true"}) Boolean inclusive) throws Exception {
        AndFilterCollection filters = new AndFilterCollection();
        if (dataset.getField(fieldCode) == null) {

            throw new Exception(INVALID_LOG + fieldCode);
        }

        filters.addFilter(new SetFilter(fieldCode, Arrays.asList(matchValues.split(";")), inclusive));

        return dataset.filterRowsToNewTable(filters);
    }

    @KLServiceDefinition(code = "likeFilter", name = "likeFilter", description = "Pattern matching filter")
    @KLServiceResult(code = "result", name = "result", description = "Resultant data", dataType = "DATASET")
    public DataSet likeFilter(
            @KLServiceParameter(code = "dataset", name = "dataset", description = "Data set to filter", dataType = "DATASET") DataSet dataset,
            @KLServiceParameter(code = "fieldCode", name = "fieldCode", description = "Field code on which to filter", dataType = "STRING") String fieldCode,
            @KLServiceParameter(code = "pattern", name = "pattern", description = "Pattern to match", dataType = "STRING") String pattern,
            @KLServiceParameter(code = "inclusive", name = "inclusive", description = "Include or exclude matching rows", dataType = "BOOLEAN", extraInfos = {"defaultValue:true"}) Boolean inclusive) throws Exception {

        AndFilterCollection filters = new AndFilterCollection();
        if (dataset.getField(fieldCode) == null) {

            throw new Exception(INVALID_LOG + fieldCode);
        }

        filters.addFilter(new LikeFilter(fieldCode, pattern, true, inclusive, false));

        return dataset.filterRowsToNewTable(filters);
    }

    @KLServiceDefinition(code = "regexFilter", name = "regexFilter", description = "Pattern matching filter")
    @KLServiceResult(code = "result", name = "result", description = "Resultant data", dataType = "DATASET")
    public DataSet regexFilter(
            @KLServiceParameter(code = "dataset", name = "dataset", description = "Data set to filter", dataType = "DATASET") DataSet dataset,
            @KLServiceParameter(code = "fieldCode", name = "fieldCode", description = "Field code on which to filter", dataType = "STRING") String fieldCode,
            @KLServiceParameter(code = "pattern", name = "pattern", description = "Pattern to match", dataType = "STRING") String pattern,
            @KLServiceParameter(code = "inclusive", name = "inclusive", description = "Include or exclude matching rows", dataType = "BOOLEAN", extraInfos = {"defaultValue:true"}) Boolean inclusive) throws Exception {

        AndFilterCollection filters = new AndFilterCollection();
        if (dataset.getField(fieldCode) == null) {

            throw new Exception(INVALID_LOG + fieldCode);
        }

        filters.addFilter(new LikeFilter(fieldCode, pattern, false, inclusive, true));

        return dataset.filterRowsToNewTable(filters);
    }

    @KLServiceDefinition(code = "betweenFilter", name = "betweenFilter", description = "Range filter")
    @KLServiceResult(code = "result", name = "result", description = "Resultant data", dataType = "DATASET")
    public DataSet betweenFilter(
            @KLServiceParameter(code = "dataset", name = "dataset", description = "Data set to filter", dataType = "DATASET") DataSet dataset,
            @KLServiceParameter(code = "fieldCode", name = "fieldCode", description = "Field code on which to filter", dataType = "STRING") String fieldCode,
            @KLServiceParameter(code = "minValue", name = "minValue", description = "Minimum value for range", dataType = "STRING") String minValue,
            @KLServiceParameter(code = "maxValue", name = "maxValue", description = "Maximum value for range", dataType = "STRING") String maxValue,
            @KLServiceParameter(code = "inclusive", name = "inclusive", description = "Include or exclude matching rows", dataType = "BOOLEAN", extraInfos = {"defaultValue:true"}) Boolean inclusive) throws Exception {

        AndFilterCollection filters = new AndFilterCollection();
        if (dataset.getField(fieldCode) == null) {

            throw new Exception(INVALID_LOG + fieldCode);
        }
        filters.addFilter(new BetweenFilter(fieldCode,
                DataType.convertToPrimitive(minValue, dataset.getField(fieldCode).getDataType()).getValue(),
                DataType.convertToPrimitive(maxValue, dataset.getField(fieldCode).getDataType()).getValue(),
                inclusive));

        return dataset.filterRowsToNewTable(filters);
    }

    @KLServiceDefinition(code = "geFilter", name = "geFilter", description = "Greater than or equal filter")
    @KLServiceResult(code = "result", name = "result", description = "Resultant data", dataType = "DATASET")
    public DataSet geFilter(
            @KLServiceParameter(code = "dataset", name = "dataset", description = "Data set to filter", dataType = "DATASET") DataSet dataset,
            @KLServiceParameter(code = "fieldCode", name = "fieldCode", description = "Field code on which to filter", dataType = "STRING") String fieldCode,
            @KLServiceParameter(code = "value", name = "value", description = "Value to compare", dataType = "STRING") String value) throws Exception {

        AndFilterCollection filters = new AndFilterCollection();
        if (dataset.getField(fieldCode) == null) {

            throw new Exception(INVALID_LOG + fieldCode);
        }

        filters.addFilter(new RangeFilter(fieldCode, RangeFilter.Type.GE, DataType.convertToPrimitive(value, dataset.getField(fieldCode).getDataType()).getValue()));

        return dataset.filterRowsToNewTable(filters);
    }

    @KLServiceDefinition(code = "gtFilter", name = "gtFilter", description = "Greater than filter")
    @KLServiceResult(code = "result", name = "result", description = "Resultant data", dataType = "DATASET")
    public DataSet gtFilter(
            @KLServiceParameter(code = "dataset", name = "dataset", description = "Data set to filter", dataType = "DATASET") DataSet dataset,
            @KLServiceParameter(code = "fieldCode", name = "fieldCode", description = "Field code on which to filter", dataType = "STRING") String fieldCode,
            @KLServiceParameter(code = "value", name = "value", description = "Value to compare", dataType = "STRING") String value) throws Exception {

        AndFilterCollection filters = new AndFilterCollection();
        if (dataset.getField(fieldCode) == null) {

            throw new Exception(INVALID_LOG + fieldCode);
        }

        filters.addFilter(new RangeFilter(fieldCode, RangeFilter.Type.GT, DataType.convertToPrimitive(value, dataset.getField(fieldCode).getDataType()).getValue()));

        return dataset.filterRowsToNewTable(filters);
    }

    @KLServiceDefinition(code = "leFilter", name = "leFilter", description = "Less than or equal filter")
    @KLServiceResult(code = "result", name = "result", description = "Resultant data", dataType = "DATASET")
    public DataSet leFilter(
            @KLServiceParameter(code = "dataset", name = "dataset", description = "Data set to filter", dataType = "DATASET") DataSet dataset,
            @KLServiceParameter(code = "fieldCode", name = "fieldCode", description = "Field code on which to filter", dataType = "STRING") String fieldCode,
            @KLServiceParameter(code = "value", name = "value", description = "Value to compare", dataType = "STRING") String value) throws Exception {

        AndFilterCollection filters = new AndFilterCollection();
        if (dataset.getField(fieldCode) == null) {

            throw new Exception(INVALID_LOG + fieldCode);
        }

        filters.addFilter(new RangeFilter(fieldCode, RangeFilter.Type.LE, DataType.convertToPrimitive(value, dataset.getField(fieldCode).getDataType()).getValue()));

        return dataset.filterRowsToNewTable(filters);
    }

    @KLServiceDefinition(code = "ltFilter", name = "ltFilter", description = "Less than filter")
    @KLServiceResult(code = "result", name = "result", description = "Resultant data", dataType = "DATASET")
    public DataSet ltFilter(
            @KLServiceParameter(code = "dataset", name = "dataset", description = "Data set to filter", dataType = "DATASET") DataSet dataset,
            @KLServiceParameter(code = "fieldCode", name = "fieldCode", description = "Field code on which to filter", dataType = "STRING") String fieldCode,
            @KLServiceParameter(code = "value", name = "value", description = "Value to compare", dataType = "STRING") String value) throws Exception {

        AndFilterCollection filters = new AndFilterCollection();
        if (dataset.getField(fieldCode) == null) {

            throw new Exception(INVALID_LOG + fieldCode);
        }

        filters.addFilter(new RangeFilter(fieldCode, RangeFilter.Type.LT, DataType.convertToPrimitive(value, dataset.getField(fieldCode).getDataType()).getValue()));

        return dataset.filterRowsToNewTable(filters);
    }

    @KLServiceDefinition(code = "eqFilter", name = "eqFilter", description = "Equality filter with case sensitivity flag")
    @KLServiceResult(code = "result", name = "result", description = "Resultant data", dataType = "DATASET")
    public DataSet eqFilter(
            @KLServiceParameter(code = "dataset", name = "dataset", description = "Data set to filter", dataType = "DATASET") DataSet dataset,
            @KLServiceParameter(code = "fieldCode", name = "fieldCode", description = "Field code on which to filter", dataType = "STRING") String fieldCode,
            @KLServiceParameter(code = "value", name = "value", description = "Value to compare", dataType = "STRING") String value,
            @KLServiceParameter(code = "isCaseSensitive", name = "isCaseSensitive", description = "Flag to turn case sensitivity on/off", dataType = "BOOLEAN", extraInfos = {"defaultValue:false"}) Boolean isCaseSensitive) throws Exception {

        AndFilterCollection filters = new AndFilterCollection();
        if (dataset.getField(fieldCode) == null) {

            throw new Exception(INVALID_LOG + fieldCode);
        }

        filters.addFilter(new RangeFilter(fieldCode, RangeFilter.Type.EQ, DataType.convertToPrimitive(value, dataset.getField(fieldCode).getDataType()).getValue(), isCaseSensitive));

        return dataset.filterRowsToNewTable(filters);
    }

    @KLServiceDefinition(code = "neFilter", name = "neFilter", description = "Not equal filter")
    @KLServiceResult(code = "result", name = "result", description = "Resultant data", dataType = "DATASET")
    public DataSet neFilter(
            @KLServiceParameter(code = "dataset", name = "dataset", description = "Data set to filter", dataType = "DATASET") DataSet dataset,
            @KLServiceParameter(code = "fieldCode", name = "fieldCode", description = "Field code on which to filter", dataType = "STRING") String fieldCode,
            @KLServiceParameter(code = "value", name = "value", description = "Value to compare", dataType = "STRING") String value) throws Exception {

        AndFilterCollection filters = new AndFilterCollection();
        if (dataset.getField(fieldCode) == null) {

            throw new Exception(INVALID_LOG + fieldCode);
        }

        filters.addFilter(new RangeFilter(fieldCode, RangeFilter.Type.NE, DataType.convertToPrimitive(value, dataset.getField(fieldCode).getDataType()).getValue()));

        return dataset.filterRowsToNewTable(filters);
    }

}
