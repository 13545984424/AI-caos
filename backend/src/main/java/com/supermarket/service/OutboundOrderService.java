package com.supermarket.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.supermarket.controller.OutboundController;
import com.supermarket.entity.OutboundOrder;
import com.supermarket.util.PageResult;
import java.util.Map;

public interface OutboundOrderService extends IService<OutboundOrder> {
    Map<String, Object> createOutboundOrder(OutboundController.OutboundOrderRequest request);
    PageResult getOutboundOrderList(Integer page, Integer pageSize, String outboundNo);
    Map<String, Object> getOutboundOrderDetail(Integer outboundId);
}