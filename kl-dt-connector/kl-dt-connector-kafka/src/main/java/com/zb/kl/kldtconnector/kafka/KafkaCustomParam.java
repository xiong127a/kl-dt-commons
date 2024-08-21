package com.zb.kl.kldtconnector.kafka;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;

/**
 * @author: guo hao
 * @date: 2024/5/28 11:02
 * @description: kafka custom param
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class KafkaCustomParam implements Serializable {

    @Serial
    private static final long serialVersionUID = 4152279851934244174L;

    private String kafkaUrl;

    private String authType;

    private String topicName;

    private String password;

    private boolean sendMsgReceiveEventFlag;

    private String password;

}
