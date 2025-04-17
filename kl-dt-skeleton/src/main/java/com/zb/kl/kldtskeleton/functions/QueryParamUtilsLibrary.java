package com.zb.kl.kldtskeleton.functions;

import com.zb.kl.kldtmetadata.metadata.annotations.KLScriptFunction;
import com.zb.kl.kldtmetadata.metadata.annotations.KLScriptFunctionLibrary;
import com.zb.kl.kldtmetadata.metadata.annotations.KLScriptFunctionParameter;
import com.zb.kl.kldtmetadata.metadata.annotations.KLScriptFunctionResult;
import com.zb.kl.kldtmetadata.types.DataType;
import com.zb.kl.kldtmetadata.types.data.filters.*;
import com.zb.kl.kldtmetadata.types.data.queries.queryparam.QueryParam;
import com.zb.kl.kldtmetadata.types.data.queries.queryparam.QueryParamList;
import com.zb.kl.kldtmetadata.types.data.queries.queryparam.QueryParamListWithAND;
import com.zb.kl.kldtmetadata.types.data.queries.queryparam.QueryParamListWithOR;
import com.zb.kl.kldtmetadata.types.data.sorters.GenericSorter;
import com.zb.kl.kldtmetadata.types.data.sorters.SortCollection;
import com.zb.kl.kldtskeleton.handlers.DSLConverter;
import lombok.NoArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.mozilla.javascript.Context;
import org.mozilla.javascript.Function;
import org.mozilla.javascript.Scriptable;


/**
 * @Author: wyt
 * @CreateTime: 2025-04-15  15:42
 * @Description: TODO
 */
@NoArgsConstructor
@KLScriptFunctionLibrary(name = "QueryParameter", description = "Query parameter utils library.")
public class QueryParamUtilsLibrary {

    @KLScriptFunction(
            description = "Represents an ordered list of QueryParam which will be evaluated with an AND operator.",
            result = @KLScriptFunctionResult( description = "Resultant data", dataType = DataType.JSON )
    )
    public static QueryParamList createQueryParamListWithAND(final Context cx, final Scriptable thisObj, final Object[] args, final Function funObj) throws Exception {
        return new QueryParamListWithAND();
    }
    @KLScriptFunction(
            description = "Represents an ordered list of filters which will be evaluated with an OR operator.",
            result = @KLScriptFunctionResult( description = "Resultant data", dataType = DataType.JSON )
    )
    public static QueryParamList createQueryParamListWithOR(final Context cx, final Scriptable thisObj, final Object[] args, final Function funObj) throws Exception {
        return new QueryParamListWithOR();
    }

    @KLScriptFunction(
            description = "Create empty query parameters use by sort only.",
            result = @KLScriptFunctionResult( description = "Empty query param.", dataType = DataType.JSON )
    )
    public static QueryParam createEmptyQueryParam(final Context cx, final Scriptable thisObj, final Object[] args, final Function funObj) throws Exception {
        return new QueryParam();
    }

    @KLScriptFunction(
            description = "该函数用于创建一个表示【等于】的单值查询条件对象(QueryParam)",
            parameters = {
                    @KLScriptFunctionParameter(
                            name = "field",
                            description = "必要字段，String类型，用于指定查询条件的列（filed）的名称。",
                            dataType = DataType.STRING
                    ),
                    @KLScriptFunctionParameter(
                            name = "value",
                            description = "必要字段，任意数据类型(应和指定的列数据类型一致)，用于指定查询条件的对比值。",
                            dataType = DataType.STRING
                    )
            },
            result = @KLScriptFunctionResult(
                    description = "该函数返回一个表示【等于】的单值查询条件对象(QueryParam)。",
                    dataType = DataType.JSON
            )
    )
    public static QueryParam createEqualQueryParam(final Context cx, final Scriptable thisObj, final Object[] args, final Function funObj) throws Exception {
        DSLConverter.convertValues(args, thisObj);
        return QueryParam.createWhereQueryParam(thisObj, args, RangeFilter.Type.EQ);
    }

    @KLScriptFunction(
            description = "该函数用于创建一个表示【不等于】的单值查询条件对象(QueryParam)。",
            parameters = {
                    @KLScriptFunctionParameter(
                            name = "field",
                            description = "必要字段，String类型，用于指定查询条件的列（filed）的名称。",
                            dataType = DataType.STRING
                    ),
                    @KLScriptFunctionParameter(
                            name = "value",
                            description = "必要字段，任意数据类型(应和指定的列数据类型一致)，用于指定查询条件的对比值。",
                            dataType = DataType.STRING
                    )
            },
            result = @KLScriptFunctionResult(
                    description = "该函数返回一个表示【不等于】的单值查询条件对象(QueryParam)。",
                    dataType = DataType.JSON
            )
    )
    public static QueryParam createNotEqualQueryParam(final Context cx, final Scriptable thisObj, final Object[] args, final Function funObj) throws Exception {
        DSLConverter.convertValues(args, thisObj);
        return QueryParam.createWhereQueryParam(thisObj, args, RangeFilter.Type.NE);
    }

    @KLScriptFunction(
            description = "该函数用于创建一个表示【大于】的单值查询条件对象(QueryParam)。",
            parameters = {
                    @KLScriptFunctionParameter(
                            name = "field",
                            description = "必要字段，String类型，用于指定查询条件的列（filed）的名称。",
                            dataType = DataType.STRING
                    ),
                    @KLScriptFunctionParameter(
                            name = "value",
                            description = "必要字段，任意数据类型(应和指定的列数据类型一致)，用于指定查询条件的对比值。",
                            dataType = DataType.STRING
                    )
            },
            result = @KLScriptFunctionResult(
                    description = "该函数返回一个表示【大于】的单值查询条件对象(QueryParam)。",
                    dataType = DataType.JSON
            )
    )
    public static QueryParam createGreaterThenQueryParam(final Context cx, final Scriptable thisObj, final Object[] args, final Function funObj) throws Exception {
        DSLConverter.convertValues(args, thisObj);
        return QueryParam.createWhereQueryParam(thisObj, args, RangeFilter.Type.GT);
    }

    @KLScriptFunction(
            description = "该函数用于创建一个表示【小于】的单值查询条件对象(QueryParam)。",
            parameters = {
                    @KLScriptFunctionParameter(
                            name = "field",
                            description = "必要字段，String类型，用于指定查询条件的列（filed）的名称。",
                            dataType = DataType.STRING
                    ),
                    @KLScriptFunctionParameter(
                            name = "value",
                            description = "必要字段，任意数据类型(应和指定的列数据类型一致)，用于指定查询条件的对比值。",
                            dataType = DataType.STRING
                    )
            },
            result = @KLScriptFunctionResult(
                    description = "该函数返回一个表示【小于】的单值查询条件对象(QueryParam)。",
                    dataType = DataType.JSON
            )
    )
    public static QueryParam createLessThenQueryParam(final Context cx, final Scriptable thisObj, final Object[] args, final Function funObj) throws Exception {
        DSLConverter.convertValues(args, thisObj);
        return QueryParam.createWhereQueryParam(thisObj, args, RangeFilter.Type.LT);
    }
    @KLScriptFunction(
            description = "该函数用于创建一个表示【大于或者等于】的单值查询条件对象(QueryParam)。",
            parameters = {
                    @KLScriptFunctionParameter(
                            name = "field",
                            description = "必要字段，String类型，用于指定查询条件的列（filed）的名称。",
                            dataType = DataType.STRING
                    ),
                    @KLScriptFunctionParameter(
                            name = "value",
                            description = "必要字段，任意数据类型(应和指定的列数据类型一致)，用于指定查询条件的对比值。",
                            dataType = DataType.STRING
                    )
            },
            result = @KLScriptFunctionResult(
                    description = "该函数返回一个表示【大于或者等于】的单值查询条件对象(QueryParam)。",
                    dataType = DataType.JSON
            )
    )
    public static QueryParam createGreaterEqualQueryParam(final Context cx, final Scriptable thisObj, final Object[] args, final Function funObj) throws Exception {
        DSLConverter.convertValues(args, thisObj);
        return QueryParam.createWhereQueryParam(thisObj, args, RangeFilter.Type.GE);
    }

    @KLScriptFunction(
            description = "该函数用于创建一个表示【小于或者等于】的单值查询条件对象(QueryParam)。",
            parameters = {
                    @KLScriptFunctionParameter(
                            name = "field",
                            description = "必要字段，String类型，用于指定查询条件的列（filed）的名称。",
                            dataType = DataType.STRING
                    ),
                    @KLScriptFunctionParameter(
                            name = "value",
                            description = "必要字段，任意数据类型(应和指定的列数据类型一致)，用于指定查询条件的对比值。",
                            dataType = DataType.STRING
                    )
            },
            result = @KLScriptFunctionResult(
                    description = "该函数返回一个表示【小于或者等于】的单值查询条件对象(QueryParam)。",
                    dataType = DataType.JSON
            )
    )
    public static QueryParam createLessEqualQueryParam(final Context cx, final Scriptable thisObj, final Object[] args, final Function funObj) throws Exception {
        DSLConverter.convertValues(args, thisObj);
        return QueryParam.createWhereQueryParam(thisObj, args, RangeFilter.Type.LE);
    }

    @KLScriptFunction(
            description = "该函数用于创建一个表示【介于两个值限定范围之间】的单值查询条件对象(QueryParam)。",
            parameters = {
                    @KLScriptFunctionParameter(
                            name = "field",
                            description = "必要字段，String类型，用于指定查询条件的列（filed）的名称。",
                            dataType = DataType.STRING
                    ),
                    @KLScriptFunctionParameter(
                            name = "minValue",
                            description = "可选字段，任意数据类型(应和指定的列数据类型一致)，用于指定区间条件的最小值（包含）。",
                            dataType = DataType.STRING
                    ),
                    @KLScriptFunctionParameter(
                            name = "maxValue",
                            description = "可选字段，任意数据类型(应和指定的列数据类型一致)，用于指定区间条件的最大值（包含）。",
                            dataType = DataType.STRING
                    )
            },
            result = @KLScriptFunctionResult(
                    description = "该函数返回一个表示【介于两个值限定范围之间】的单值查询条件对象(QueryParam), 即返回指定列的值在[minValue, maxValue]之间的所有行。",
                    dataType = DataType.JSON
            )
    )
    public static QueryParam createBetweenQueryParam(final Context cx, final Scriptable thisObj, final Object[] args, final Function funObj) throws Exception {
        DSLConverter.convertValues(args, thisObj);
        return QueryParam.createWhereQueryThreeParam(thisObj, args, true);
    }

    @KLScriptFunction(
            description = "该函数用于创建一个表示【不介于两个值限定范围之间】的单值查询条件对象(QueryParam)。",
            parameters = {
                    @KLScriptFunctionParameter(
                            name = "field",
                            description = "必要字段，String类型，用于指定查询条件的列（filed）的名称。",
                            dataType = DataType.STRING
                    ),
                    @KLScriptFunctionParameter(
                            name = "minValue",
                            description = "可选字段，任意数据类型(应和指定的列数据类型一致)，用于指定区间条件的最小值（不包含）。",
                            dataType = DataType.STRING
                    ),
                    @KLScriptFunctionParameter(
                            name = "maxValue",
                            description = "可选字段，任意数据类型(应和指定的列数据类型一致)，用于指定区间条件的最大值（不包含）。",
                            dataType = DataType.STRING
                    )
            },
            result = @KLScriptFunctionResult(
                    description = "该函数返回一个表示【不介于两个值限定范围之间】的单值查询条件对象(QueryParam), 即返回指定列的值不在[minValue, maxValue]范围内的所有行。",
                    dataType = DataType.JSON
            )
    )
    public static QueryParam createNotBetweenQueryParam(final Context cx, final Scriptable thisObj, final Object[] args, final Function funObj) throws Exception {
        DSLConverter.convertValues(args, thisObj);
        return QueryParam.createWhereQueryThreeParam(thisObj, args, false);
    }

    @KLScriptFunction(
            description = "该函数用于创建一个表示【值在指定集合中】的单值查询条件对象(QueryParam)。",
            parameters = {
                    @KLScriptFunctionParameter(
                            name = "field",
                            description = "必要字段，String类型，用于指定查询条件的列（filed）的名称。",
                            dataType = DataType.STRING
                    ),
                    @KLScriptFunctionParameter(
                            name = "valueAry",
                            description = "必选字段，Array类型，数组中的元素可以是任意数据类型(应和指定的列数据类型一致)，用于指定值的集合。",
                            dataType = DataType.STRING_ARRAY
                    )
            },
            result = @KLScriptFunctionResult(
                    description = "该函数返回一个表示【值在指定集合中】的单值查询条件对象(QueryParam), 即返回指定列的值在指定集合内的所有行。",
                    dataType = DataType.JSON
            )
    )
    public static QueryParam createInQueryParam(final Context cx, final Scriptable thisObj, final Object[] args, final Function funObj) throws Exception {
        DSLConverter.convertValues(args, thisObj);
        return QueryParam.createInQueryParam(thisObj, args, true);
    }

    @KLScriptFunction(
            description = "该函数用于创建一个表示【值不在指定集合中】的单值查询条件对象(QueryParam)。",
            parameters = {
                    @KLScriptFunctionParameter(
                            name = "field",
                            description = "必要字段，String类型，用于指定查询条件的列（filed）的名称。",
                            dataType = DataType.STRING
                    ),
                    @KLScriptFunctionParameter(
                            name = "valueAry",
                            description = "必选字段，Array类型，数组中的元素可以是任意数据类型(应和指定的列数据类型一致)，用于指定值的集合。",
                            dataType = DataType.STRING_ARRAY
                    )
            },
            result = @KLScriptFunctionResult(
                    description = "该函数返回一个表示【值不在指定集合中】的单值查询条件对象(QueryParam), 即返回指定列的值不在指定集合内的所有行。",
                    dataType = DataType.JSON
            )
    )
    public static QueryParam createNotInQueryParam(final Context cx, final Scriptable thisObj, final Object[] args, final Function funObj) throws Exception {
        DSLConverter.convertValues(args, thisObj);
        return QueryParam.createInQueryParam(thisObj, args, false);
    }

    @KLScriptFunction(
            description = "该函数用于创建一个表示【值类似于】的单值查询条件对象(QueryParam)。",
            parameters = {
                    @KLScriptFunctionParameter(
                            name = "field",
                            description = "必要字段，String类型，用于指定查询条件的列（filed）的名称。",
                            dataType = DataType.STRING
                    ),
                    @KLScriptFunctionParameter(
                            name = "value",
                            description = "必要字段，任意数据类型(应和指定的列数据类型一致)，用于指定查询条件的字符串或匹配模式。该值接受类sql的like语句参数, 对比时大小写敏感。",
                            dataType = DataType.STRING
                    )
            },
            result = @KLScriptFunctionResult(
                    description = "该函数返回一个表示【值类似于】的单值查询条件对象(QueryParam), 即返回指定列的值匹配指定模式的所有行。",
                    dataType = DataType.JSON
            )
    )
    public static QueryParam createLikeQueryParam(final Context cx, final Scriptable thisObj, final Object[] args, final Function funObj)  throws Exception {
        DSLConverter.convertValues(args, thisObj);
        return QueryParam.createLikeQueryParam(thisObj, args, true);
    }

    @KLScriptFunction(
            description = "该函数用于创建一个表示【值不类似于】的单值查询条件对象(QueryParam)。例如，查询某个字段中不包含指定字符的数据，这时就需要使用like条件来匹配数据。",
            parameters = {
                    @KLScriptFunctionParameter(
                            name = "field",
                            description = "必要字段，String类型，用于指定查询条件的列（filed）的名称。",
                            dataType = DataType.STRING
                    ),
                    @KLScriptFunctionParameter(
                            name = "value",
                            description = "必要字段，任意数据类型(应和指定的列数据类型一致)，用于指定查询条件的字符串或匹配模式。该值接受类sql的like语句参数, 对比时大小写敏感。",
                            dataType = DataType.STRING
                    )
            },
            result = @KLScriptFunctionResult(
                    description = "该函数返回一个表示【不值类似于】的单值查询条件对象(QueryParam), 即返回指定列的值不能匹配指定模式的所有行。",
                    dataType = DataType.JSON
            )
    )
    public static QueryParam createNotLikeQueryParam(final Context cx, final Scriptable thisObj, final Object[] args, final Function funObj)  throws Exception {
        DSLConverter.convertValues(args, thisObj);
        return QueryParam.createLikeQueryParam(thisObj, args, false);
    }

    @KLScriptFunction(
            description = "排序集合",
            result = @KLScriptFunctionResult( description = "Resultant data", dataType = DataType.JSON )
    )
    public static SortCollection createSortCollection(final Context cx, final Scriptable thisObj, final Object[] args, final Function funObj) throws Exception {
        return new SortCollection();
    }


    @KLScriptFunction(
            description = "创建一个排序对象",
            parameters = {
                    @KLScriptFunctionParameter(
                            name = "field",
                            description = "必要字段，String类型，用于排序的字段",
                            dataType = DataType.STRING
                    ),
                    @KLScriptFunctionParameter(
                            name = "isAscending",
                            description = "必要字段，true: 正序，false：倒序",
                            dataType = DataType.BOOLEAN
                    )
            },
            result = @KLScriptFunctionResult(
                    description = "该函数返回一个排序的json",
                    dataType = DataType.JSON
            )
    )
    public static GenericSorter createGenericSorter(final Context cx, final Scriptable thisObj, final Object[] args, final Function funObj)  throws Exception {
        if (args.length != 2) {
            throw new Exception("Invalid Number of Arguments in addSeconds");
        }
        final String field = args[0].toString();
        final Boolean isAscending = (Boolean) args[1];
        if (StringUtils.isBlank(field)) {
            throw new Exception("Invalid Arguments when create query param: filed name can't be null or empty.");
        }
        return new GenericSorter(field, isAscending);
    }
}
