package com.supermarket.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.supermarket.entity.Goods;
import com.supermarket.entity.StockLog;
import com.supermarket.mapper.StockLogMapper;
import com.supermarket.mapper.GoodsMapper;
import com.supermarket.service.StockService;
import com.supermarket.util.PageResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.ArrayList;
import java.util.HashMap;
import java.time.LocalDateTime;

@Service
public class StockServiceImpl extends ServiceImpl<StockLogMapper, StockLog> implements StockService {

    @Autowired
    private GoodsMapper goodsMapper;

    @Override
    public PageResult getStockList(Integer page, Integer pageSize, String goodsName, Integer categoryId, Integer stockStatus) {
        LambdaQueryWrapper<Goods> wrapper = new LambdaQueryWrapper<>();
        if (goodsName != null && !goodsName.isEmpty()) {
            wrapper.like(Goods::getGoodsName, goodsName)
                   .or()
                   .like(Goods::getBarcode, goodsName);
        }
        if (categoryId != null) {
            wrapper.eq(Goods::getCategoryId, categoryId);
        }
        if (stockStatus != null) {
            if (stockStatus == 0) {
                wrapper.apply("stock <= min_stock");
            } else if (stockStatus == 1) {
                wrapper.apply("stock > min_stock");
            }
        }

        Long total = goodsMapper.selectCount(wrapper);
        wrapper.orderByDesc(Goods::getGoodsId);
        wrapper.last("LIMIT " + (page - 1) * pageSize + ", " + pageSize);
        List<Goods> list = goodsMapper.selectList(wrapper);

        List<Map<String, Object>> result = new ArrayList<Map<String, Object>>();
        for (Goods goods : list) {
            Map<String, Object> map = new HashMap<String, Object>();
            map.put("goodsId", goods.getGoodsId());
            map.put("goodsName", goods.getGoodsName());
            map.put("barcode", goods.getBarcode());
            map.put("price", goods.getPrice());
            map.put("stock", goods.getStock());
            map.put("minStock", goods.getMinStock());
            map.put("costPrice", goods.getCostPrice());
            map.put("stockStatus", goods.getStock() > goods.getMinStock() ? 1 : 0);
            map.put("lastUpdateTime", goods.getUpdateTime());
            result.add(map);
        }
        PageResult pageResult = new PageResult();
        pageResult.setTotal(total);
        pageResult.setRecords(result);
        return pageResult;
    }

    @Override
    public PageResult getStockAlertList() {
        LambdaQueryWrapper<Goods> wrapper = new LambdaQueryWrapper<>();
        wrapper.apply("stock <= min_stock");
        List<Goods> list = goodsMapper.selectList(wrapper);

        List<Map<String, Object>> result = new ArrayList<Map<String, Object>>();
        for (Goods goods : list) {
            Map<String, Object> map = new HashMap<String, Object>();
            map.put("goodsId", goods.getGoodsId());
            map.put("goodsName", goods.getGoodsName());
            map.put("barcode", goods.getBarcode());
            map.put("stock", goods.getStock());
            map.put("minStock", goods.getMinStock());
            result.add(map);
        }
        PageResult pageResult = new PageResult();
        pageResult.setTotal((long) list.size());
        pageResult.setRecords(result);
        return pageResult;
    }

    @Override
    public boolean adjustStock(Integer goodsId, Integer quantity, String remark) {
        Goods goods = goodsMapper.selectById(goodsId);
        if (goods == null) {
            throw new RuntimeException("商品不存在");
        }

        StockLog stockLog = new StockLog();
        stockLog.setGoodsId(goodsId);
        stockLog.setChangeType(4);
        stockLog.setChangeQuantity(quantity);
        stockLog.setStockBefore(goods.getStock());
        stockLog.setStockAfter(goods.getStock() + quantity);
        stockLog.setRemark(remark);
        stockLog.setCreateTime(LocalDateTime.now());
        baseMapper.insert(stockLog);

        goods.setStock(goods.getStock() + quantity);
        return goodsMapper.updateById(goods) > 0;
    }

    @Override
    public PageResult getTurnoverAnalysis(String startDate, String endDate) {
        Map<String, Object> analysis = new HashMap<String, Object>();
        analysis.put("avgTurnoverRate", 8.5);
        analysis.put("totalInventoryValue", 125000.00);
        analysis.put("totalSalesAmount", 125000.00);
        analysis.put("avgInventoryDays", 15);

        List<Map<String, Object>> list = new ArrayList<Map<String, Object>>();
        list.add(analysis);
        PageResult pageResult = new PageResult();
        pageResult.setTotal(1L);
        pageResult.setRecords(list);
        return pageResult;
    }
}