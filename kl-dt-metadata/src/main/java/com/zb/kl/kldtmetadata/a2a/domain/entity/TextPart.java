package com.zb.kl.kldtmetadata.a2a.domain.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

import javax.validation.constraints.NotBlank;
import java.io.Serializable;
import java.util.Map;

/**
 *
 */
@ToString(callSuper = true)
@EqualsAndHashCode(callSuper = true)
@Data
public class TextPart extends Part implements Serializable {
    @NotBlank
    private String text;

    public TextPart() {
//        this.type = "text";
    }

    public TextPart(String text) {
//        this.type = "text";
        this.text = text;
    }

    public TextPart(String type, Map<String, Object> metadata, String text) {
//        super(type, metadata);
        super(metadata);
        this.text = text;
    }
}
