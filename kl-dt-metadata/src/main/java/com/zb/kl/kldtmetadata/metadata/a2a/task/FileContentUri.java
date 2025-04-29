package com.zb.kl.kldtmetadata.metadata.a2a.task;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import lombok.experimental.FieldDefaults;

@Setter
@Getter
@Accessors(chain = true)
@FieldDefaults(level = AccessLevel.PRIVATE)
public class FileContentUri extends FileContent {

    private String uri; // 文件地址

}