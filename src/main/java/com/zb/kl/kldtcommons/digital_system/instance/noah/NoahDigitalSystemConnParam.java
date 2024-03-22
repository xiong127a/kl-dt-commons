package com.zb.kl.kldtcommons.digital_system.instance.noah;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.zb.kl.kldtcommons.digital_system.definition.DigitalSystemConnParam;
import com.zb.kl.kldtcommons.digital_system.annocation.DigitalSystem;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.springframework.util.StringUtils;


/**
 * @author: guo hao
 * @date: 2024/2/26 9:57
 * @description: noah digital system connection param
 */
@DigitalSystem(code = "NOAH", isDigitalSystem = false, isDigitalSystemConnParam = true)
public class NoahDigitalSystemConnParam extends DigitalSystemConnParam {

    private static final long serialVersionUID = -3619390559367652833L;

    private static final Log logger = LogFactory.getLog(NoahDigitalSystemConnParam.class);

    private NoahCustomParams customParams;

    @Override
    protected void init() {
        logger.info("init noah digital-system-connection-param");

        String connectionParams;
        if (StringUtils.hasText(connectionParams = this.getConnectionParams())) {

            ObjectMapper mapper = new ObjectMapper();

            try {
                customParams = mapper.readValue(connectionParams, new TypeReference<NoahCustomParams>() {});
            } catch (Exception e) {
                logger.error("Failed to parse connection-params [" + connectionParams + "]", e);
            }
        }
    }

    public NoahCustomParams getCustomParams() {
        return customParams;
    }
}
