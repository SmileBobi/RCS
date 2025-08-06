package com.pinai.rcs.common.api.resp;

import lombok.Data;

import java.io.Serializable;
import java.util.Collections;
import java.util.List;

/**
 * 分页结果集
 *
 * @param <T> 结果集的类型
 * @author linpl
 */
@Data
public class PageResult<T> implements Serializable {

    private long total;

    private List<T> data;

    public PageResult() {
        this(0, Collections.emptyList());
    }

    public PageResult(long total, List<T> data) {
        this.total = total;
        this.data = data;
    }

}
