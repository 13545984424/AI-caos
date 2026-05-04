package com.supermarket.controller;

import com.supermarket.entity.PurchaseOrder;
import com.supermarket.entity.PurchaseOrderItem;
import com.supermarket.service.PurchaseOrderService;
import com.supermarket.util.PageResult;
import com.supermarket.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/purchase")
public class PurchaseController {

    @Autowired
    private PurchaseOrderService purchaseOrderService;

    @PostMapping("/create")
    public Result<?> createPurchaseOrder(@RequestBody Map<String, Object> request) {
        try {
            PurchaseOrder purchaseOrder = new PurchaseOrder();
            purchaseOrder.setSupplierId((Integer) request.get("supplierId"));
            purchaseOrder.setRemark((String) request.get("remark"));
            purchaseOrder.setTotalAmount(new java.math.BigDecimal(request.get("totalAmount").toString()));
            List<Map<String, Object>> itemMaps = (List<Map<String, Object>>) request.get("items");
            List<PurchaseOrderItem> items = new java.util.ArrayList<>();
            for (Map<String, Object> itemMap : itemMaps) {
                PurchaseOrderItem item = new PurchaseOrderItem();
                item.setGoodsId((Integer) itemMap.get("goodsId"));
                item.setUnitPrice(new java.math.BigDecimal(itemMap.get("unitPrice").toString()));
                item.setQuantity((Integer) itemMap.get("quantity"));
                item.setSubtotal(new java.math.BigDecimal(itemMap.get("subtotal").toString()));
                items.add(item);
            }
            Map<String, Object> result = purchaseOrderService.createPurchaseOrder(purchaseOrder, items);
            return Result.success(result);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/list")
    public Result<?> getPurchaseOrderList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String orderNo,
            @RequestParam(required = false) Integer supplierId,
            @RequestParam(required = false) Integer status) {
        PageResult result = purchaseOrderService.getPurchaseOrderList(page, pageSize, orderNo, supplierId, status);
        return Result.success(result);
    }

    @GetMapping("/{id}")
    public Result<?> getPurchaseOrderDetail(@PathVariable Integer id) {
        Map<String, Object> result = purchaseOrderService.getPurchaseOrderDetail(id);
        return Result.success(result);
    }

    @PutMapping("/{id}/approve")
    public Result<?> approvePurchaseOrder(@PathVariable Integer id) {
        try {
            boolean result = purchaseOrderService.auditPurchaseOrder(id, 2, "审核通过");
            return Result.success(result);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PutMapping("/{id}/cancel")
    public Result<?> cancelPurchaseOrder(@PathVariable Integer id) {
        try {
            boolean result = purchaseOrderService.auditPurchaseOrder(id, 4, "订单取消");
            return Result.success(result);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PutMapping("/{id}/complete")
    public Result<?> completePurchaseOrder(@PathVariable Integer id) {
        try {
            boolean result = purchaseOrderService.auditPurchaseOrder(id, 3, "订单完成");
            return Result.success(result);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PutMapping("/{id}/audit")
    public Result<?> auditPurchaseOrder(
            @PathVariable Integer id,
            @RequestParam Integer status,
            @RequestParam(required = false) String remark) {
        try {
            boolean result = purchaseOrderService.auditPurchaseOrder(id, status, remark);
            return Result.success(result);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}