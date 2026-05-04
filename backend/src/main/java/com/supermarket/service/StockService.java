package com.supermarket.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.supermarket.entity.StockLog;
import com.supermarket.util.PageResult;

public interface StockService extends IService<StockLog> {
    PageResult getStockList(Integer page, Integer pageSize, String goodsName, Integer categoryId, Integer stockStatus);
    PageResult getStockAlertList();
    boolean adjustStock(Integer goodsId, Integer quantity, String remark);
    PageResult getTurnoverAnalysis(String startDate, String endDate);
}