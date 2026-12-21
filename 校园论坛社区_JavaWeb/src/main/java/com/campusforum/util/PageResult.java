package com.campusforum.util;

import java.util.List;

/**
 * 通用分页结果对象。
 */
public class PageResult<T> {

    private final List<T> data;
    private final int pageNo;
    private final int pageSize;
    private final long totalCount;

    public PageResult(List<T> data, int pageNo, int pageSize, long totalCount) {
        this.data = data;
        this.pageNo = pageNo;
        this.pageSize = pageSize;
        this.totalCount = totalCount;
    }

    /** 把任意页码收敛到 [1, totalPages] 区间。 */
    public static int normalizePageNo(int pageNo, long totalCount, int pageSize) {
        int totalPages = totalCount <= 0 ? 0 : (int) ((totalCount + pageSize - 1) / pageSize);
        if (totalPages == 0) {
            return 1;
        }
        if (pageNo < 1) {
            return 1;
        }
        return Math.min(pageNo, totalPages);
    }

    public List<T> getData() {
        return data;
    }

    public int getPageNo() {
        return pageNo;
    }

    public int getPageSize() {
        return pageSize;
    }

    public long getTotalCount() {
        return totalCount;
    }

    public int getTotalPages() {
        if (totalCount <= 0) {
            return 0;
        }
        return (int) ((totalCount + pageSize - 1) / pageSize);
    }

    public boolean isHasPrev() {
        return pageNo > 1;
    }

    public boolean isHasNext() {
        return pageNo < getTotalPages();
    }
}
