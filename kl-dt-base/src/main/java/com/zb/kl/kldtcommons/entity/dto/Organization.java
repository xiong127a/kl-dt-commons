package com.zb.kl.kldtcommons.entity.dto;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

/**
 * @Author: wyt
 * @CreateTime: 2024-12-26  17:46
 * @Description: TODO
 */
@Getter
@Setter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class Organization {
    String organizationCode;
    String organizationName;

}
