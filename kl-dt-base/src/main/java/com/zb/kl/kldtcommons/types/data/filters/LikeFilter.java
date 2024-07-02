package com.zb.kl.kldtcommons.types.data.filters;


import com.zb.kl.kldtcommons.metadata.DataSchemaDefinition;
import com.zb.kl.kldtcommons.types.basictypes.IBasicType;
import com.zb.kl.kldtcommons.types.collections.KVCollection;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.regex.Pattern;

public final class LikeFilter implements IFilter {
    private final boolean _isSQLPattern;
    private final boolean _inclusive;
    private final boolean _caseSensitive;
    private String _fieldName;
    private String _expression;
    private String _regexexpression;
    private Pattern _regexPattern;


    public LikeFilter(String fieldName, String expression, boolean isSQLPattern, boolean inclusive, boolean caseSensitive) {
        this._fieldName = fieldName;
        this._inclusive = inclusive;
        this._caseSensitive = caseSensitive;
        this._isSQLPattern = isSQLPattern;
        this.setFilterExpression(expression);
    }


    @Override
    public void resolveFields(DataSchemaDefinition metadata) {
        // resolve fields.
    }


    @Override
    public String getFieldName() {
        return this._fieldName;
    }


    @Override
    public void setFieldName(String value) {
        this._fieldName = value;
    }


    @Override
    public void setFilterExpression(String expression) {
        this._expression = expression;
        this._regexexpression = this._isSQLPattern ? LikeFilter.sqlPatternToRegex(this._expression) : this._expression;
        int flags = 32;
        if (!this._caseSensitive) {
            flags |= 66;
        }
        this._regexPattern = Pattern.compile(this._regexexpression, flags);
    }


    @Override
    public String getFilterExpression() {
        return this._expression;
    }


    public boolean isInclusive() {
        return this._inclusive;
    }


    public boolean isSQLPattern() {
        return this._isSQLPattern;
    }


    public boolean isCaseSensitive() {
        return this._caseSensitive;
    }


    @Override
    public boolean evaluateValue(IBasicType iPrimitive) {
        if (iPrimitive == null) {
            return false;
        }
        String stringValue = iPrimitive.getStringValue();
        if (stringValue == null) {
            return false;
        }
        boolean bIsMatch = this._regexPattern.matcher(stringValue).matches();
        return this._inclusive ? bIsMatch : !bIsMatch;
    }


    @Override
    public boolean evaluateFilter(KVCollection row) {
        return this.evaluateValue(row.getPrimitive(this._fieldName));
    }

    private static String sqlPatternToRegex(String pattern) {
        if (pattern == null) {
            throw new NullPointerException("Null pattern.");
        }
        if (pattern.length() == 0) {
            throw new IllegalArgumentException("Empty pattern.");
        }
        int patternLength = pattern.length();
        StringBuilder buffer = new StringBuilder(Math.max(16, patternLength + 3));
        buffer.append('^');
        for (int j = 0; j < patternLength; ++j) {
            char nextChar = pattern.charAt(j);
            if (nextChar == '%') {
                nextChar = '*';
            }
            switch (nextChar) {
                case '*':
                case '?':
                    buffer.append('.');
                    break;
                case '$':
                case '.':
                case '/':
                case '^':
                    buffer.append('\\');
                    break;
                default:
                    break;
            }
            if (nextChar == 63) {
                continue;
            }
            buffer.append(nextChar);
        }
        buffer.append('$');
        return buffer.toString();
    }


    @Override
    public JSONObject toJSON() throws JSONException {
        return new JSONObject().put("type", (this._isSQLPattern ? (this._inclusive ? "LIKE" : "NOTLIKE") : (this._inclusive ? "MATCHES" : "NOTMATCHES"))).put("fieldName", this._fieldName).put(this._isSQLPattern ? "value" : "expression", this._expression).putOpt("isCaseSensitive", (this._caseSensitive ? Boolean.TRUE : null));
    }
}

