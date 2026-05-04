package com.supermarket.controller;

import com.supermarket.entity.OutboundOrder;
import com.supermarket.service.OutboundOrderService;
import com.supermarket.util.PageResult;
import com.supermarket.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/outbound")
public class OutboundController {

    @Autowired
    private OutboundOrderService outboundOrderService;

    @PostMapping("/create")
    public Result<?> createOutboundOrder(@RequestBody OutboundOrderRequest request) {
        try {
            Map<String, Object> result = outboundOrderService.createOutboundOrder(request);
            return Result.success(result);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/list")
    public Result<?> getOutboundOrderList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String outboundNo) {
        PageResult result = outboundOrderService.getOutboundOrderList(page, pageSize, outboundNo);
        return Result.success(result);
    }

    @GetMapping("/{id}")
    public Result<?> getOutboundOrderDetail(@PathVariable Integer id) {
        Map<String, Object> result = outboundOrderService.getOutboundOrderDetail(id);
        return Result.success(result);
    }

    public static class OutboundOrderRequest {
        private Integer outboundType;
        private String remark;
        private Double totalAmount;
        private Integer totalQuantity;
        private List<OrderItem> items;

        public Integer getOutboundType() {
            return outboundType;
        }

        public void setOutboundType(Integer outboundType) {
            this.outboundType = outboundType;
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