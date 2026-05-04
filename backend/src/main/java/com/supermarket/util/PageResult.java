package com.supermarket.util;

import java.io.Serializable;

public class PageResult implements Serializable {
    private Long total;
    private Object records;

    public Long getTotal() {
        return total;
    }

    public void setTotal(Long total) {
        this.total = total;
    }

    public Object getRecords() {
        return records;
    }

    public void setRecords(Object records) {
        this.records = records;
    }
}