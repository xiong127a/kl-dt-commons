package com.zb.kl.kldtskeleton.aitools.utils;

import com.alibaba.fastjson.JSON;
import org.json.JSONObject;

import java.util.List;
import java.util.Map;

/**
 * 百度搜索引擎工具类
 */
public final class BaiduSearchUtils {

    /**
     * 执行百度搜索
     * @param searchContent 搜索内容
     * @return
     */
    public static JSONObject executeBaiduSearch(String searchContent) {
        BaiduSearchApi baiduSearchApi = new BaiduSearchApi();
        //搜索条数
        int numResults = 10;
        //是否打印调试日志
        Boolean debug = false;

        System.out.printf("---start search: [%s], expected number of results:[%d].%n", searchContent, numResults);

        /**
         * 调用百度搜索
         * results格式：
         * [{"rank":"1","abstract":"以智能机器创造无限生产力-上海智元新创技术有限... 官方 为加速机器人技术的发展,开拓更丰富的具身智能应用,智元机器人今天正式宣布推出自主研发的大型仿真框架A... 新闻中心 | 2025-02-27 中企”AgiBot”公司计划在哈萨克斯坦建立... 智元机器人官网  联系我们 上海智元新创技术有限公司提供业务、商务、供应商自荐及媒体合作联系方式。 新闻中心 央视报道揭秘上海智元新创技术有限公司的机器人量产超级工厂。 产品 智元远征a2交互服务机器人，适用于多种工作场景，提供产品参数及专业客户服务。","title":"以智能机器创造无限生产力-上海智元新创技术有限... 官方","url":"http://www.baidu.com/link?url=bCzkjExtJUl72J7fumGlzSlp4ch04ecQh2baXroVDJspHGR1IP0gH4usyCCBLoLG"},{"rank":"2","abstract":"智元机器人(2023年创立的机器... - 百度百科  智元机器人（AgiBot），是一家机器人品牌，隶属于上海智元新创技术有限公司，总部位于上海，致力于以AI+机器人的融合创新，研发和生产通用人形机器人，打造世界级智能机器人。2022年12月，彭志辉从华为离职，开启创业。2023年2月，彭志辉创立机器人品牌智元机...详情 品牌简介 发展历史 主要产品 相关合作 百度百科","title":"智元机器人(2023年创立的机器... - 百度百科","url":"http://www.baidu.com/link?url=dc7Knt26r1h5pF0qg25Zncj81o5I0eOTJfsMAQDis8-USgJV8BIA6k9IVtf5BRxkqJcFOmW7yXQ4sE3cRNgMJSiwEoG62qXKd9uW0oF0fWQH2wtONRLqZQ9n-h_uHH4F"},{"rank":"3","abstract":"智元机器人的最新相关信息 协同创新,加速具身智能产业发展--智元机器人与阶跃... 3月12日，智元机器人与阶跃星辰、库帕思分别签署战略合作协议，围绕具身智能模型技术创新、标准共建、语料库构建等方面，开展... 上观新闻昨天18:07  播报  暂停 库帕思与智元机器人签署战略合作协议 库帕思与智元机器人签署战略合作协议 人民财讯3月13日电，据智元机器人消息，3月12日，上海库帕思科技有限公司（简称“库帕思”）与上海智元新创技术有限公司（简称“智元机... 证券时报e公司2小时前  播报  暂停 阶跃星辰与智元机器人达成深度战略合作 每经北京3月13日电（记者 杨昕怡）《每日经济新闻","title":"智元机器人的最新相关信息","url":"http://www.baidu.com/link?url=__ZV33lHjAQ7PgTFwl7e2qrk7WtkKqT7X20Gg7gWTqCItiud5kDFxYM0h0SZ5bJX1unH-XZ8msxzddN6BzV44cmQxn5w-7MrGuiPoEionp9jzOWj40-G0mg5LQqZEguXbXf4U5OYG13DEGmmN0EaI_"},{"rank":"4","abstract":"8大机器人概念股龙头逐一分析,谁正宗,谁低估?_财富号_东方... 2024年2月29日 智元机器人、优必选、小米为代表的国内公司百花齐放,但和海外龙头还有不小差距。 由于大脑芯片的算法都由头部公司自研和掌握,然后外购零部件,所以机器人产业的投资机会主要在... 东方财富网   播报  暂停","title":"8大机器人概念股龙头逐一分析,谁正宗,谁低估?_财富号_东方...","url":"http://www.baidu.com/link?url=V_4moKXeG4Wyp3UIKY7HXc9-K90RX7uGqxSwjz6egqXTKAm3ne5JL8pIoUYc3mC4vUYvXmHwN3eVMLNNE9MTX3lC4peS9quB67ig3MAeX-i"},{"rank":"5","abstract":"大家还在搜 中国十大机器人公司中国机器人公司排名榜智元机器人核心供应商智元机器人概念股一览表中国机器人三巨头智元官网智元属于什么档次智元机器人股票300024","title":"","url":""},{"rank":"6","abstract":"人形机器人第一龙头,智元机器人!核心三龙头一触即发! 5天前 公司与智元机器人于2025年2月26日携手成立了合资公司,公司为控股股东,合资公司的业务涵盖智能机器人的研发、人工智能应用软件开发、智能机器人销售等多个与具身智能相关... 网易新闻   播报  暂停","title":"人形机器人第一龙头,智元机器人!核心三龙头一触即发!","url":"http://www.baidu.com/link?url=__ZV33lHjAQ7PgTFwl7e27sQZ1ri3CSxhK3UHPBN46deetUv3M2xAbI_Vvpe4_qG4E2B0WvQ6hldGe5LAYkMgq"},{"rank":"7","abstract":"自学干活自训练 智元机器人冲刺亿级数据“涌现”丨科技奇... 15小时前 在春晚舞台上“扭秧歌”、表演720度回旋踢还不够,如今机器人还能在葡萄上细腻缝针、悠然自得地骑自行车。两家由“90后”参与创业的国产智能机器人公司宇树科技、智元... 东方财富网   播报  暂停","title":"自学干活自训练 智元机器人冲刺亿级数据“涌现”丨科技奇...","url":"http://www.baidu.com/link?url=a7TesYwBEJKWnsJxOHIuNiw8wNFsx8FSr9aUN6JupbJPYpqpGna-3230ffn_v3NVrq3Zhw7zmDa4__6W4l5B__8NnTXPG0VyHDFukNuoPT3"},{"rank":"8","abstract":"智元,国内第一个千人下线的机器人公司 $瑞芯微(SH603893)$... 2025年2月3日 $瑞芯微(SH603893)$ $富临精工(SZ300432)$ $中大力德(SZ002896)$ 阿梭在节前的盘前贴结论鲜明:deepseek极大利好端侧:端侧算力和AI应用端,而人形机器人是AI应用的终极形态。是... 雪球   播报  暂停","title":"智元,国内第一个千人下线的机器人公司 $瑞芯微(SH603893)$...","url":"http://www.baidu.com/link?url=acjEH9P3yTXTvw0zx-fvTOEdbBvMjvqSpW3ovywAuiy2sbwctzF6OP1nJLA5FI7MyyKkpKVetZnqOxz6Pt5pjdu2fdROUcwUcHifbZcefuy"},{"rank":"9","abstract":"智元机器人 - 视频大全 - 高清在线观看  04:03 快评辛科技(2025.3.11)：智元发布灵犀X2，人... 好看视频  01:03 又来了智元机器人发布最新款人形机器人——灵... 哔哩哔哩  01:12 智元机器人发布全能探索机器人灵犀X2 好看视频  00:44 智元机器人计划在张江建设人形机器人二期工厂 好看视频  05:06 新华全媒+丨记者直击：聪明的人形机器人如何... 好看视频  00:47 智元机器人发布新模型，加速具身智能普及进程 创作者nmjkuiohty 查看更多视频 >","title":"智元机器人 - 视频大全 - 高清在线观看","url":"/sf/vsearch?pd=video&wd=%E6%99%BA%E5%85%83%E6%9C%BA%E5%99%A8%E4%BA%BA&tn=vsearch&lid=8b69c68b00024895&ie=utf-8&rsv_pq=8b69c68b00024895&rsv_spt=5&rsv_bp=1&f=8&atn=index"},{"rank":"10","abstract":"机器人大动作!智元机器人概念股汇总...@隆小白的动态 4天前 机器人大动作!智元机器人概念股汇总(名单),建议收藏。 月7日晚上,智元机器人(跟宇树科技一样,同为人形机器人四小龙之一,而且目前量产规模全球第一)联合创始人兼CTO彭志辉(稚晖君)宣称,... 隆小白 ","title":"机器人大动作!智元机器人概念股汇总...@隆小白的动态","url":"http://www.baidu.com/link?url=27NsYj88yFwuU_Lui0FcnNWcFwHbja6ZtIPkKpZaNsOH6wjHKLpT8s_br3kHV6b6AGvvQeUg9oULy1fPLseQy2UZPHUUWTXIHqjIOFoiIy3F_413PjCNBebm0G8EesgS"}]
         */
        List<Map<String, String>> results = baiduSearchApi.search(searchContent, numResults, debug);

        JSONObject jsonObject = new JSONObject();
        if (results != null) {
            System.out.println(JSON.toJSON(results));
            Object result = JSON.toJSON(results);
            jsonObject.put("code",100000);
            jsonObject.put("data",results);
//            return Response.success(result);
        } else {
            String result = String.format("start search: [%s] failed.%n", searchContent);
            jsonObject.put("code", 200500);
            jsonObject.put("message",result);
//            return Response.failure(-1, result);
        }

        return jsonObject;
    }

    public static void main(String[] args){
        String searchContent = "查一下小米集团2024年财报分析相关的文章";
        executeBaiduSearch(searchContent);
    }

}

