package com.zb.kl.kldtcommons.utils;

import cn.hutool.core.io.FileUtil;
import lombok.extern.slf4j.Slf4j;

import java.io.File;
import java.net.URI;
import java.net.URISyntaxException;
import java.security.CodeSource;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;

/**
 * 当前安装程序（jar）
 *
 * @author qianyue
 * @since 2024-10-31
 */
@Slf4j
public class InstallationUtil {

    /**
     * 获取当前安装程序的位置
     * @return 位置（字符串）
     */
    public static String getLocation() {
        CodeSource codeSource = InstallationUtil.class.getProtectionDomain().getCodeSource();
        String location = null;
        if (codeSource != null) {
            // 获取代码源的位置
            location = codeSource.getLocation().getPath();
            log.info("程序安装位置: " + location);
        }
        return location;
    }

    /**
     * 获取当前安装程序的位置
     * @return 位置（URI）
     */
    public static URI getURI() throws URISyntaxException {
        CodeSource codeSource = InstallationUtil.class.getProtectionDomain().getCodeSource();
        URI location = null;
        if (codeSource != null) {
            // 获取代码源的位置
            location = codeSource.getLocation().toURI();
            log.info("程序安装位置: " + location);
        }
        return location;
    }

    /**
     * 获取当前安装程序（jar）的最后修改时间，若取不到则返回当前时间
     * @return 最后修改时间或当前时间
     */
    public static LocalDateTime getLastModified() {
        try {
            URI uri = getURI();
            File file = new File(uri);
            long lastModified = file.lastModified();
            Date date = new Date(lastModified);
            Instant instant = date.toInstant();
            return instant.atZone(ZoneId.systemDefault()).toLocalDateTime();
        } catch (Exception e) {
            return LocalDateTime.now();
        }
    }
}
