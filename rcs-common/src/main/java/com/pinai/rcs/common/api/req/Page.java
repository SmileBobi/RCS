package com.pinai.rcs.common.api.req;

import lombok.Data;

import java.io.Serializable;

/**
 * 分页对象
 * @author linpl
 */
@Data
public class Page implements Serializable {

    public static final int DEFAULT_PAGE_SIZE = 10;

    private int pageNo;

    private int pageSize;

    public Page() {
        this(0, DEFAULT_PAGE_SIZE);
    }

    public Page(int pageNo, int pageSize) {
        this.pageNo = Math.max(pageNo, 0);
        this.pageSize = pageSize <= 0 ? DEFAULT_PAGE_SIZE : pageSize;
    }

}
