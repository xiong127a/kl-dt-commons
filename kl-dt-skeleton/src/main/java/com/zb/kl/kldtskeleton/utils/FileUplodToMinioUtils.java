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
import java.io.InputStream;
import java.io.RandomAccessFile;
import java.net.HttpURLConnection;
import java.net.URL;

@KLResources(code = "FileUplodToMinio", description = "调用文件服务接口将文件上传到Minio")
public class FileUplodToMinioUtils extends ResourceModel {
    private static final Logger LOG = LoggerFactory.getLogger(FileUplodToMinioUtils.class);

    @KLServiceDefinition(code = "downloadAndUploadToMinio", name = "downloadAndUploadToMinio", description = "下载fileUrl地址的文件到本地targetPath地址，并同步上传到文件服务器(Minio)")
    @KLServiceResult(code = "result", name = "result", description = "文件服务器(Minio)的url地址", dataType = "JSON")
    public JSONObject downloadAndUploadToMinio(
            @KLServiceParameter(code = "fileUrl", name = "fileUrl", description = "来源文件url地址", dataType = "STRING") final String fileUrl,
            @KLServiceParameter(code = "targetPath", name = "targetPath", description = "文件保存的磁盘目录地址", dataType = "STRING") final String targetPath,
            @KLServiceParameter(code = "entityCode", name = "entityCode", description = "智能体编码", dataType = "STRING") final String entityCode,
            @KLServiceParameter(code = "directory", name = "directory", description = "Minio存储目录", dataType = "STRING") final String directory,
            @KLServiceParameter(code = "uploadUrl", name = "uploadUrl", description = "上传文件的url请求地址", dataType = "STRING") final String uploadUrl
    ) throws Exception {
        JSONObject json = null;
        try {
            URL url = new URL(fileUrl);
            String outPath=targetPath;
            if(StringUtils.isBlank(outPath)) {
                outPath=System.getProperty("java.io.tmpdir");
            }
            File outputFile = new File(outPath);
            boolean flag=false;
            HttpURLConnection httpConn = (HttpURLConnection) url.openConnection();
            int responseCode = httpConn.getResponseCode();

            //检查服务器是否支持断点
            if (responseCode == HttpURLConnection.HTTP_OK) {
                long fileSize = httpConn.getContentLengthLong();

                //检查文件是否已存在
                long existingFileSize = outputFile.exists() ? outputFile.length() : 0;

                if (existingFileSize > 0 && existingFileSize < fileSize) {
                    //续传
                    httpConn.disconnect();
                    httpConn = (HttpURLConnection) url.openConnection();
                    httpConn.setRequestProperty("Range", "bytes=" + existingFileSize + "-");
                    responseCode = httpConn.getResponseCode();

                    if (responseCode == HttpURLConnection.HTTP_PARTIAL) {
                        LOG.info("断点续传，续传位置：" + existingFileSize);
                    } else {
                        LOG.info("服务不支持恢复。开始重新下载。");
                        existingFileSize = 0;
                    }
                }

                try (InputStream inputStream = httpConn.getInputStream();
                     RandomAccessFile outputStream = new RandomAccessFile(outputFile, "rw")) {

                    outputStream.seek(existingFileSize);

                    byte[] buffer = new byte[8192];
                    int bytesRead;

                    while ((bytesRead = inputStream.read(buffer)) != -1) {
                        outputStream.write(buffer, 0, bytesRead);
                    }
                }
                flag=true;
            } else if (responseCode == HttpURLConnection.HTTP_PARTIAL) {
                //处理续传
                try (InputStream inputStream = httpConn.getInputStream();
                     RandomAccessFile outputStream = new RandomAccessFile(outputFile, "rw")) {

                    byte[] buffer = new byte[8192];
                    int bytesRead;

                    while ((bytesRead = inputStream.read(buffer)) != -1) {
                        outputStream.write(buffer, 0, bytesRead);
                    }
                }
                flag=true;
            } else {
                LOG.error("Server returned HTTP code: " + responseCode);
            }
            if(flag){
                //下载成功则将文件上传到文件服务器
                json=uploadFile(outputFile, entityCode, directory, uploadUrl);
            }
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
