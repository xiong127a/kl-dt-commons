package com.zb.kl.kldtcommons.jdbckl.config;

import java.lang.annotation.*;

/**
 * 忽略该属性
 *
 * @author wyt
 */
@Target({ElementType.FIELD})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface Ignore {

}
