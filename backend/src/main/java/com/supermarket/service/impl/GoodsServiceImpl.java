package com.supermarket.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.supermarket.entity.Goods;
import com.supermarket.mapper.GoodsMapper;
import com.supermarket.service.GoodsService;
import org.springframework.stereotype.Service;

@Service
public class GoodsServiceImpl extends ServiceImpl<GoodsMapper, Goods> implements GoodsService {

    @Override
    public boolean addGoods(Goods goods) {
        if (goods.getStatus() == null) {
            goods.setStatus(1);
        }
        if (goods.getStock() == null) {
            goods.setStock(0);
        }
        return baseMapper.insert(goods) > 0;
    }

    @Override
    public boolean updateGoods(Goods goods) {
        return baseMapper.updateById(goods) > 0;
    }

    @Override
    public boolean deleteGoods(Integer goodsId) {
        return baseMapper.deleteById(goodsId) > 0;
    }

    @Override
    public boolean updatePrice(Integer goodsId, java.math.BigDecimal newPrice) {
        Goods goods = baseMapper.selectById(goodsId);
        if (goods == null) {
            throw new RuntimeException("商品不存在");
        }
        goods.setPrice(newPrice);
        return baseMapper.updateById(goods) > 0;
    }

    @Override
    public Goods getGoodsByBarcode(String barcode) {
        LambdaQueryWrapper<Goods> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Goods::getBarcode, barcode);
        return baseMapper.selectOne(wrapper);
    }

    @Override
    public boolean updateStatus(Integer goodsId, Integer status) {
        Goods goods = baseMapper.selectById(goodsId);
        if (goods == null) {
            throw new RuntimeException("商品不存在");
        }
        goods.setStatus(status);
        return baseMapper.updateById(goods) > 0;
    }

    @Override
    public java.util.List<Goods> searchGoods(String keyword) {
        LambdaQueryWrapper<Goods> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(Goods::getBarcode, keyword)
               .or()
               .like(Goods::getGoodsName, keyword);
        wrapper.eq(Goods::getStatus, 1);
        wrapper.orderByDesc(Goods::getGoodsId);
        return baseMapper.selectList(wrapper);
    }

    @Override
    public java.util.List<Goods> getCashierGoodsList() {
        LambdaQueryWrapper<Goods> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Goods::getStatus, 1);
        wrapper.gt(Goods::getStock, 0);
        wrapper.orderByDesc(Goods::getGoodsId);
        return baseMapper.selectList(wrapper);
    }

    @Override
    public boolean updateGoodsImageUrl(Integer goodsId, String imageUrl) {
        Goods goods = baseMapper.selectById(goodsId);
        if (goods == null) {
            throw new RuntimeException("商品不存在");
        }
        goods.setImageUrl(imageUrl);
        return baseMapper.updateById(goods) > 0;
    }
}