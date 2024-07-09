package com.zb.kl.kldtconnector.noah;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.zb.kl.kldtskeleton.digital_system.definition.DigitalSystemConnParam;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.springframework.util.StringUtils;

import java.io.Serial;

/**
 * @author: guo hao
 * @date: 2024/2/26 9:57
 * @description: noah digital system connection param
 */
public class NoahDigitalSystemConnParam extends DigitalSystemConnParam {

    @Serial
    private static final long serialVersionUID = -3619390559367652833L;

    private static final Log logger = LogFactory.getLog(NoahDigitalSystemConnParam.class);

    private NoahCustomParams customParams;

    @Override
    public void init() {
        logger.info("init noah digital-system-connection-param");

        String connectionParams;
        if (StringUtils.hasText(connectionParams = this.getConnectionParams())) {

            ObjectMapper mapper = new ObjectMapper();

            try {
                customParams = mapper.readValue(connectionParams, new TypeReference<NoahCustomParams>() {
                });
            } catch (Exception e) {
                logger.error("Failed to parse connection-params [" + connectionParams + "]", e);
            }
        }
    }

    public NoahCustomParams getCustomParams() {
        return customParams;
    }
}
