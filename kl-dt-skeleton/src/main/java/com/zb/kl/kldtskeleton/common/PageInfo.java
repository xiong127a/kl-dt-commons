package com.zb.kl.kldtskeleton.common;

import com.baomidou.mybatisplus.core.metadata.IPage;
import org.apache.ibatis.type.Alias;

import java.util.Collections;
import java.util.List;

@Alias("PageInfo2")
public class PageInfo<T> {
    private List<T> totalList = Collections.emptyList();
    private Long total;
    private Long totalPage;
    private Long currentPage = 1L;
    private Long pageSize = 10L;

    public PageInfo() {
    }

    public PageInfo(List<T> totalList, Long total, Long totalPage, Long currentPage, Long pageSize) {
        this.totalList = totalList;
        this.total = total;
        this.totalPage = totalPage;
        this.currentPage = currentPage;
        this.pageSize = pageSize;
    }

    public static <T> PageInfo<T> page() {
        return new PageInfo();
    }

    public static <T> PageInfo<T> page(IPage<T> page) {
        return page(page.getRecords(), page.getTotal(), page.getPages(), page.getCurrent(), page.getSize());
    }

    public static <T> PageInfo<T> page(List<T> totalList, Long totalPage, Long currentPage, Long pageSize) {
        return page(totalList, (long)totalList.size(), totalPage, currentPage, pageSize);
    }

    public static <T> PageInfo<T> page(List<T> totalList, Long total, Long totalPage, Long currentPage, Long pageSize) {
        return new PageInfo(totalList, total, totalPage, currentPage, pageSize);
    }

    public List<T> getTotalList() {
        return this.totalList;
    }

    public Long getTotal() {
        return this.total;
    }

    public Long getTotalPage() {
        return this.totalPage;
    }

    public Long getCurrentPage() {
        return this.currentPage;
    }

    public Long getPageSize() {
        return this.pageSize;
    }

    public void setTotalList(List<T> totalList) {
        this.totalList = totalList;
    }

    public void setTotal(Long total) {
        this.total = total;
    }

    public void setTotalPage(Long totalPage) {
        this.totalPage = totalPage;
    }

    public void setCurrentPage(Long currentPage) {
        this.currentPage = currentPage;
    }

    public void setPageSize(Long pageSize) {
        this.pageSize = pageSize;
    }

    public boolean equals(Object o) {
        if (o == this) {
            return true;
        } else if (!(o instanceof PageInfo)) {
            return false;
        } else {
            PageInfo<?> other = (PageInfo)o;
            if (!other.canEqual(this)) {
                return false;
            } else {
                label71: {
                    Object this$total = this.getTotal();
                    Object other$total = other.getTotal();
                    if (this$total == null) {
                        if (other$total == null) {
                            break label71;
                        }
                    } else if (this$total.equals(other$total)) {
                        break label71;
                    }

                    return false;
                }

                Object this$totalPage = this.getTotalPage();
                Object other$totalPage = other.getTotalPage();
                if (this$totalPage == null) {
                    if (other$totalPage != null) {
                        return false;
                    }
                } else if (!this$totalPage.equals(other$totalPage)) {
                    return false;
                }

                label57: {
                    Object this$currentPage = this.getCurrentPage();
                    Object other$currentPage = other.getCurrentPage();
                    if (this$currentPage == null) {
                        if (other$currentPage == null) {
                            break label57;
                        }
                    } else if (this$currentPage.equals(other$currentPage)) {
                        break label57;
                    }

                    return false;
                }

                Object this$pageSize = this.getPageSize();
                Object other$pageSize = other.getPageSize();
                if (this$pageSize == null) {
                    if (other$pageSize != null) {
                        return false;
                    }
                } else if (!this$pageSize.equals(other$pageSize)) {
                    return false;
                }

                Object this$totalList = this.getTotalList();
                Object other$totalList = other.getTotalList();
                if (this$totalList == null) {
                    if (other$totalList == null) {
                        return true;
                    }
                } else if (this$totalList.equals(other$totalList)) {
                    return true;
                }

                return false;
            }
        }
    }

    protected boolean canEqual(Object other) {
        return other instanceof PageInfo;
    }

    public int hashCode() {
        int result = 1;
        Object $total = this.getTotal();
        result = result * 59 + ($total == null ? 43 : $total.hashCode());
        Object $totalPage = this.getTotalPage();
        result = result * 59 + ($totalPage == null ? 43 : $totalPage.hashCode());
        Object $currentPage = this.getCurrentPage();
        result = result * 59 + ($currentPage == null ? 43 : $currentPage.hashCode());
        Object $pageSize = this.getPageSize();
        result = result * 59 + ($pageSize == null ? 43 : $pageSize.hashCode());
        Object $totalList = this.getTotalList();
        result = result * 59 + ($totalList == null ? 43 : $totalList.hashCode());
        return result;
    }

    public String toString() {
        return "PageInfo(totalList=" + this.getTotalList() + ", total=" + this.getTotal() + ", totalPage=" + this.getTotalPage() + ", currentPage=" + this.getCurrentPage() + ", pageSize=" + this.getPageSize() + ")";
    }
}

