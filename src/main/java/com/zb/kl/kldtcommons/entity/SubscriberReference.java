package com.zb.kl.kldtcommons.entity;

import com.zb.kl.kldtcommons.service.IEventObserver;
import com.zb.kl.kldtcommons.skeleton.AspectModel;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @date 2024/4/18 16:24
 * @author chenghuikang
 * @version 1.0
 * @description
 **/

@EqualsAndHashCode(callSuper = true)
@Data
public class SubscriberReference extends EntityReference{
    private IEventObserver eventObserver;
}
