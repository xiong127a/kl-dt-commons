package com.zb.kl.kldtskeleton.skeleton;

import com.zb.kl.kldtmetadata.metadata.annotations.KLDigitalTwin;
import com.zb.kl.kldtmetadata.metadata.annotations.KLServiceDefinition;
import com.zb.kl.kldtmetadata.metadata.annotations.KLServiceParameter;
import com.zb.kl.kldtmetadata.metadata.annotations.KLServiceResult;
import lombok.extern.slf4j.Slf4j;
import org.apache.tika.Tika;
import org.apache.tika.exception.TikaException;
import org.apache.tika.metadata.Metadata;
import org.apache.tika.parser.AutoDetectParser;
import org.apache.tika.parser.ParseContext;
import org.apache.tika.parser.Parser;
import org.apache.tika.parser.ocr.TesseractOCRConfig;
import org.apache.tika.parser.ocr.TesseractOCRParser;
import org.apache.tika.sax.BodyContentHandler;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.xml.sax.ContentHandler;
import org.xml.sax.SAXException;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.security.MessageDigest;
/**
 * .
 *
 * @author wangyuzhu
 * @since 2025-08-14
 */
//@Slf4j
//@KLDigitalTwin(code = "ExtractModel1", name = "文本提取", description = "提取文件内容",disable = true)

//public class ExtractModel1 extends DigitalTwin {
public class ExtractModel1 {

    @Value("${ocr.ocrPath}")
    private String ocrPath;

    @Value("${ocr.Language}")
    private String Language;
    @Value("${ocr.PageSegMode}")
    private String PageSegMode;
    @Value("${ocr.EngineMode}")
    private String EngineMode;

    @KLServiceDefinition(code = "extract", name = "文本提取", description = "文本提取")
    @KLServiceResult(code = "result", name = "执行结果", description = "文本内容", dataType = "STRING")
    public static String extract(
            @KLServiceParameter(code = "file", name = "文件", description = "上传文件的字节流", dataType = "InputStream", extraInfos = {"isRequired:true"}) @RequestBody(required = true) byte[] file) throws Exception {
//        log.info("开始执行文本提取");
//        Tika tika = new Tika();
        // 此处得测试或做兼容常用格式（待做）
//        String filetype = tika.detect(file);
//        System.out.println(filetype);
        return parse(file);
//        return tika.parseToString(new ByteArrayInputStream(file));
    }

    private static String parse(byte[] file) throws Exception {
        Parser parser = new AutoDetectParser();
        ContentHandler handler = new BodyContentHandler(-1);
        Metadata metadata = new Metadata();
        ParseContext context = new ParseContext();
        // 配置Tesseract OCR
        TesseractOCRConfig ocrConfig = new TesseractOCRConfig();
        ocrConfig.setLanguage("chi_sim+eng"); // 简体中文+英文
//        ocrConfig.setLanguage(Language); // 简体中文+英文

        // 4. 图像预处理参数
        ocrConfig.setPreserveInterwordSpacing(true);
        ocrConfig.setApplyRotation(true);

        // 启用OpenCL加速（需Tesseract编译支持）
        System.setProperty("OMP_THREAD_LIMIT", "4");

        System.setProperty("TESSDATA_PREFIX", "C:/Program Files/Tesseract-OCR");
//        System.setProperty("TESSDATA_PREFIX", ocrPath);
        // 其他优化配置
        ocrConfig.setPageSegMode("6"); // 自动页面分割
//        ocrConfig.setPageSegMode(PageSegMode); // 自动页面分割
        System.setProperty("tesseract.ocr.engine.mode", "2");//设置引擎模式
//        System.setProperty("tesseract.ocr.engine.mode", EngineMode);//设置引擎模式

        context.set(TesseractOCRConfig.class, ocrConfig);
//        InputStream inputStream = new ByteArrayInputStream(a.getBytes(StandardCharsets.UTF_8));
//        InputStream inputStream= new ByteArrayInputStream(file);
//        parser.parse(inputStream, handler, metadata, context);
//        try(InputStream inputStream= Files.newInputStream(new File(file).toPath())) {
        try(InputStream inputStream= new ByteArrayInputStream(file)) {
            parser.parse(inputStream, handler, metadata, context);
        }
//        parser.parse(new ByteArrayInputStream(file), handler, metadata, context);
        return handler.toString();
    }

    // 读取文件到byte数组（兼容大文件）
    private static byte[] readFileToByteArray(String filePath) throws IOException {
        try (ByteArrayOutputStream bos = new ByteArrayOutputStream();
             BufferedInputStream bis = new BufferedInputStream(new FileInputStream(filePath))) {
            byte[] buffer = new byte[1024];
            int bytesRead;
            while ((bytesRead = bis.read(buffer)) != -1) {
                bos.write(buffer, 0, bytesRead);
            }
            return bos.toByteArray();
        }
    }

    private static boolean isFileIntact(byte[] bytes, String expectedHash) throws Exception {
        MessageDigest md = MessageDigest.getInstance("SHA-256");
        byte[] digest = md.digest(bytes);
        StringBuilder sb = new StringBuilder();
        for (byte b : digest) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString().equals(expectedHash);
    }
    public static void main(String[] args) {

        try {
            // 读取文件为字节数组
            byte[] fileBytes = Files.readAllBytes(Paths.get("D:\\work\\tika_pdf\\src\\main\\java\\org\\example\\cc.txt"));
////            byte[] fileBytes = readFileToByteArray("D:\\work\\tika_pdf\\src\\main\\java\\org\\example\\分块.doc");
////            String fullText = new String(fileBytes, StandardCharsets.UTF_8); // 依赖系统默认编码（如Windows可能是GBK）
////            / 1. 校验文件完整性（需提前获取正确哈希值）
//            String expectedHash = "5bd615220aade9c8f1e81721f394670bbb1da22e8295282c175e57e58d70be28";
//            if (!isFileIntact(fileBytes, expectedHash)) {
//                System.err.println("文件损坏或被篡改！");
//                return;
//            }
//
//            // 2. 转换为UTF-8字符串
//            String content = new String(fileBytes, StandardCharsets.UTF_8);
//            System.out.println("文件内容:\n" + content);
            String f="D:/work/tika_pdf/src/main/java/org/example/cc.txt";
            // 调用extract方法
            ExtractModel1 ee=new ExtractModel1();
            String result = extract(fileBytes);

            System.out.println("提取结果: " + result);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}