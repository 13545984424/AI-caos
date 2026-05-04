package com.supermarket.controller;

import com.supermarket.entity.SaleOrder;
import com.supermarket.entity.SaleOrderItem;
import com.supermarket.service.SaleOrderService;
import com.supermarket.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/sale")
public class SaleController {

    @Autowired
    private SaleOrderService saleOrderService;

    @PostMapping("/create")
    public Result<?> createSaleOrder(@RequestBody Map<String, Object> request) {
        SaleOrder order = new SaleOrder();
        if (request.get("order") != null) {
            Map<String, Object> orderMap = (Map<String, Object>) request.get("order");
            if (orderMap.get("memberId") != null) {
                order.setMemberId(Integer.parseInt(orderMap.get("memberId").toString()));
            }
            if (orderMap.get("paymentMethod") != null) {
                order.setPaymentMethod(Integer.parseInt(orderMap.get("paymentMethod").toString()));
            }
            if (orderMap.get("pointsUsed") != null) {
                order.setPointsUsed(Integer.parseInt(orderMap.get("pointsUsed").toString()));
            }
            if (orderMap.get("pointsEarned") != null) {
                order.setPointsEarned(Integer.parseInt(orderMap.get("pointsEarned").toString()));
            }
            if (orderMap.get("remark") != null) {
                order.setRemark(orderMap.get("remark").toString());
            }
        }

        List<SaleOrderItem> items = new ArrayList<>();
        if (request.get("items") != null) {
            List<Map<String, Object>> itemMaps = (List<Map<String, Object>>) request.get("items");
            for (Map<String, Object> itemMap : itemMaps) {
                SaleOrderItem item = new SaleOrderItem();
                if (itemMap.get("goodsId") != null) {
                    item.setGoodsId(Integer.parseInt(itemMap.get("goodsId").toString()));
                }
                if (itemMap.get("goodsName") != null) {
                    item.setGoodsName(itemMap.get("goodsName").toString());
                }
                if (itemMap.get("barcode") != null) {
                    item.setBarcode(itemMap.get("barcode").toString());
                }
                if (itemMap.get("quantity") != null) {
                    item.setQuantity(Integer.parseInt(itemMap.get("quantity").toString()));
                }
                if (itemMap.get("unitPrice") != null) {
                    item.setUnitPrice(new BigDecimal(itemMap.get("unitPrice").toString()));
                }
                if (itemMap.get("subtotal") != null) {
                    item.setSubtotal(new BigDecimal(itemMap.get("subtotal").toString()));
                }
                items.add(item);
            }
        }

        Map<String, Object> result = saleOrderService.createSaleOrder(order, items);
        return Result.success(result);
    }

    @GetMapping("/order/list")
    public Result<?> getSaleOrderList(@RequestParam(defaultValue = "1") Integer page,
                                      @RequestParam(defaultValue = "10") Integer pageSize,
                                      @RequestParam(required = false) String orderNo,
                                      @RequestParam(required = false) String startDate,
                                      @RequestParam(required = false) String endDate) {
        return Result.success(saleOrderService.getSaleOrderList(page, pageSize, orderNo, startDate, endDate));
    }

    @GetMapping("/order/{id}")
    public Result<?> getSaleOrderDetail(@PathVariable Integer id) {
        return Result.success(saleOrderService.getSaleOrderDetail(id));
    }

    @PostMapping("/refund/{id}")
    public Result<?> refund(@PathVariable Integer id) {
        return Result.success("退货成功");
    }

    @GetMapping("/return/list")
    public Result<?> getReturnList() {
        return Result.success("暂无退货数据");
    }

    @GetMapping("/return/{id}")
    public Result<?> getReturnDetail(@PathVariable Integer id) {
        return Result.success("暂无退货数据");
    }

    @PostMapping("/return/{id}/approve")
    public Result<?> approveReturn(@PathVariable Integer id, @RequestBody Map<String, String> request) {
        return Result.success("退货已通过");
    }
}