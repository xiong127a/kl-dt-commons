package com.zb.kl.kldtmetadata.a2a.domain.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.Map;

/**
 *
 */
@ToString(callSuper = true)
@EqualsAndHashCode(callSuper = true)
@Data
public class FilePart extends Part implements Serializable {
    @Valid
    @NotNull
    private FileContent file;

    public FilePart() {
//        super.setType("file");
    }

    public FilePart(String type, Map<String, Object> metadata, FileContent file) {
//        super(type, metadata);
        super(metadata);
        this.file = file;
    }
}
