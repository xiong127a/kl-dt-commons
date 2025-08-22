package com.zb.kl.kldtskeleton.skeleton;

import com.zb.kl.kldtmetadata.metadata.annotations.KLDigitalTwin;
import com.zb.kl.kldtmetadata.metadata.annotations.KLServiceDefinition;
import com.zb.kl.kldtmetadata.metadata.annotations.KLServiceParameter;
import com.zb.kl.kldtmetadata.metadata.annotations.KLServiceResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.RequestBody;
import com.huaban.analysis.jieba.JiebaSegmenter;
import com.huaban.analysis.jieba.SegToken;
import com.hankcs.hanlp.HanLP;
import com.hankcs.hanlp.seg.common.Term;

import org.wltea.analyzer.core.IKSegmenter;
import org.wltea.analyzer.core.Lexeme;

import edu.stanford.nlp.pipeline.*;
// 添加这些导入语句
import edu.stanford.nlp.ling.CoreAnnotations;
import edu.stanford.nlp.ling.CoreLabel;
import java.util.ArrayList;
import java.util.List;
import java.io.StringReader;
import java.util.Properties;

@Slf4j
@KLDigitalTwin(code = "TextFenci", name = "文本分词", description = "对文件内容进行分词")
public class TextFenci {
    @KLServiceDefinition(code = "fenci", name = "文本分词", description = "选择分词器分词")
    @KLServiceResult(code = "result", name = "执行结果", description = "文本分词结果", dataType = "String")
    public List<String> textfenci(
            @KLServiceParameter(code = "String", name = "文本", description = "需要分词的文本", dataType = "String", extraInfos = {"isRequired:true"}) @RequestBody(required = true) String rawText,
    @KLServiceParameter(code = "String", name = "文本", description = "分词器", dataType = "String", extraInfos = {"isRequired:true"}) @RequestBody(required = true) String fenciqi ) throws Exception {
        log.info("开始执行文本提取");
        List<String> tokens = new ArrayList<>();
        if(fenciqi.equals("jieba")) {
            tokens = jiebafc(rawText);
        }else if(fenciqi.equals("HanLP")){
            tokens = HanLPfc(rawText);
        }else if(fenciqi.equals("IK")){
            tokens = IKfc(rawText);
        }else if(fenciqi.equals("StanfordCoreNLP")){
            tokens = StanfordCoreNLPfc(rawText);
        }
        return tokens;
    }

    public List<String> jiebafc(String rawText) throws Exception{
        JiebaSegmenter segmenter = new JiebaSegmenter();
        List<SegToken> tos = segmenter.process(rawText, JiebaSegmenter.SegMode.INDEX);
        List<String> tokens = new ArrayList<>();
        for (int ii = 0; ii < tos.size(); ii++) {
            tokens.add(tos.get(ii).word);
        }
        return tokens;
    }
    public List<String> HanLPfc(String rawText) throws Exception{
        List<String> tokens = new ArrayList<>();
        List<Term> termList = HanLP.segment(rawText);
        for (int ii = 0; ii < termList.size(); ii++) {
            tokens.add(termList.get(ii).word);
        }
        return tokens;
    }

    public List<String> StanfordCoreNLPfc(String rawText) throws Exception{
        List<String> tokens = new ArrayList<>();
        Properties props = new Properties();
        props.setProperty("annotators", "tokenize, ssplit"); // 只需要分词
        props.setProperty("tokenize.language", "zh");

        StanfordCoreNLP pipeline = new StanfordCoreNLP(props);
//        String text = "哈工大计算机学院成立于1956年";

        Annotation document = new Annotation(rawText);
        pipeline.annotate(document);

        // 获取分词结果
        List<CoreLabel> tos = document.get(CoreAnnotations.TokensAnnotation.class);

        System.out.println("Stanford CoreNLP 分词结果:");
        for (CoreLabel token : tos) {
            tokens.add(token.word());
        }
        return tokens;
    }

    public List<String> IKfc(String rawText) throws Exception{
        List<String> tokens = new ArrayList<>();
        try (StringReader reader = new StringReader(rawText)) {
            IKSegmenter ik = new IKSegmenter(reader, true); // true启用智能分词
            Lexeme lex;
            System.out.println("IKAnalyzer 智能分词:");
            while ((lex = ik.next()) != null) {
                tokens.add(lex.getLexemeText());
            }
        }
        return tokens;
    }
}
