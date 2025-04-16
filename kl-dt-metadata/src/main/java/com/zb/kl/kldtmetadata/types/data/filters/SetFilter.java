package com.zb.kl.kldtmetadata.types.data.filters;


import com.zb.kl.kldtmetadata.metadata.DataSchemaDefinition;
import com.zb.kl.kldtmetadata.metadata.FieldDefinition;
import com.zb.kl.kldtmetadata.types.DataType;
import com.zb.kl.kldtmetadata.types.basictypes.IBasicType;
import com.zb.kl.kldtmetadata.types.collections.KVCollection;
import org.apache.commons.lang3.StringUtils;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.*;

public final class SetFilter implements IFilter {

    private final NoNullsSet<Object> _matchItems;
    private final boolean _inclusive;
    private String _fieldName;

  /*
  public SetFilter(String fieldName, ArrayList<?> items, Boolean inclusive) {
    this(fieldName, (Collection<?>) items, inclusive == true);
  }*/


    public SetFilter(String fieldName, Collection<?> items, boolean inclusive) {
        this(fieldName, items, inclusive, false);
    }


    public SetFilter(String fieldName, Collection<?> items, boolean inclusive, boolean caseSensitive) {
        this._fieldName = fieldName;
        this._matchItems = items != null ? (caseSensitive ? new NoNullsSet(items) : new CaseInsensitiveSet(items)) : (caseSensitive ? new NoNullsSet() : new CaseInsensitiveSet());
        this._inclusive = inclusive;
    }

    SetFilter(String fieldName, JSONArray jsonValues, boolean inclusive, boolean caseSensitive) {
        this(fieldName, jsonValues != null ? new ReadOnlyJSONList(jsonValues) : null, inclusive, caseSensitive);
    }


    @Override
    public void resolveFields(DataSchemaDefinition metadata) {
        if (metadata == null) {
            return;
        }
        FieldDefinition field = metadata.getFieldDefinition(this._fieldName);
        if (field == null) {
            return;
        }
        DataType type = DataType.lookup(field.getDataType());
        if (type == null) {
            return;
        }
        boolean objectsChanged = false;
        ArrayList<Object> convertedItems = new ArrayList<>(this._matchItems.size());
        for (Object matchItem : this._matchItems) {
            Object convertedItem;
            try {
                convertedItem = DataType.convertToPrimitive(matchItem, type).getValue();
            } catch (Exception e) {
                convertedItem = matchItem;
            }
            convertedItems.add(convertedItem);
            if (objectsChanged || matchItem.equals(convertedItem)) {
                continue;
            }
            objectsChanged = true;
        }
        if (objectsChanged) {
            this._matchItems.clear();
            this._matchItems.addAll(convertedItems);
        }
    }


    public boolean isInclusive() {
        return this._inclusive;
    }


    public boolean isCaseSensitive() {
        return !(this._matchItems instanceof CaseInsensitiveSet);
    }


    public Collection<Object> getMatchItems() {
        return this._matchItems;
    }


    @Override
    public String getFieldName() {
        return this._fieldName;
    }


    @Override
    public void setFieldName(String value) {
        this._fieldName = value;
    }

    /**
     * @deprecated deprecated.
     */
    @Deprecated

    @Override
    public String getFilterExpression() {
        return "";
    }

    /**
     * @deprecated deprecated.
     */
    @Deprecated

    @Override
    public void setFilterExpression(String expression) {
        // set filter expression.
    }

    @Override
    public boolean evaluateValue(IBasicType iPrimitive) {
        boolean setContainsMatch;
//    while (iPrimitive instanceof BasicVariant) {
//      iPrimitive = ((BasicVariant) iPrimitive).getValue();
//    }
        Object value = iPrimitive != null ? iPrimitive.getValue() : null;
        boolean bl = setContainsMatch = value != null && this._matchItems.logicallyContains(value);
        return this._inclusive == setContainsMatch;
    }


    @Override
    public boolean evaluateFilter(KVCollection row) {
        return this.evaluateValue(row.getPrimitive(this._fieldName));
    }


    @Override
    public JSONObject toJSON() throws JSONException {
        return new JSONObject().put("type", (this._inclusive ? "IN" : "NOTIN")).put("fieldName", this._fieldName).put("values", new JSONArray(this._matchItems)).putOpt("isCaseSensitive", (this.isCaseSensitive() ? Boolean.valueOf(true) : null));
    }

    private static final class ReadOnlyJSONList extends AbstractList<Object> {
        private final JSONArray jsonArray;

        ReadOnlyJSONList(JSONArray jsonArray) {
            this.jsonArray = jsonArray;
        }

        @Override
        public int size() {
            return this.jsonArray.length();
        }

        @Override
        public Object get(int index) {
            return this.jsonArray.opt(index);
        }
    }

    private static final class CaseInsensitiveSet extends NoNullsSet<Object> {
        private static final long serialVersionUID = 1L;
        private final transient Map<Object, Set<Object>> lowerCaseToVariationsMap;

        CaseInsensitiveSet() {
            this.lowerCaseToVariationsMap = new HashMap<Object, Set<Object>>();
        }

        CaseInsensitiveSet(Collection<?> items) {
            super(items.size());
            this.lowerCaseToVariationsMap = new HashMap<Object, Set<Object>>(CaseInsensitiveSet.getInitialHashCapacity(items.size(), 0.75f), 0.75f);
            this.addAll(items);
        }

        private static Object toLowerCase(Object o) {
            return o instanceof String ? ((String) o).toLowerCase() : o;
        }

        @Override
        public CaseInsensitiveSet clone() {
            return new CaseInsensitiveSet(this);
        }

        @Override
        public boolean add(Object o) {
            if (super.add(o)) {
                this.handleAddition(o);
                return true;
            }
            return false;
        }

        private void handleAddition(Object o) {
            Object lowerCaseObject = CaseInsensitiveSet.toLowerCase(o);
            Set<Object> variations = this.lowerCaseToVariationsMap.get(lowerCaseObject);
            if (variations == null) {
                variations = Collections.singleton(o);
                this.lowerCaseToVariationsMap.put(lowerCaseObject, variations);
            } else {
                if (!(variations instanceof HashSet)) {
                    variations = new HashSet<Object>(variations);
                    this.lowerCaseToVariationsMap.put(lowerCaseObject, variations);
                }
                variations.add(o);
            }
        }

        @Override
        public boolean remove(Object o) {
            if (super.remove(o)) {
                this.handleRemoval(o);
                return true;
            }
            return false;
        }

        private void handleRemoval(Object o) {
            Object lowerCaseObject = CaseInsensitiveSet.toLowerCase(o);
            Set<Object> variations = this.lowerCaseToVariationsMap.get(lowerCaseObject);
            if (variations.size() == 1) {
                this.lowerCaseToVariationsMap.remove(lowerCaseObject);
            } else {
                variations.remove(o);
            }
        }

        @Override
        public Iterator<Object> iterator() {
            final Iterator originalIterator = super.iterator();
            return new Iterator<Object>() {
                private Object lastNextResult;

                @Override
                public boolean hasNext() {
                    return originalIterator.hasNext();
                }

                @Override
                public Object next() {
                    Object result = originalIterator.next();
                    this.lastNextResult = result;
                    return result;
                }

                @Override
                public void remove() {
                    originalIterator.remove();
                    CaseInsensitiveSet.this.handleRemoval(this.lastNextResult);
                }
            };
        }

        @Override
        public void clear() {
            super.clear();
            this.lowerCaseToVariationsMap.clear();
        }

        @Override
        boolean logicallyContains(Object o) {
            return this.lowerCaseToVariationsMap.containsKey(CaseInsensitiveSet.toLowerCase(o));
        }

    }

    private static class NoNullsSet<E> extends HashSet<E> {

        private static final long serialVersionUID = 1L;

        NoNullsSet() {
        }

        protected NoNullsSet(int expectedElementCount) {
            super(NoNullsSet.getInitialHashCapacity(expectedElementCount, 0.75f), 0.75f);
        }

        NoNullsSet(Collection<? extends E> items) {
            super(items);
        }

        protected static int getInitialHashCapacity(int initialElementCount, float loadFactor) {
            return (int) ((float) initialElementCount / loadFactor) + 1;
        }

        @Override
        public boolean add(E e) {
            if (e == null) {
                throw new NullPointerException();
            }
            return super.add(e);
        }

        boolean logicallyContains(Object o) {
            return this.contains(o);
        }
    }

    public static SetFilter createSetFilter(String field, Object value, boolean inclusive) {
        if (StringUtils.isBlank(field) || null == value) {
            return null;
        }
        Collection<?> collection = null;
        if (value instanceof JSONArray) {
            collection = ((JSONArray) value).toList();
        } else if (value instanceof Collection) {
            collection = (Collection<?>) value;
        } else {
            collection = Collections.singleton(value);
        }
        return new SetFilter(field, collection, inclusive);
    }

}

