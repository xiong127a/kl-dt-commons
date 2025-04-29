package com.zb.kl.kldtmetadata.metadata.a2a.task;

import com.zb.kl.kldtmetadata.metadata.a2a.enums.PartType;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import lombok.experimental.FieldDefaults;

@Setter
@Getter
@Accessors(chain = true)
@FieldDefaults(level = AccessLevel.PRIVATE)
public class FilePart extends FileContent {

    private PartType type = PartType.FILE;
    private FileContent file;

}