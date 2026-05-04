package com.supermarket.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.supermarket.controller.OutboundController;
import com.supermarket.entity.OutboundOrder;
import com.supermarket.entity.OutboundOrderItem;
import com.supermarket.entity.Goods;
import com.supermarket.entity.User;
import com.supermarket.mapper.OutboundOrderMapper;
import com.supermarket.mapper.OutboundOrderItemMapper;
import com.supermarket.mapper.GoodsMapper;
import com.supermarket.mapper.UserMapper;
import com.supermarket.service.OutboundOrderService;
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
public class OutboundOrderServiceImpl extends ServiceImpl<OutboundOrderMapper, OutboundOrder> implements OutboundOrderService {

    @Autowired
    private GoodsMapper goodsMapper;

    @Autowired
    private OutboundOrderItemMapper outboundOrderItemMapper;

    @Autowired
    private UserMapper userMapper;

    @Override
    @Transactional
    public Map<String, Object> createOutboundOrder(OutboundController.OutboundOrderRequest request) {
        OutboundOrder outboundOrder = new OutboundOrder();
        outboundOrder.setOutboundType(request.getOutboundType());
        outboundOrder.setRemark(request.getRemark());
        outboundOrder.setTotalAmount(BigDecimal.valueOf(request.getTotalAmount()));
        
        String outboundNo = "OUT" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        outboundOrder.setOutboundNo(outboundNo);
        outboundOrder.setStatus(1);
        outboundOrder.setOutboundTime(LocalDateTime.now());
        outboundOrder.setCreateTime(LocalDateTime.now());

        baseMapper.insert(outboundOrder);

        for (OutboundController.OrderItem item : request.getItems()) {
            Goods goods = goodsMapper.selectById(item.getGoodsId());
            if (goods != null) {
                goods.setStock(goods.getStock() - item.getQuantity());
                goodsMapper.updateById(goods);
            }
        }

        Map<String, Object> result = new HashMap<String, Object>();
        result.put("outboundId", outboundOrder.getOutboundId());
        result.put("outboundNo", outboundNo);
        return result;
    }

    @Override
    public PageResult getOutboundOrderList(Integer page, Integer pageSize, String outboundNo) {
        List<OutboundOrder> list = baseMapper.selectList(null);

        List<Map<String, Object>> result = new ArrayList<Map<String, Object>>();
        for (OutboundOrder order : list) {
            Map<String, Object> map = new HashMap<String, Object>();
            map.put("outboundId", order.getOutboundId());
            map.put("outboundNo", order.getOutboundNo());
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
    public Map<String, Object> getOutboundOrderDetail(Integer outboundId) {
        OutboundOrder outboundOrder = baseMapper.selectById(outboundId);
        LambdaQueryWrapper<OutboundOrderItem> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(OutboundOrderItem::getOutboundId, outboundId);
        List<OutboundOrderItem> items = outboundOrderItemMapper.selectList(wrapper);

        int totalQuantity = 0;
        for (OutboundOrderItem item : items) {
            totalQuantity += item.getQuantity();
        }

        Map<String, Object> result = new HashMap<String, Object>();
        result.put("outboundId", outboundOrder.getOutboundId());
        result.put("outboundNo", outboundOrder.getOutboundNo());
        result.put("outboundType", outboundOrder.getOutboundType());
        result.put("totalAmount", outboundOrder.getTotalAmount());
        result.put("totalQuantity", totalQuantity);
        result.put("remark", outboundOrder.getRemark());
        result.put("outboundTime", outboundOrder.getOutboundTime());
        result.put("createTime", outboundOrder.getCreateTime());

        if (outboundOrder.getCreateUserId() != null) {
            User user = userMapper.selectById(outboundOrder.getCreateUserId());
            if (user != null) {
                result.put("operator", user.getRealName());
            }
        }

        List<Map<String, Object>> itemList = new ArrayList<>();
        for (OutboundOrderItem item : items) {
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