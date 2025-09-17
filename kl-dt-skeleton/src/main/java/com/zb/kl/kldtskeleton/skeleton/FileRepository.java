package com.zb.kl.kldtskeleton.skeleton;

import cn.hutool.core.date.DateTime;
import cn.hutool.core.util.StrUtil;
import cn.hutool.crypto.digest.MD5;
import com.alibaba.fastjson.JSONObject;
import com.zb.kl.kldtmetadata.metadata.annotations.*;
import com.zb.kl.kldtmetadata.types.DataSet;
import com.zb.kl.kldtmetadata.types.EventCategory;
import com.zb.kl.kldtmetadata.types.EventType;
import com.zb.kl.kldtmetadata.types.OriginType;
import com.zb.kl.kldtmetadata.types.basictypes.BasicBoolean;
import com.zb.kl.kldtmetadata.types.basictypes.BasicString;
import com.zb.kl.kldtmetadata.types.basictypes.BasicTimestamp;
import com.zb.kl.kldtmetadata.types.collections.KVCollection;
import com.zb.kl.kldtmetadata.utils.DataSchemaDefinitionFactory;
import com.zb.kl.kldtmetadata.utils.DataSetInstanceFactory;
import com.zb.kl.kldtskeleton.utils.MinioAble;
import com.zb.kl.kldtskeleton.utils.SpringContextUtil;
import com.zb.kl.kldtskeleton.utils.ThreadLocalUtil;
import io.minio.StatObjectResponse;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.apache.tika.Tika;
import org.apache.tika.exception.TikaException;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * 文档库
 *
 * @author qianyue
 * @since 2025-08-27
 */
@Slf4j
@KLConfigurationTables(definitions = {
        @KLConfigurationTable(code = "fileRepoConfig", name = "文档库配置", description = "文档库配置", order = 1003, items = {
                @KLFieldDefinition(code = "limitSize", name = "文件大小限制（M）", dataType = "INT", description = "可上传的文件大小最大值", ordinal = 1, extraInfos = {"isRequired:true,defaultValue:5"}),
                @KLFieldDefinition(code = "limitType", name = "文件类型", dataType = "STRING", description = "可上传的文件类型", ordinal = 2, extraInfos = {"isRequired:true"})
        }),
})
@KLEventDefinitions(events = {
        @KLEventDefinition(code = DataSchemaDefinitionFactory.FILE_REPOSITORY_PUT_EVENT, name = "文档库新增事件",
                description = "当文档库新增操作完成时触发该事件", category = EventCategory.EVENT, originType = OriginType.Builtin, eventType = EventType.ENTITY, fields = {
                        @KLFieldDefinition(code = "filename", name = "文件名", dataType = "STRING", description = "文件名", ordinal = 1),
                        @KLFieldDefinition(code = "isSuccess", name = "是否成功", dataType = "BOOLEAN", description = "新增是否成功", ordinal = 2),
                        @KLFieldDefinition(code = "timestamp", name = "操作时间", dataType = "TIMESTAMP", description = "操作时间", ordinal = 3)
                }),
        @KLEventDefinition(code = DataSchemaDefinitionFactory.FILE_REPOSITORY_REMOVE_EVENT, name = "文档库移除事件",
                description = "当文档库移除操作完成时触发该事件", category = EventCategory.EVENT, originType = OriginType.Builtin, eventType = EventType.ENTITY, fields = {
                        @KLFieldDefinition(code = "filename", name = "文件名", dataType = "STRING", description = "文件名", ordinal = 1),
                        @KLFieldDefinition(code = "isSuccess", name = "是否成功", dataType = "BOOLEAN", description = "移除是否成功", ordinal = 2),
                        @KLFieldDefinition(code = "timestamp", name = "操作时间", dataType = "TIMESTAMP", description = "操作时间", ordinal = 3)
                })
})
@KLDigitalTwin(code = "FileRepository", name = "文档库", description = "可基于文件层级目录的形式完成对若干文件的管理（上传新增/删除/列表/获取文件内容等）基本操作。")
public class FileRepository extends DigitalTwin {

//    @Value("${minio.fileRepositoryBucketName:file-repository}")
    public static final String FILE_REPOSITORY_BUCKET_NAME = "file-repository";

    private static final MinioAble minioComponent = SpringContextUtil.getBean(MinioAble.class);

//    @KLServiceDefinition(code = "putObject", name = "新增文件", description = "新增文件。")
//    @KLServiceResult(code = "result", name = "执行结果", description = "执行结果", dataType = "STRING")
//    public Object putObject(
//            @KLServiceParameter(code = "file", name = "文件", description = "新增的文件", dataType = "FILE", extraInfos = {"isRequired:true"}) @RequestBody(required = true) MultipartFile file,
////            @KLServiceParameter(code = "contentType", name = "文本类型", description = "上传文件的文本类型", dataType = "STRING", extraInfos = {"isRequired:true"}) String contentType,
//            @KLServiceParameter(code = "userCode", name = "用户编码", description = "用户编码或id", dataType = "STRING", extraInfos = {"isRequired:false"}) String userCode,
//            @KLServiceParameter(code = "directory", name = "目录", description = "新增文件所放置的目录", dataType = "STRING", extraInfos = {"isRequired:false"}) String directory) {
//        MinIoUploadResDTO upload;
//        try {
//            upload = minioComponent.upload(file, FILE_REPOSITORY_BUCKET_NAME, getFile(directory));
//        } catch (Exception e) {
//            throw new RuntimeException("文件新增（上传）失败！");
//        }
//        return upload;
//    }

    @KLServiceDefinition(code = "getPutDirectory", name = "获取新增目录", description = "获取新增目录。")
    @KLServiceResult(code = "result", name = "执行结果", description = "新增目录", dataType = "JSON")
    public JSONObject getPutDirectory(
            @KLServiceParameter(code = "directory", name = "目录", description = "上传文件所放置的目录", dataType = "STRING", extraInfos = {"isRequired:false"}) String directory) {
        JSONObject result = new JSONObject();
        result.put("bucket", FILE_REPOSITORY_BUCKET_NAME);
        result.put("directory", getFile(directory));
        result.put("secret", MD5.create().digestHex16(result.getString("bucket") + result.getString("directory")).substring(0, 6));
        return result;
    }

    @KLServiceDefinition(code = "removeObject", name = "删除文件", description = "删除文件。")
    @KLServiceResult(code = "result", name = "执行结果", description = "执行结果", dataType = "NOTHING")
    public void removeObject(
            @KLServiceParameter(code = "filename", name = "文件名", description = "文件名；格式：[dir/]test.doc; 如：aaa/test.doc; ", dataType = "STRING", extraInfos = {"isRequired:true"}) String filename) {
        minioComponent.removeObject(FILE_REPOSITORY_BUCKET_NAME, getFile(filename));
        try {
            this.pullEvent(filename, DataSchemaDefinitionFactory.FILE_REPOSITORY_REMOVE_EVENT);
        } catch (Exception e) {
            throw new RuntimeException("文档库删除事件触发失败!" + e.getMessage());
        }
    }

    public void pullEvent(String filename, String eventName) throws Exception {
        DataSet dataSet_event = DataSetInstanceFactory.createDataSetFromDataSchema(eventName);
        KVCollection result=new KVCollection();
        result.put("success", new BasicBoolean(true));
        result.put("filename", new BasicString(filename));
        result.put("timestamp", new BasicTimestamp(System.currentTimeMillis()));
        dataSet_event.addRow(result);
        fireEvent(eventName, DateTime.of(new Date().getTime()),dataSet_event);
    }

//    @KLServiceDefinition(code = "replace", name = "替换", description = "替换文档。")
//    @KLServiceResult(code = "result", name = "执行结果", description = "执行结果", dataType = "STRING")
//    public String replace(
//            @KLServiceParameter(code = "file", name = "文件", description = "上传文件的字节流", dataType = "FILE", extraInfos = {"isRequired:true"}) @RequestBody(required = true) byte[] file,
//            @KLServiceParameter(code = "accept", name = "请求方接收类型", description = "请求方可以接受服务方回发的类型，默认：text/plain", dataType = "STRING", extraInfos = {"isRequired:false"}) @RequestHeader(value = "Accept", required = false, defaultValue = MediaType.TEXT_PLAIN_VALUE) String accept) throws TikaException, IOException {
//
//        return null;
//    }

    @KLServiceDefinition(code = "listObjectNames", name = "文件列表", description = "文件列表")
    @KLServiceResult(code = "result", name = "执行结果", description = "列表", dataType = "String_Array")
    public List<String> listObjectNames(
            @KLServiceParameter(code = "directory", name = "目录", description = "上传文件所放置的目录", dataType = "STRING", extraInfos = {"isRequired:false"}) String directory,
            @KLServiceParameter(code = "recursive", name = "是否递归", description = "是否递归", dataType = "BOOLEAN", extraInfos = {"isRequired:false"}) Boolean recursive) {
        String realDir = getFile(directory) + "/";
        List<String> nameList = minioComponent.listObjectNames(FILE_REPOSITORY_BUCKET_NAME, realDir, recursive);
        List<String> retList = new ArrayList<>();
        nameList.forEach(name -> retList.add(name.replace(realDir, "")));
        return retList;
    }

    @KLServiceDefinition(code = "getObject", name = "文件字节数组", description = "获取文件字节数组。")
    @KLServiceResult(code = "result", name = "执行结果", description = "文件字节数组", dataType = "BYTE_ARRAY")
    public byte[] getObject(
            @KLServiceParameter(code = "filename", name = "文件名", description = "文件名；格式：[dir/]test.doc; 如：aaa/test.doc; ", dataType = "STRING", extraInfos = {"isRequired:true"}) String filename) {
        InputStream inputStream = minioComponent.getObject(FILE_REPOSITORY_BUCKET_NAME, getFile(filename));
        try {
            return inputStream.readAllBytes();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    @KLServiceDefinition(code = "getObjectContent", name = "文件内容", description = "获取文件内容。")
    @KLServiceResult(code = "result", name = "执行结果", description = "文本内容", dataType = "STRING")
    public String getObjectContent(
            @KLServiceParameter(code = "filename", name = "文件名", description = "文件名；格式：[dir/]test.doc; 如：aaa/test.doc; ", dataType = "STRING", extraInfos = {"isRequired:true"}) String filename) throws IOException, TikaException {
        InputStream inputStream = minioComponent.getObject(FILE_REPOSITORY_BUCKET_NAME, getFile(filename));
        if (inputStream != null && inputStream.available() > 0) {
            Tika tika = new Tika();
            // 此处得测试或做兼容常用格式（待做）
            return tika.parseToString(inputStream);
        }
        return "";
    }

    @KLServiceDefinition(code = "getObjectURL", name = "文件访问地址", description = "获取文件访问地址。")
    @KLServiceResult(code = "result", name = "执行结果", description = "访问地址", dataType = "STRING")
    public String getObjectURL(
            @KLServiceParameter(code = "filename", name = "文件名", description = "文件名；格式：[dir/]test.doc; 如：aaa/test.doc; ", dataType = "STRING", extraInfos = {"isRequired:true"}) String filename) {
        return minioComponent.getObjectUrl(FILE_REPOSITORY_BUCKET_NAME, getFile(filename), null);
    }

    @KLServiceDefinition(code = "statObject", name = "文件元数据", description = "获取对象的元数据。调用statObject()来判断对象是否存在。如果不存在则返回null，否则则代表对象存在。")
    @KLServiceResult(code = "result", name = "执行结果", description = "返回元数据或null", dataType = "String")
    public String statObject(
            @KLServiceParameter(code = "filename", name = "文件名", description = "文件名；格式：[dir/]test.doc; 如：aaa/test.doc; ", dataType = "STRING", extraInfos = {"isRequired:true"}) String filename) {
        StatObjectResponse statObjectResponse;
        try {
            statObjectResponse = minioComponent.statObject(FILE_REPOSITORY_BUCKET_NAME, getFile(filename));
        } catch (Exception e) {
            statObjectResponse = null;
        }
        return JSONObject.toJSONString(statObjectResponse);
    }

    private String getFile(String file) {
        String entityCode = ThreadLocalUtil.getEntityCode();
        String twinCode = ThreadLocalUtil.getTwinCode();
        return StrUtil.isNotEmpty(file) ? twinCode + "/" + entityCode + "/" + file : twinCode + "/" + entityCode;
    }

    @Data
    public static class MetaPath {
        private String bucket;
        private String directory;
        private String secret;

        public boolean isIllegal() {
            if (StrUtil.isEmpty(bucket)) {
                return true;
            }
            if (StrUtil.isEmpty(secret)) {
                return true;
            }
            return !secret.equals(MD5.create().digestHex16(this.bucket + this.directory).substring(0, 6));
        }

        public String generateSecret() {
            return MD5.create().digestHex16(this.bucket + this.directory).substring(0, 6);
        }
    }
}
