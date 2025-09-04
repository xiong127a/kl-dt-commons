package com.zb.kl.kldtmetadata.metadata.annotations;

import com.zb.kl.kldtmetadata.types.ConfType;

public @interface KLConfigurationTable {

    String code();
    String name();
    String description() default "";

    boolean multiRow() default false;
    int order() default 0;
    boolean hidden() default false;
    ConfType type() default ConfType.GENERAL;
    KLFieldDefinition[] items();
}
