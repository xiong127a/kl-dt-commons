package com.zb.kl.kldtconnector.kafka;

import cn.hutool.core.util.ObjectUtil;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.zb.kl.kldtcommons.digital_system.definition.DigitalSystemConnParam;
import com.zb.kl.kldtcommons.digital_system.enums.StringEnum;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.springframework.util.StringUtils;

import java.io.Serial;
import java.util.Map;

/**
 * @author: guo hao
 * @date: 2024/5/27 15:41
 * @description: kafka digital system connection params
 */
public class KafkaDigitalSystemConnParam extends DigitalSystemConnParam {

    @Serial
    private static final long serialVersionUID = -565944340955519730L;

    private static final Log logger = LogFactory.getLog(KafkaDigitalSystemConnParam.class);

    private KafkaCustomParam customParam;

    @Override
    protected void init() {
        logger.info("init kafka digital-system-connection-param");

        String connectionParams;
        if (StringUtils.hasText(connectionParams = this.getConnectionParams())) {
            ObjectMapper mapper = new ObjectMapper();
            try {
                this.customParam = mapper.readValue(connectionParams, new TypeReference<>() {});
            } catch (Exception e) {
                logger.error("Failed to parse connection-params " + connectionParams, e);
            }
        }
    }

    public KafkaCustomParam getCustomParam() {
        return customParam;
    }
}
