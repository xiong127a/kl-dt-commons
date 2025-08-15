package com.zb.kl.kldtskeleton.skeleton;

import com.zb.kl.kldtmetadata.metadata.annotations.KLDigitalTwin;
import com.zb.kl.kldtmetadata.metadata.annotations.KLServiceDefinition;
import com.zb.kl.kldtmetadata.metadata.annotations.KLServiceParameter;
import com.zb.kl.kldtmetadata.metadata.annotations.KLServiceResult;
import lombok.extern.slf4j.Slf4j;
import org.apache.tika.Tika;
import org.apache.tika.exception.TikaException;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;

import java.io.*;

/**
 * .
 *
 * @author qianyue
 * @since 2025-08-14
 */
@Slf4j
@KLDigitalTwin(code = "ExtractModel", name = "文本提取", description = "提取文件内容")
public class ExtractModel extends DigitalTwin {

    @KLServiceDefinition(code = "extract", name = "文本提取", description = "文本提取")
    @KLServiceResult(code = "result", name = "执行结果", description = "文本内容", dataType = "STRING")
    public String extract(
            @KLServiceParameter(code = "file", name = "文件", description = "上传文件的字节流", dataType = "FILE", extraInfos = {"isRequired:true"}) @RequestBody(required = true) byte[] file,
            @KLServiceParameter(code = "accept", name = "请求方接收类型", description = "请求方可以接受服务方回发的类型，默认：text/plain", dataType = "STRING", extraInfos = {"isRequired:false"}) @RequestHeader(value = "Accept", required = false, defaultValue = MediaType.TEXT_PLAIN_VALUE) String accept) throws TikaException, IOException {
        log.info("开始执行文本提取");
        Tika tika = new Tika();
        // 此处得测试或做兼容常用格式（待做）
        return tika.parseToString(new ByteArrayInputStream(file));
    }
}
