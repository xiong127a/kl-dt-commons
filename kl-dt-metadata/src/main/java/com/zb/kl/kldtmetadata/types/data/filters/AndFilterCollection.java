package com.zb.kl.kldtmetadata.types.data.filters;

import org.json.JSONException;
import org.json.JSONObject;

public final class AndFilterCollection extends FilterCollection {

    @Override
    public JSONObject toJSON() throws JSONException {
        return super.toJSON().put("type", "AND");
    }
}

