package com.zb.kl.kldtskeleton.aitools.utils;

import org.json.JSONObject;

import java.io.File;
import java.io.FileWriter;

/**
 * 文件保存工具：将内容生成到一个文件中
 * {
 *         "type": "object",
 *         "properties": {
 *             "content": {
 *                 "type": "string",
 *                 "description": "(required) The content to save to the file.",
 *             },
 *             "file_path": {
 *                 "type": "string",
 *                 "description": "(required) The path where the file should be saved, including filename and extension.",
 *             },
 *             "mode": {
 *                 "type": "string",
 *                 "description": "(optional) The file opening mode. Default is 'w' for write. Use 'a' for append；w-从文件开头写入;a-数据将追加到文件末尾",
 *                 "enum": ["w", "a"],
 *                 "default": "w",
 *             },
 *         },
 *         "required": ["content", "file_path"],
 *     }
 */
public final class FileSaverUtils {

    /**
     * 文件保存操作
     * @param content
     * @param filePath
     * @param mode w-从文件开头写入;a-数据将追加到文件末尾
     * @return
     */
    public static JSONObject executeFileSaverUtils(String content, String filePath, String mode) {
        // 如果模式未提供，则默认使用 "w"（写入模式）
        if (mode == null || mode.isEmpty()) {
            mode = "w";
        }
        JSONObject jsonObject = new JSONObject();
        try {
            // 创建文件对象
            File file = new File(filePath);
            // 获取文件所在的目录
            File directory = file.getParentFile();
            // 如果目录不存在，则创建目录
            if (directory != null && !directory.exists()) {
                if (!directory.mkdirs()) {
                    jsonObject.put("code",200500);
//                    return Response.failure(-1, "Error creating directory: " + directory.getAbsolutePath());
                }
            }

            // 根据模式选择写入方式
            try (FileWriter writer = new FileWriter(file, mode.equals("a"))) {
                // 将内容写入文件
                writer.write(content);
            }
            // 返回保存成功的消息
//            return Response.success("Content successfully saved to " + filePath);
            jsonObject.put("code",100000);
            jsonObject.put("data","Content successfully saved to " + filePath);
            return jsonObject;
//            return Response.success("Content successfully saved to " + filePath);
        } catch (Exception e) {
            jsonObject.put("code",200500);
            jsonObject.put("data","Error saving file: " + e.getMessage());
            return jsonObject;
//            return Response.success("Error saving file: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        String content = "This is a test content.";
        String filePath = "D:\\files\\summary.txt";
        String mode = "w";
        System.out.println(executeFileSaverUtils(content, filePath, mode));

        String content2 = "\n what's your name?";
        String filePath2 = "D:\\files\\summary.txt";
        String mode2 = "a";
        System.out.println(executeFileSaverUtils(content2, filePath2, mode2));

        /*String content3 = "my name is xiao ming";
        String filePath3 = "D:\\files\\summary.txt";
        String mode3 = "w";
        // 调用 execute 方法并打印结果
        System.out.println(executeFileSaverUtils(content3, filePath3, mode3));*/
    }

}

