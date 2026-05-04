package com.supermarket.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.supermarket.entity.PurchaseOrder;
import com.supermarket.entity.PurchaseOrderItem;
import com.supermarket.util.PageResult;
import java.util.Map;

public interface PurchaseOrderService extends IService<PurchaseOrder> {
    Map<String, Object> createPurchaseOrder(PurchaseOrder purchaseOrder, java.util.List<PurchaseOrderItem> items);
    PageResult getPurchaseOrderList(Integer page, Integer pageSize, String orderNo, Integer supplierId, Integer status);
    Map<String, Object> getPurchaseOrderDetail(Integer orderId);
    boolean auditPurchaseOrder(Integer orderId, Integer status, String remark);
}