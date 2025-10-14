package com.zb.kl.kldtskeleton.utils;

import com.zb.kl.kldtmetadata.metadata.annotations.KLResources;
import com.zb.kl.kldtmetadata.metadata.annotations.KLServiceDefinition;
import com.zb.kl.kldtmetadata.metadata.annotations.KLServiceParameter;
import com.zb.kl.kldtmetadata.metadata.annotations.KLServiceResult;
import com.zb.kl.kldtskeleton.resource.utils.HttpUtilities;
import com.zb.kl.kldtskeleton.skeleton.ResourceModel;
import org.apache.commons.lang3.StringUtils;
import org.apache.http.HttpEntity;
import org.apache.http.entity.ContentType;
import org.apache.http.entity.mime.MultipartEntityBuilder;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.BufferedWriter;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;

@KLResources(code = "StringUplodToMinio", description = "将字符串转成文件并上传到Minio")
public class StringUplodToMinioUtils extends ResourceModel {
    private static final Logger LOG = LoggerFactory.getLogger(StringUplodToMinioUtils.class);

    @KLServiceDefinition(code = "SaveAndUploadToMinio", name = "SaveAndUploadToMinio", description = "将字符串转存为本地文件(targetPath)，并同步上传到文件服务器(Minio)")
    @KLServiceResult(code = "result", name = "result", description = "文件服务器(Minio)的url地址", dataType = "JSON")
    public JSONObject SaveAndUploadToMinio(
            @KLServiceParameter(code = "content", name = "content", description = "字符串内容", dataType = "STRING") final String content,
            @KLServiceParameter(code = "targetPath", name = "targetPath", description = "文件保存的磁盘目录地址", dataType = "STRING") final String targetPath,
            @KLServiceParameter(code = "entityCode", name = "entityCode", description = "智能体编码", dataType = "STRING") final String entityCode,
            @KLServiceParameter(code = "directory", name = "directory", description = "Minio存储目录", dataType = "STRING") final String directory,
            @KLServiceParameter(code = "uploadUrl", name = "uploadUrl", description = "上传文件的url请求地址", dataType = "STRING") final String uploadUrl
    ) throws Exception {
        JSONObject json = null;
        try {
            if(StringUtils.isBlank(content)) {
                return null;
            }
            String outPath=targetPath;
            if(StringUtils.isBlank(outPath)) {
                outPath=System.getProperty("java.io.tmpdir");
            }

            try (BufferedWriter writer = new BufferedWriter(
                    // 明确指定UTF-8编码
                    new OutputStreamWriter(new FileOutputStream(outPath), StandardCharsets.UTF_8)
            )) {
                writer.write(content);
            } catch (IOException e) {
                e.printStackTrace();
            }

            File outputFile = new File(outPath);
            //下载成功则将文件上传到文件服务器
            json=uploadFile(outputFile, entityCode, directory, uploadUrl);
        } catch (Exception e) {
            LOG.error("下载失败: " + e.getMessage());
        }
        return json;
    }

    private JSONObject uploadFile(File file, String entityCode, String directory, String uploadUrl) throws Exception {
        // 构建multipart/form-data请求体
        HttpEntity entity = MultipartEntityBuilder.create()
                .addTextBody("params", "{\"entityCode\": \""+entityCode+"\",\"directory\": \""+directory+"\"}", ContentType.APPLICATION_JSON)
                .addBinaryBody("file", file,ContentType.APPLICATION_OCTET_STREAM, file.getName())
                .build();

        String username=null;
        String password=null;
        JSONObject headers=null;
        Boolean ignoreSSLErrors=false;
        Double timeout=null;
        Boolean useNTLM=null;
        String workstation=null;
        String domain=null;
        Boolean useProxy=null;
        String proxyHost=null;
        Integer proxyPort=null;
        String proxyScheme=null;
        return  HttpUtilities.postMultipart(uploadUrl, entity, username, password, headers, ignoreSSLErrors,
                timeout, useNTLM, workstation, domain, useProxy, proxyHost, proxyPort, proxyScheme);
    }
}
