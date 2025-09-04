package com.zb.kl.kldtmetadata.model;

import com.zb.kl.kldtmetadata.types.ConfType;
import com.zb.kl.kldtmetadata.types.DataSet;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import org.json.JSONObject;

/**
 * @Author: wyt
 * @CreateTime: 2025-05-29  14:15
 * @Description: TODO
 */
@Getter
@Setter
@Accessors(chain = true)
public class ConfigurationTableDataSet extends DataSet {
    private String code;
    private String name;
    private String description;
    private boolean hidden;
    private boolean multiRow;
    private int order;
    private ConfType type;

    public JSONObject toJSON() throws Exception {
        JSONObject jsonObject = super.toJSON();
        jsonObject.put("code", code);
        jsonObject.put("name", name);
        jsonObject.put("description", description);
        jsonObject.put("hidden", hidden);
        jsonObject.put("multiRow", multiRow);
        jsonObject.put("order", order);
        jsonObject.put("type", type);
        return jsonObject;
    }
}
