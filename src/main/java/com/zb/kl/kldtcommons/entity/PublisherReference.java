package com.zb.kl.kldtcommons.entity;

import com.zb.kl.kldtcommons.digital_system.definition.DigitalSystem;
import com.zb.kl.kldtcommons.digital_system.definition.DigitalSystemConnParam;
import com.zb.kl.kldtcommons.service.IEventProvider;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @date 2024/4/18 16:21
 * @author chenghuikang
 * @version 1.0
 * @description
 **/

@EqualsAndHashCode(callSuper = true)
@Data
public class PublisherReference extends EntityReference {
    private IEventProvider eventProvider;
}
