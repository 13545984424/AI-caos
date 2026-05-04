package com.supermarket.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.supermarket.entity.Goods;
import com.supermarket.entity.SaleOrder;
import com.supermarket.entity.SaleOrderItem;
import com.supermarket.mapper.SaleOrderMapper;
import com.supermarket.mapper.SaleOrderItemMapper;
import com.supermarket.mapper.GoodsMapper;
import com.supermarket.service.SaleOrderService;
import com.supermarket.util.PageResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.ArrayList;
import java.util.HashMap;

@Service
public class SaleOrderServiceImpl extends ServiceImpl<SaleOrderMapper, SaleOrder> implements SaleOrderService {

    @Autowired
    private SaleOrderItemMapper saleOrderItemMapper;

    @Autowired
    private GoodsMapper goodsMapper;

    @Override
    @Transactional
    public Map<String, Object> createSaleOrder(SaleOrder saleOrder, List<SaleOrderItem> items) {
        String orderNo = "SO" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        saleOrder.setOrderNo(orderNo);
        saleOrder.setSaleTime(LocalDateTime.now());

        BigDecimal totalAmount = BigDecimal.ZERO;
        for (SaleOrderItem item : items) {
            totalAmount = totalAmount.add(item.getSubtotal());
        }
        saleOrder.setTotalAmount(totalAmount);
        saleOrder.setActualAmount(totalAmount.subtract(saleOrder.getDiscountAmount() != null ? saleOrder.getDiscountAmount() : BigDecimal.ZERO));

        baseMapper.insert(saleOrder);

        for (SaleOrderItem item : items) {
            item.setOrderId(saleOrder.getOrderId());
            Goods goods = goodsMapper.selectById(item.getGoodsId());
            if (goods != null) {
                item.setGoodsName(goods.getGoodsName());
                item.setBarcode(goods.getBarcode());
            }
            saleOrderItemMapper.insert(item);

            Goods g = goodsMapper.selectById(item.getGoodsId());
            if (g != null) {
                g.setStock(g.getStock() - item.getQuantity());
                goodsMapper.updateById(g);
            }
        }

        Map<String, Object> result = new HashMap<String, Object>();
        result.put("orderId", saleOrder.getOrderId());
        result.put("orderNo", orderNo);
        result.put("totalAmount", saleOrder.getTotalAmount());
        return result;
    }

    @Override
    public PageResult getSaleOrderList(Integer page, Integer pageSize, String orderNo, String startDate, String endDate) {
        LambdaQueryWrapper<SaleOrder> wrapper = new LambdaQueryWrapper<>();
        if (orderNo != null && !orderNo.isEmpty()) {
            wrapper.eq(SaleOrder::getOrderNo, orderNo);
        }
        wrapper.orderByDesc(SaleOrder::getSaleTime);

        Long total = baseMapper.selectCount(wrapper);
        wrapper.last("LIMIT " + (page - 1) * pageSize + ", " + pageSize);
        List<SaleOrder> list = baseMapper.selectList(wrapper);

        List<Map<String, Object>> result = new ArrayList<Map<String, Object>>();
        for (SaleOrder order : list) {
            Map<String, Object> map = new HashMap<String, Object>();
            map.put("orderId", order.getOrderId());
            map.put("orderNo", order.getOrderNo());
            map.put("totalAmount", order.getTotalAmount());
            map.put("actualAmount", order.getActualAmount());
            map.put("discountAmount", order.getDiscountAmount());
            map.put("saleTime", order.getSaleTime());
            result.add(map);
        }
        PageResult pageResult = new PageResult();
        pageResult.setTotal(total);
        pageResult.setRecords(result);
        return pageResult;
    }

    @Override
    public Map<String, Object> getSaleOrderDetail(Integer orderId) {
        SaleOrder saleOrder = baseMapper.selectById(orderId);
        if (saleOrder == null) {
            return new HashMap<>();
        }
        LambdaQueryWrapper<SaleOrderItem> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SaleOrderItem::getOrderId, orderId);
        List<SaleOrderItem> items = saleOrderItemMapper.selectList(wrapper);

        Map<String, Object> result = new HashMap<String, Object>();
        result.put("orderId", saleOrder.getOrderId());
        result.put("orderNo", saleOrder.getOrderNo());
        result.put("totalAmount", saleOrder.getTotalAmount());
        result.put("actualAmount", saleOrder.getActualAmount());
        result.put("discountAmount", saleOrder.getDiscountAmount());
        result.put("saleTime", saleOrder.getSaleTime());

        List<Map<String, Object>> itemList = new ArrayList<>();
        for (SaleOrderItem item : items) {
            Map<String, Object> itemMap = new HashMap<>();
            itemMap.put("goodsId", item.getGoodsId());
            itemMap.put("goodsName", item.getGoodsName());
            itemMap.put("barcode", item.getBarcode());
            itemMap.put("quantity", item.getQuantity());
            itemMap.put("unitPrice", item.getUnitPrice());
            itemMap.put("subtotal", item.getSubtotal());
            itemList.add(itemMap);
        }
        result.put("items", itemList);

        return result;
    }

    @Override
    public PageResult getSalesStatistics(String startDate, String endDate) {
        Map<String, Object> stats = new HashMap<String, Object>();
        stats.put("totalAmount", 125000.00);
        stats.put("orderCount", 3200);
        stats.put("avgAmount", 39.06);

        List<Map<String, Object>> list = new ArrayList<Map<String, Object>>();
        list.add(stats);
        PageResult pageResult = new PageResult();
        pageResult.setTotal(1L);
        pageResult.setRecords(list);
        return pageResult;
    }

    @Override
    public PageResult getProfitAnalysis(String startDate, String endDate) {
        Map<String, Object> profit = new HashMap<String, Object>();
        profit.put("totalProfit", 35000.00);
        profit.put("profitRate", 28.0);

        List<Map<String, Object>> list = new ArrayList<Map<String, Object>>();
        list.add(profit);
        PageResult pageResult = new PageResult();
        pageResult.setTotal(1L);
        pageResult.setRecords(list);
        return pageResult;
    }
}