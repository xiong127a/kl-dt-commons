package com.zb.kl.kldtmetadata.types.data.queries;

import com.zb.kl.kldtmetadata.metadata.DataSchemaDefinition;
import com.zb.kl.kldtmetadata.types.DataSet;
import com.zb.kl.kldtmetadata.types.basictypes.BasicJSON;
import com.zb.kl.kldtmetadata.types.data.filters.FilterParser;
import com.zb.kl.kldtmetadata.types.data.filters.IFilter;
import com.zb.kl.kldtmetadata.types.data.sorters.ISort;
import com.zb.kl.kldtmetadata.types.data.sorters.SortParser;
import lombok.Getter;
import org.json.JSONException;
import org.json.JSONObject;

@Getter
public final class Query {
    private static final String NODE_FILTERS = "filters";
    private static final String NODE_SORTERS = "sorters";

    private ISort sorters;
    private IFilter filters;

    private JSONObject query;

    private boolean hasFilters;
    private boolean hasSorters;

    public Query(JSONObject rawQuery) {
        this.query = rawQuery;
    }

    public Query() {
    }

    public boolean hasFilters() {
        return this.hasFilters;
    }

    public boolean hasSorters() {
        return this.hasSorters;
    }

    public boolean isUnparsed() {
        return (this.query != null);
    }

    public void parseQuery(DataSet dataSet) throws Exception {
        DataSchemaDefinition dataShape = (dataSet != null) ? dataSet.getSchema() : null;
        parseQuery(dataShape);
    }

    public void parseQuery() throws Exception {
        parseQuery((DataSchemaDefinition) null);
    }

    public void parseQuery(DataSchemaDefinition dataSchema) throws Exception {

        parseQuery(dataSchema, false);
    }

    private void parseQuery(DataSchemaDefinition dataSchema, boolean parserToSql) throws Exception {
        if (this.query != null) {
            this.hasFilters = (this.query.optJSONObject(NODE_FILTERS) != null);
            this.hasSorters = (this.query.opt(NODE_SORTERS) != null);
            this.filters = FilterParser.parseFilters(this.query.optJSONObject(NODE_FILTERS), dataSchema);
            this.sorters = SortParser.parseSorts(this.query.optJSONArray(NODE_SORTERS), dataSchema);
            this.query = null;
        }

        if (dataSchema != null) {
            if (this.filters != null) {
                this.filters.resolveFields(dataSchema);
            }

            if (this.sorters != null) {
                this.sorters.resolveFields(dataSchema);
            }
        }
    }


    public void setSorters(ISort sorters) {
        this.query = null;
        this.sorters = sorters;
    }

    public void setFilters(IFilter filters) {
        this.query = null;
        this.filters = filters;
    }

    public JSONObject toJSON() throws JSONException {
        return (this.query != null) ? BasicJSON.deepClone(this.query) : (new JSONObject())
                .putOpt("filters", (this.filters != null) ? this.filters.toJSON() : null)
                .putOpt("sorters", (this.sorters != null) ? this.sorters.toJSONArray() : null);
    }

 /*
 public DataSet processQuery(DataSet input) throws Exception {
  DataSet result;
  if (this._filters != null) {
   result = input.filterRowsToNewTable(this._filters);
   if (this._sorters != null)
    result.sortRows(this._sorters);
  } else {
   result = (this._sorters != null) ? input.sortRowsToNewTable(this._sorters) : input;
  }
  return result;
 } */

    // utilities
//  public QuerySQL buildQuerySQL(DataSchemaDefinition schemaDef) throws Exception {
//
//    return buildQuerySQL(schemaDef, true);
//  }
//
//  public QuerySQL buildQuerySQL(DataSchemaDefinition schemaDef, boolean lowerCaseColumnName) throws Exception {
//
//    QuerySQL querySQL = new QuerySQL();
//
//    this.parseQuery(schemaDef, true);
//
//    IFilter filter = getFilters();
//    ISort sorter = getSorters();
//
//    querySQL.setWhereSQL(filter == null ? null : SqlFactory.createFilterSql(filter, lowerCaseColumnName));
//    querySQL.setSortSQL(sorter == null ? null : SqlFactory.createSorterSql(sorter, lowerCaseColumnName));
//
//    return querySQL;
//  }
}

