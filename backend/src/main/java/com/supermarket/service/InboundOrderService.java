package com.supermarket.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.supermarket.controller.InboundController;
import com.supermarket.entity.InboundOrder;
import com.supermarket.util.PageResult;
import java.util.Map;

public interface InboundOrderService extends IService<InboundOrder> {
    Map<String, Object> createInboundOrder(InboundController.InboundOrderRequest request);
    PageResult getInboundOrderList(Integer page, Integer pageSize, String inboundNo);
    Map<String, Object> getInboundOrderDetail(Integer inboundId);
}