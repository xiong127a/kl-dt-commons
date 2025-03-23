package com.zb.kl.kldtskeleton.aitools.utils;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 百度搜索接口
 * 模仿浏览器访问百度获取信息
 */
public class BaiduSearchApi {
    private static final int ABSTRACT_MAX_LENGTH = 300;
    private static final String BAIDU_HOST_URL = "https://www.baidu.com";
    private static final String BAIDU_SEARCH_URL = "https://www.baidu.com/s?ie=utf-8&tn=baidu&wd=";

    private static final Map<String, String> HEADERS = new HashMap() {{
        put("Accept", "text/html,application/xhtml+xml,application/xml;q=0.9,image/webp,image/apng,*/*;q=0.8");
        put("Content-Type", "application/x-www-form-urlencoded");
        put("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/68.0.3440.106 Safari/537.36");
        put("Referer", "https://www.baidu.com/");
        put("Accept-Encoding", "gzip, deflate");
        put("Accept-Language", "zh-CN,zh;q=0.9");
    }};

    /**
     * 搜索
     *
     * @param keyword      搜索关键词
     * @param numResults   搜索结果数量
     * @param debug        是否打印调试信息
     * @return 搜索结果
     */
    public List<Map<String, String>> search(String keyword, int numResults, boolean debug) {
        List<Map<String, String>> results = new ArrayList<>();
        int page = 1;
        String nextUrl = BAIDU_SEARCH_URL + keyword;

        // 循环直到收集到足够的结果或没有更多结果可收集
        while (results.size() < numResults) {
            // 解析当前搜索页面的HTML，并获取结果和下一页的URL
            ParseResult parseResult = parseHtml(nextUrl, results.size(), debug);
            if (parseResult.data != null) {
                results.addAll(parseResult.data);
                if (debug) {
                    System.out.printf("---searching[%s], finish parsing page %d, results number=%d%n",
                            keyword, page, parseResult.data.size());
                    parseResult.data.forEach(System.out::println);
                }
            }

            // 如果没有下一页的URL，则说明已经到达搜索结果的最后一页
            if (parseResult.nextUrl == null) {
                if (debug) {
                    System.out.println("already search the last page.");
                }
                break;
            }
            // 更新下一页的URL并递增页码
            nextUrl = parseResult.nextUrl;
            page++;
        }

        if (debug) {
            System.out.printf("\n---search [%s] finished. total results number=%d！%n",
                    keyword, results.size());
        }

        return results.size() > numResults ? results.subList(0, numResults) : results;
    }

    /**
     * 解析百度搜索结果页面
     *
     * @param url          页面url
     * @param rankStart    当前页面起始排名
     * @param debug        是否打印调试信息
     * @return 解析结果
     */
    private ParseResult parseHtml(String url, int rankStart, boolean debug) {
        try {
            Document doc = Jsoup.connect(url)
                    .headers(HEADERS)
                    .get();

            List<Map<String, String>> data = new ArrayList<>();
            Element contentLeft = doc.getElementById("content_left");
            if (contentLeft != null) {
                for (Element div : contentLeft.children()) {
                    if (!div.hasClass("c-container")) {
                        continue;
                    }

                    String title = "";
                    String link = "";
                    String abstractText = "";
                    try {
                        Element h3 = div.selectFirst("h3");
                        if (h3 != null) {
                            title = h3.text().trim();
                            Element a = h3.selectFirst("a");
                            if (a != null) {
                                link = a.attr("href").trim();
                            }
                        }

                        Element abstractDiv = div.selectFirst("div.c-abstract");
                        if (abstractDiv != null) {
                            abstractText = abstractDiv.text().trim();
                        } else if (div.selectFirst("div") != null) {
                            abstractText = div.selectFirst("div").text().trim();
                        }

                        if (abstractText.length() > ABSTRACT_MAX_LENGTH) {
                            abstractText = abstractText.substring(0, ABSTRACT_MAX_LENGTH);
                        }

                        rankStart++;
                        Map<String, String> result = new HashMap<>();
                        //标题、摘要、链接、排名
                        result.put("title", title);
                        result.put("abstract", abstractText);
                        result.put("url", link);
                        result.put("rank", String.valueOf(rankStart));
                        data.add(result);
                    } catch (Exception e) {
                        if (debug) {
                            System.out.printf("catch exception during parsing page html, e=%s%n", e);
                        }
                    }
                }
            }

            Elements nextButtons = doc.select("a.n");
            if (nextButtons.isEmpty() || nextButtons.last().text().contains("上一页")) {
                return new ParseResult(data, null);
            }

            String nextUrl = BAIDU_HOST_URL + nextButtons.last().attr("href");
            return new ParseResult(data, nextUrl);
        } catch (IOException e) {
            if (debug) {
                System.out.printf("catch exception during parsing page html, e：%s%n", e);
            }
            return new ParseResult(null, null);
        }
    }

    /**
     * 解析结果
     */
    private static class ParseResult {
        List<Map<String, String>> data;
        String nextUrl;

        ParseResult(List<Map<String, String>> data, String nextUrl) {
            this.data = data;
            this.nextUrl = nextUrl;
        }
    }

}
