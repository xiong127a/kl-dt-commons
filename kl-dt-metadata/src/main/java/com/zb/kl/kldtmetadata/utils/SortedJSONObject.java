package com.zb.kl.kldtmetadata.utils;

//import java.util.Collection;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.TreeSet;

public class SortedJSONObject extends JSONObject {

    protected Map<String, Object> map = new HashMap<String, Object>();

    public SortedJSONObject() {
    }

    public SortedJSONObject(JSONObject jsonObject) {

        Iterator<String> objectIterator = jsonObject.keys();
        while (objectIterator.hasNext()) {
            String key = objectIterator.next();
            Object val = jsonObject.get(key);
            if (val instanceof JSONObject) {
                this.put(key, new SortedJSONObject((JSONObject) val));
                continue;
            }
            if (val instanceof JSONArray) {
                JSONArray array = new JSONArray();
                for (Object element : (JSONArray) val) {
                    if (element instanceof JSONObject) {
                        array.put(new SortedJSONObject((JSONObject) element));
                        continue;
                    }
                    array.put(element);
                }

                this.put(key, array);
                continue;
            }
            this.put(key, val);
        }
    }

    public SortedJSONObject put(String key, Object val) {
        super.put(key, val);
        this.map.put(key, val);
        return this;
    }

    public Object get(String key) {
        return this.map.get(key);
    }

    public Iterator<String> keys() {
        TreeSet<String> sortedKeys = new TreeSet<String>(this.map.keySet());
        return sortedKeys.iterator();
    }

    public String toString() {
        try {
            return JSONUtilities.writeJSONSorted(this);
        } catch (Exception e) {
            return null;
        }
    }
}

