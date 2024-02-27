package com.zb.kl.kldtcommons.digital_system.checker;

import com.zb.kl.kldtcommons.digital_system.definition.ConnectionParam;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.springframework.util.ObjectUtils;
import org.springframework.util.StringUtils;

import java.io.IOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.util.regex.Pattern;

/**
 * @author: guo hao
 * @date: 2024/2/27 11:32
 * @description: abstract digital system checker
 */
public abstract class AbstractDigitalSystemChecker implements DigitalSystemChecker {

    private static final Log logger = LogFactory.getLog(AbstractDigitalSystemChecker.class);

    /**
     * ipv4
     */
    private static final Pattern IPV4_PATTERN = Pattern.compile("^[a-zA-Z0-9\\_\\-\\.\\,]+$");

    /**
     * ipv6
     */
    private static final Pattern IPV6_PATTERN = Pattern.compile("^[a-zA-Z0-9\\_\\-\\.\\:\\[\\]\\,]+$");

    /**
     * domain name
     */
    private static final Pattern DOMAIN_NAME_PATTERN = Pattern.compile("^(?!.*\\\\..*\\\\.)[a-zA-Z0-9]+([-.][a-zA-Z0-9]+)*$");

    /**
     * connect timeout
     */
    private static final Integer TIMEOUT = 3000;

    @Override
    public boolean checkParam(ConnectionParam entity) {
        return this.checkHost(entity.getHost()) && this.checkOther(entity);
    }

    @Override
    public boolean checkConnect(ConnectionParam entity) {
        return this.testConnect(entity);
    }

    /**
     * check other
     * @param entity
     * @return
     */
    public abstract boolean checkOther(ConnectionParam entity);

    /**
     * 测试连接
     * @param entity
     * @return
     */
    private boolean testConnect(ConnectionParam entity) {
        String host;
        if (!StringUtils.hasText(host = entity.getHost())) {
            return false;
        }

        Integer port;
        if ((IPV4_PATTERN.matcher(host).matches() || IPV6_PATTERN.matcher(host).matches())
                && !ObjectUtils.isEmpty(port = entity.getPort())) {

            Socket socket = new Socket();
            try {
                socket.connect(new InetSocketAddress(host, port), TIMEOUT);
                return true;
            } catch (Exception e) {
                logger.error("Host or port is invalid!", e);
                return false;
            } finally {
                if (socket.isConnected()) {
                    try {
                        socket.close();
                    } catch (IOException e) {
                        logger.error("Failed to close socket!", e);
                    }
                }
            }
        }

        if (DOMAIN_NAME_PATTERN.matcher(host).matches()) {
            try {
                InetAddress address = InetAddress.getByName(host);
                return address.isReachable(TIMEOUT);
            } catch (Exception e) {
                logger.error("Domain name is invalid!", e);
            }
        }

        return false;
    }

    /**
     * check host
     * @param host
     * @return
     */
    private boolean checkHost(String host) {
        if (!StringUtils.hasText(host)) {
            return false;
        }

        return IPV4_PATTERN.matcher(host).matches()
                || IPV6_PATTERN.matcher(host).matches()
                || DOMAIN_NAME_PATTERN.matcher(host).matches();
    }

}
