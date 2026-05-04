package com.supermarket.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.supermarket.controller.InboundController;
import com.supermarket.entity.InboundOrder;
import com.supermarket.entity.InboundOrderItem;
import com.supermarket.entity.Goods;
import com.supermarket.entity.Supplier;
import com.supermarket.entity.User;
import com.supermarket.entity.PurchaseOrder;
import com.supermarket.mapper.InboundOrderMapper;
import com.supermarket.mapper.InboundOrderItemMapper;
import com.supermarket.mapper.GoodsMapper;
import com.supermarket.mapper.SupplierMapper;
import com.supermarket.mapper.UserMapper;
import com.supermarket.mapper.PurchaseOrderMapper;
import com.supermarket.service.InboundOrderService;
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
public class InboundOrderServiceImpl extends ServiceImpl<InboundOrderMapper, InboundOrder> implements InboundOrderService {

    @Autowired
    private GoodsMapper goodsMapper;

    @Autowired
    private InboundOrderItemMapper inboundOrderItemMapper;

    @Autowired
    private SupplierMapper supplierMapper;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private PurchaseOrderMapper purchaseOrderMapper;

    @Override
    @Transactional
    public Map<String, Object> createInboundOrder(InboundController.InboundOrderRequest request) {
        InboundOrder inboundOrder = new InboundOrder();
        inboundOrder.setPurchaseOrderId(request.getPurchaseOrderId());
        inboundOrder.setSupplierId(request.getSupplierId());
        inboundOrder.setRemark(request.getRemark());
        inboundOrder.setTotalAmount(BigDecimal.valueOf(request.getTotalAmount()));
        
        String inboundNo = "IN" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        inboundOrder.setInboundNo(inboundNo);
        inboundOrder.setStatus(1);
        inboundOrder.setInboundTime(LocalDateTime.now());
        inboundOrder.setCreateTime(LocalDateTime.now());

        baseMapper.insert(inboundOrder);

        for (InboundController.OrderItem item : request.getItems()) {
            Goods goods = goodsMapper.selectById(item.getGoodsId());
            if (goods != null) {
                goods.setStock(goods.getStock() + item.getQuantity());
                goodsMapper.updateById(goods);
            }

            InboundOrderItem inboundOrderItem = new InboundOrderItem();
            inboundOrderItem.setInboundId(inboundOrder.getInboundId());
            inboundOrderItem.setGoodsId(item.getGoodsId());
            if (goods != null) {
                inboundOrderItem.setGoodsName(goods.getGoodsName());
            }
            inboundOrderItem.setQuantity(item.getQuantity());
            inboundOrderItem.setUnitPrice(BigDecimal.valueOf(item.getUnitPrice()));
            inboundOrderItem.setSubtotal(BigDecimal.valueOf(item.getSubtotal()));
            inboundOrderItemMapper.insert(inboundOrderItem);
        }

        Map<String, Object> result = new HashMap<String, Object>();
        result.put("inboundId", inboundOrder.getInboundId());
        result.put("inboundNo", inboundNo);
        return result;
    }

    @Override
    public PageResult getInboundOrderList(Integer page, Integer pageSize, String inboundNo) {
        List<InboundOrder> list = baseMapper.selectList(null);

        List<Map<String, Object>> result = new ArrayList<Map<String, Object>>();
        for (InboundOrder order : list) {
            Map<String, Object> map = new HashMap<String, Object>();
            map.put("inboundId", order.getInboundId());
            map.put("inboundNo", order.getInboundNo());
            map.put("totalAmount", order.getTotalAmount());
            map.put("status", order.getStatus());
            map.put("createTime", order.getCreateTime());
            result.add(map);
        }
        PageResult pageResult = new PageResult();
        pageResult.setTotal((long) list.size());
        pageResult.setRecords(result);
        return pageResult;
    }

    @Override
    public Map<String, Object> getInboundOrderDetail(Integer inboundId) {
        InboundOrder inboundOrder = baseMapper.selectById(inboundId);
        LambdaQueryWrapper<InboundOrderItem> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(InboundOrderItem::getInboundId, inboundId);
        List<InboundOrderItem> items = inboundOrderItemMapper.selectList(wrapper);

        int totalQuantity = 0;
        for (InboundOrderItem item : items) {
            totalQuantity += item.getQuantity();
        }

        Map<String, Object> result = new HashMap<String, Object>();
        result.put("inboundId", inboundOrder.getInboundId());
        result.put("inboundNo", inboundOrder.getInboundNo());
        result.put("purchaseOrderId", inboundOrder.getPurchaseOrderId());
        result.put("totalAmount", inboundOrder.getTotalAmount());
        result.put("totalQuantity", totalQuantity);
        result.put("remark", inboundOrder.getRemark());
        result.put("inboundTime", inboundOrder.getInboundTime());
        result.put("createTime", inboundOrder.getCreateTime());

        if (inboundOrder.getPurchaseOrderId() != null) {
            PurchaseOrder purchaseOrder = purchaseOrderMapper.selectById(inboundOrder.getPurchaseOrderId());
            if (purchaseOrder != null) {
                result.put("purchaseOrderNo", purchaseOrder.getOrderNo());
            }
        }

        if (inboundOrder.getSupplierId() != null) {
            Supplier supplier = supplierMapper.selectById(inboundOrder.getSupplierId());
            if (supplier != null) {
                result.put("supplierName", supplier.getSupplierName());
            }
        }

        if (inboundOrder.getCreateUserId() != null) {
            User user = userMapper.selectById(inboundOrder.getCreateUserId());
            if (user != null) {
                result.put("operator", user.getRealName());
            }
        }

        List<Map<String, Object>> itemList = new ArrayList<>();
        for (InboundOrderItem item : items) {
            Map<String, Object> itemMap = new HashMap<>();
            itemMap.put("goodsId", item.getGoodsId());
            itemMap.put("goodsName", item.getGoodsName());
            itemMap.put("quantity", item.getQuantity());
            itemMap.put("unitPrice", item.getUnitPrice());
            itemMap.put("subtotal", item.getSubtotal());
            itemList.add(itemMap);
        }
        result.put("items", itemList);

        return result;
    }
}