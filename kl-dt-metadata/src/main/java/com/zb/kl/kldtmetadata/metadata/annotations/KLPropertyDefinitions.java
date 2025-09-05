package com.zb.kl.kldtmetadata.metadata.annotations;

import java.lang.annotation.*;

@Inherited
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
public @interface KLPropertyDefinitions {

    KLPropertyDefinition[] properties() default {};
}

