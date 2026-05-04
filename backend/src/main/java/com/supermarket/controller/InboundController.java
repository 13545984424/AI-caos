package com.supermarket.controller;

import com.supermarket.entity.InboundOrder;
import com.supermarket.service.InboundOrderService;
import com.supermarket.util.PageResult;
import com.supermarket.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/inbound")
public class InboundController {

    @Autowired
    private InboundOrderService inboundOrderService;

    @PostMapping("/create")
    public Result<?> createInboundOrder(@RequestBody InboundOrderRequest request) {
        try {
            Map<String, Object> result = inboundOrderService.createInboundOrder(request);
            return Result.success(result);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/list")
    public Result<?> getInboundOrderList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String inboundNo) {
        PageResult result = inboundOrderService.getInboundOrderList(page, pageSize, inboundNo);
        return Result.success(result);
    }

    @GetMapping("/{id}")
    public Result<?> getInboundOrderDetail(@PathVariable Integer id) {
        Map<String, Object> result = inboundOrderService.getInboundOrderDetail(id);
        return Result.success(result);
    }

    public static class InboundOrderRequest {
        private Integer purchaseOrderId;
        private Integer supplierId;
        private String remark;
        private Double totalAmount;
        private Integer totalQuantity;
        private List<OrderItem> items;

        public Integer getPurchaseOrderId() {
            return purchaseOrderId;
        }

        public void setPurchaseOrderId(Integer purchaseOrderId) {
            this.purchaseOrderId = purchaseOrderId;
        }

        public Integer getSupplierId() {
            return supplierId;
        }

        public void setSupplierId(Integer supplierId) {
            this.supplierId = supplierId;
        }

        public String getRemark() {
            return remark;
        }

        public void setRemark(String remark) {
            this.remark = remark;
        }

        public Double getTotalAmount() {
            return totalAmount;
        }

        public void setTotalAmount(Double totalAmount) {
            this.totalAmount = totalAmount;
        }

        public Integer getTotalQuantity() {
            return totalQuantity;
        }

        public void setTotalQuantity(Integer totalQuantity) {
            this.totalQuantity = totalQuantity;
        }

        public List<OrderItem> getItems() {
            return items;
        }

        public void setItems(List<OrderItem> items) {
            this.items = items;
        }
    }

    public static class OrderItem {
        private Integer goodsId;
        private String goodsName;
        private Double unitPrice;
        private Integer quantity;
        private Double subtotal;

        public Integer getGoodsId() {
            return goodsId;
        }

        public void setGoodsId(Integer goodsId) {
            this.goodsId = goodsId;
        }

        public String getGoodsName() {
            return goodsName;
        }

        public void setGoodsName(String goodsName) {
            this.goodsName = goodsName;
        }

        public Double getUnitPrice() {
            return unitPrice;
        }

        public void setUnitPrice(Double unitPrice) {
            this.unitPrice = unitPrice;
        }

        public Integer getQuantity() {
            return quantity;
        }

        public void setQuantity(Integer quantity) {
            this.quantity = quantity;
        }

        public Double getSubtotal() {
            return subtotal;
        }

        public void setSubtotal(Double subtotal) {
            this.subtotal = subtotal;
        }
    }
}