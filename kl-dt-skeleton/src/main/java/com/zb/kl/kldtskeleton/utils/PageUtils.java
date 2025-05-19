package com.zb.kl.kldtskeleton.utils;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zb.kl.kldtskeleton.common.PageInfo;

import java.util.List;
import java.util.stream.Collectors;

public class PageUtils {

    /**
     * 获取总页数
     *
     * @param list     需要处理的集合
     * @param pageSize 每页显示多少条
     * @return
     */
    public static <T> long getTotalPage(List<T> list, Long pageSize) {
        int total = list.size();
        long totalPage = total % pageSize == 0 ? total / pageSize : total / pageSize + 1;
        return totalPage;
    }

    /**
     * 分页方法
     *
     * @param list     需要处理的集合
     * @param pageNo   当前页数
     * @param pageSize 每页显示多少条
     * @return
     */
    public static <T> PageInfo<T> getPageList(List<T> list, Long pageNo, Long pageSize) {
        PageInfo<T> result = new PageInfo<>();
        Long currentPage = pageNo == null ? 1 : pageNo;  //当前页
        Long size = pageSize == null ? 20 : pageSize;  //每页显示多少条
        List<T> pageList = list.stream().skip((currentPage - 1) * size).limit(size).collect(Collectors.toList());
        long totalPage = getTotalPage(list, size); //总共有多少页
        long total = list.size();  //总共多少条
        result.setPageSize(size);
        result.setCurrentPage(currentPage);
        result.setTotal(total);
        result.setTotalPage(totalPage);
        result.setTotalList(pageList);
        return result;
    }

    public static <T> IPage<T> pageList(List<T> list, Long pageNo, Long pageSize) {
        IPage<T> result = new Page<>();
        if (list != null) {
            Long current = pageNo == null || pageNo < 1 ? 1 : pageNo;  //当前页
            Long size = pageSize == null ? 20 : pageSize;  //每页显示多少条
            List<T> pageList = list.stream().skip((current - 1) * size).limit(size).collect(Collectors.toList());
            long totalPage = getTotalPage(list, size); //总共有多少页
            long total = list.size();  //总共多少条
            result.setSize(size);
            result.setCurrent(current);
            result.setTotal(total);
            result.setPages(totalPage);
            result.setRecords(pageList);
        }
        return result;
    }
}
