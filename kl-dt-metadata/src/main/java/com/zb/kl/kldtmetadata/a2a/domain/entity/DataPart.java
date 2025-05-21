package com.zb.kl.kldtmetadata.a2a.domain.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

import javax.validation.constraints.NotEmpty;
import java.io.Serializable;
import java.util.Map;

/**
 *
 */
@ToString(callSuper = true)
@EqualsAndHashCode(callSuper = true)
@Data
public class DataPart extends Part implements Serializable {
    @NotEmpty
    private Map<String, Object> data;

    public DataPart() {
//        super.setType("data");
    }

    public DataPart(String type, Map<String, Object> metadata, Map<String, Object> data) {
//        super(type, metadata);
        super(metadata);
        this.data = data;
    }
}
