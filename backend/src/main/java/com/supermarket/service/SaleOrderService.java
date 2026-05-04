package com.supermarket.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.supermarket.entity.SaleOrder;
import com.supermarket.entity.SaleOrderItem;
import com.supermarket.util.PageResult;
import java.util.List;
import java.util.Map;

public interface SaleOrderService extends IService<SaleOrder> {
    Map<String, Object> createSaleOrder(SaleOrder saleOrder, List<SaleOrderItem> items);
    PageResult getSaleOrderList(Integer page, Integer pageSize, String orderNo, String startDate, String endDate);
    Map<String, Object> getSaleOrderDetail(Integer orderId);
    PageResult getSalesStatistics(String startDate, String endDate);
    PageResult getProfitAnalysis(String startDate, String endDate);
}