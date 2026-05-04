package com.supermarket.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.supermarket.entity.PurchaseOrder;
import com.supermarket.entity.PurchaseOrderItem;
import com.supermarket.entity.Supplier;
import com.supermarket.entity.User;
import com.supermarket.entity.Goods;
import com.supermarket.mapper.PurchaseOrderMapper;
import com.supermarket.mapper.PurchaseOrderItemMapper;
import com.supermarket.mapper.SupplierMapper;
import com.supermarket.mapper.UserMapper;
import com.supermarket.mapper.GoodsMapper;
import com.supermarket.service.PurchaseOrderService;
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
public class PurchaseOrderServiceImpl extends ServiceImpl<PurchaseOrderMapper, PurchaseOrder> implements PurchaseOrderService {

    @Autowired
    private PurchaseOrderItemMapper purchaseOrderItemMapper;

    @Autowired
    private SupplierMapper supplierMapper;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private GoodsMapper goodsMapper;

    @Override
    @Transactional
    public Map<String, Object> createPurchaseOrder(PurchaseOrder purchaseOrder, List<PurchaseOrderItem> items) {
        String orderNo = "PO" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        purchaseOrder.setOrderNo(orderNo);
        purchaseOrder.setStatus(1);
        purchaseOrder.setCreateTime(LocalDateTime.now());

        BigDecimal totalAmount = BigDecimal.ZERO;
        for (PurchaseOrderItem item : items) {
            totalAmount = totalAmount.add(item.getSubtotal());
        }
        purchaseOrder.setTotalAmount(totalAmount);

        baseMapper.insert(purchaseOrder);

        for (PurchaseOrderItem item : items) {
            item.setOrderId(purchaseOrder.getOrderId());
            purchaseOrderItemMapper.insert(item);
        }

        Map<String, Object> result = new HashMap<String, Object>();
        result.put("orderId", purchaseOrder.getOrderId());
        result.put("orderNo", orderNo);
        return result;
    }

    @Override
    public PageResult getPurchaseOrderList(Integer page, Integer pageSize, String orderNo, Integer supplierId, Integer status) {
        LambdaQueryWrapper<PurchaseOrder> wrapper = new LambdaQueryWrapper<>();
        if (orderNo != null && !orderNo.isEmpty()) {
            wrapper.eq(PurchaseOrder::getOrderNo, orderNo);
        }
        if (supplierId != null) {
            wrapper.eq(PurchaseOrder::getSupplierId, supplierId);
        }
        if (status != null) {
            wrapper.eq(PurchaseOrder::getStatus, status);
        }
        wrapper.orderByDesc(PurchaseOrder::getCreateTime);

        Long total = baseMapper.selectCount(wrapper);
        wrapper.last("LIMIT " + (page - 1) * pageSize + ", " + pageSize);
        List<PurchaseOrder> list = baseMapper.selectList(wrapper);

        List<Map<String, Object>> result = new ArrayList<Map<String, Object>>();
        for (PurchaseOrder order : list) {
            Map<String, Object> map = new HashMap<String, Object>();
            map.put("orderId", order.getOrderId());
            map.put("orderNo", order.getOrderNo());
            map.put("supplierId", order.getSupplierId());
            map.put("totalAmount", order.getTotalAmount());
            map.put("status", order.getStatus());
            map.put("createTime", order.getCreateTime());
            map.put("updateTime", order.getUpdateTime());

            if (order.getSupplierId() != null) {
                Supplier supplier = supplierMapper.selectById(order.getSupplierId());
                if (supplier != null) {
                    map.put("supplierName", supplier.getSupplierName());
                }
            }

            if (order.getCreateUserId() != null) {
                User user = userMapper.selectById(order.getCreateUserId());
                if (user != null) {
                    map.put("createUser", user.getRealName());
                }
            }

            result.add(map);
        }
        PageResult pageResult = new PageResult();
        pageResult.setTotal(total);
        pageResult.setRecords(result);
        return pageResult;
    }

    @Override
    public Map<String, Object> getPurchaseOrderDetail(Integer orderId) {
        PurchaseOrder purchaseOrder = baseMapper.selectById(orderId);
        LambdaQueryWrapper<PurchaseOrderItem> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PurchaseOrderItem::getOrderId, orderId);
        List<PurchaseOrderItem> items = purchaseOrderItemMapper.selectList(wrapper);

        Map<String, Object> result = new HashMap<String, Object>();
        result.put("orderId", purchaseOrder.getOrderId());
        result.put("orderNo", purchaseOrder.getOrderNo());
        result.put("supplierId", purchaseOrder.getSupplierId());
        result.put("totalAmount", purchaseOrder.getTotalAmount());
        result.put("status", purchaseOrder.getStatus());
        result.put("remark", purchaseOrder.getRemark());
        result.put("createTime", purchaseOrder.getCreateTime());
        result.put("updateTime", purchaseOrder.getUpdateTime());

        if (purchaseOrder.getSupplierId() != null) {
            Supplier supplier = supplierMapper.selectById(purchaseOrder.getSupplierId());
            if (supplier != null) {
                result.put("supplierName", supplier.getSupplierName());
            }
        }

        if (purchaseOrder.getCreateUserId() != null) {
            User user = userMapper.selectById(purchaseOrder.getCreateUserId());
            if (user != null) {
                result.put("createUser", user.getRealName());
            }
        }

        List<Map<String, Object>> itemList = new ArrayList<>();
        for (PurchaseOrderItem item : items) {
            Map<String, Object> itemMap = new HashMap<>();
            itemMap.put("goodsId", item.getGoodsId());
            itemMap.put("unitPrice", item.getUnitPrice());
            itemMap.put("quantity", item.getQuantity());
            itemMap.put("subtotal", item.getSubtotal());

            if (item.getGoodsId() != null) {
                Goods goods = goodsMapper.selectById(item.getGoodsId());
                if (goods != null) {
                    itemMap.put("goodsName", goods.getGoodsName());
                }
            }
            itemList.add(itemMap);
        }
        result.put("items", itemList);

        return result;
    }

    @Override
    public boolean auditPurchaseOrder(Integer orderId, Integer status, String remark) {
        PurchaseOrder order = baseMapper.selectById(orderId);
        if (order == null) {
            throw new RuntimeException("采购订单不存在");
        }
        order.setStatus(status);
        order.setAuditRemark(remark);
        return baseMapper.updateById(order) > 0;
    }
}