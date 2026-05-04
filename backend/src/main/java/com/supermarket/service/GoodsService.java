package com.supermarket.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.supermarket.entity.Goods;

public interface GoodsService extends IService<Goods> {
    boolean addGoods(Goods goods);
    boolean updateGoods(Goods goods);
    boolean deleteGoods(Integer goodsId);
    boolean updatePrice(Integer goodsId, java.math.BigDecimal newPrice);
    Goods getGoodsByBarcode(String barcode);
    boolean updateStatus(Integer goodsId, Integer status);
    java.util.List<Goods> searchGoods(String keyword);
    java.util.List<Goods> getCashierGoodsList();
    boolean updateGoodsImageUrl(Integer goodsId, String imageUrl);
}