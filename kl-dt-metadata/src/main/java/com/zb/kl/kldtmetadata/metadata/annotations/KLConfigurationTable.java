package com.zb.kl.kldtmetadata.metadata.annotations;

public @interface KLConfigurationTable {

    String code();
    String name();
    String description() default "";

    boolean multiRow() default false;
    int order() default 0;
    boolean hidden() default false;

    KLFieldDefinition[] items();
}
