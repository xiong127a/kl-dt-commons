package com.zb.kl.kldtskeleton.text;
import com.zb.kl.kldtskeleton.skeleton.TextChuncks;
import com.zb.kl.kldtskeleton.skeleton.ExtractModel;
import com.zb.kl.kldtskeleton.skeleton.TextFenci;
import com.zb.kl.kldtskeleton.skeleton.TextRerank;
import org.junit.Test;

import java.util.Arrays;
import java.util.List;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Map;

import org.springframework.http.MediaType;
public class TextChunkTest {


//    @Test
//    public void chunk() throws Exception {
//        TextChuncks textChuncks = new TextChuncks();
//        String r=textChuncks.loadText("D:/work/knowledge_base_system/src/main/java/org/example/knowledgebase/chunker/t.txt");
//        List<?> tong=textChuncks.chosemode(r,"generalchunk");
//        for(TextChuncks.TextChunk t:tong) {
//            System.out.println(t.text+"\n");
//        }
//    }

    //@Test(timeout=100) 验证是否超过100毫秒
    //@Ignore  表来标识该用例跳过，不管用例运行成功还是失败
//    @Test
//    public void parentchildchunk() throws Exception {
//        TextChuncks textChuncks = new TextChuncks();
//        String r=textChuncks.loadText("D:/work/knowledge_base_system/src/main/java/org/example/knowledgebase/chunker/t.txt");
//        List<TextChuncks.ParentChunk> tong=textChuncks.parentchildchunk(r);
//    }
//    @Test
//    public void fenci() throws Exception{
//        TextFenci textfenci= new TextFenci();
//        String s = "语言检测与纠错：对非目标语言或拼写错误进行识别与修正，PyCorrector（基于语言模型 + 混淆集）、BERT-Corrector/GPT-3.5/4（基于预训练模型的上下文纠错）";
//        List<String> tokens = textfenci.textfenci(s,"StanfordCoreNLP");
//        //HanLP  jieba IK  StanfordCoreNLP
//        System.out.println(tokens);
////        工具选择建议：
////        精度优先：HanLP > Stanford CoreNLP
////        速度优先：Jieba
////        轻量级嵌入：IKAnalyzer (适合Lucene/Elasticsearch)
////        学术研究：THULAC/PKUseg (需Python接口，Java支持有限)
////        工业应用：HanLP/Jieba
//    }

    @Test
    public void jiexi()throws Exception{
        ExtractModel em=new ExtractModel();
        try {
            // 读取文件为字节数组
            byte[] fileBytes = Files.readAllBytes(Paths.get("D:\\work\\tika_pdf\\src\\main\\java\\org\\example\\cc.txt"));
            //cc.txt  we.bmp
            // 调用extract方法
            String result = em.extract(
                    fileBytes,                      // 文件字节流
                    MediaType.TEXT_PLAIN_VALUE     // 接受类型
            );

            System.out.println("提取结果: " + result);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    @Test
    public void rerank() throws Exception{


        String query = "人工智能是什么？";
        String modelPath = "D:/work/knowledge_base_system/rerank_models/bge-reranker-large";
        List<String> documents = Arrays.asList(
                "机器学习是人工智能的一个分支",
                "人工智能是模拟人类智能的计算机系统",
                "Java是一种编程语言，广泛用于企业开发",
                "深度学习利用神经网络处理复杂模式识别"
        );
        TextRerank textRerank=new TextRerank(modelPath);
//        List<String> retext=textRerank.rerank(query,documents);
        List<Map.Entry<String, Float>> retext=textRerank.textRerank(query,documents);
        System.out.println(retext);
    }
}
