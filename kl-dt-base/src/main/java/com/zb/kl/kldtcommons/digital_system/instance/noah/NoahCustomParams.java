package com.zb.kl.kldtcommons.digital_system.instance.noah;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * @author: guo hao
 * @date: 2024/2/27 10:12
 * @description: noah custom params
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NoahCustomParams implements Serializable {

    private static final long serialVersionUID = 5710713073503843505L;

    private String url;

    private String systemKey;

    private String kafkaUrl;

}
