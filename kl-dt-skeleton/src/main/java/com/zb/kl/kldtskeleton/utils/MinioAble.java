package com.zb.kl.kldtskeleton.utils;

import com.zb.kl.kldtcommons.entity.dto.MinIoUploadResDTO;
import io.minio.ObjectWriteResponse;
import io.minio.Result;
import io.minio.StatObjectResponse;
import io.minio.messages.Item;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.util.List;
import java.util.Set;

/**
 * @date 2024/9/12 19:27
 * @author chenghuikang
 * @version 1.0
 * @description
 **/
public interface MinioAble {
    String MINIO_BUCKET_FILE_PATH = "ability-file/";

    MinIoUploadResDTO upload(MultipartFile multipartFile, String bucketName, String directory) throws Exception;

    MinIoUploadResDTO uploadInputStream(InputStream inputStream, String bucketName, String directory, String contentType, String originalFileName) throws Exception;

    String getObjectUrl(String bucketName, String objectName, Integer expiry);

    void removeObject(String bucketName, String fileName);

    /**
     * 批量移除文件
     * @param bucketName
     * @param fileNames
     */
    void removeObjects(String bucketName, Set<String> fileNames);

    ObjectWriteResponse putObject(String bucketName, MultipartFile multipartFile);

    ObjectWriteResponse putObject(String bucketName, String objectName, InputStream in, String contentType);

    InputStream getObject(String bucketName, String objectName);

    Iterable<Result<Item>> listObjects(String bucketName, String prefix, Boolean recursive);

    List<String> listObjectNames(String bucketName, String prefix, Boolean recursive);

    StatObjectResponse statObject(String bucketName, String objectName);
}
