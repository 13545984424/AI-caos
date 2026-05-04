package com.supermarket.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.supermarket.entity.Category;
import com.supermarket.entity.Goods;
import com.supermarket.mapper.CategoryMapper;
import com.supermarket.service.CategoryService;
import com.supermarket.service.GoodsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class CategoryServiceImpl extends ServiceImpl<CategoryMapper, Category> implements CategoryService {

    @Autowired
    private GoodsService goodsService;

    @Override
    public boolean addCategory(Category category) {
        if (category.getParentId() == null) {
            category.setParentId(0);
        }
        if (category.getLevel() == null) {
            category.setLevel(1);
        }
        return baseMapper.insert(category) > 0;
    }

    @Override
    public boolean updateCategory(Category category) {
        return baseMapper.updateById(category) > 0;
    }

    @Override
    public boolean deleteCategory(Integer categoryId) {
        // 检查是否有商品使用了该分类
        LambdaQueryWrapper<Goods> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Goods::getCategoryId, categoryId);
        long count = goodsService.count(queryWrapper);
        if (count > 0) {
            throw new RuntimeException("该分类下存在商品，无法删除");
        }
        // 检查是否有子分类
        LambdaQueryWrapper<Category> categoryQueryWrapper = new LambdaQueryWrapper<>();
        categoryQueryWrapper.eq(Category::getParentId, categoryId);
        long childCount = this.count(categoryQueryWrapper);
        if (childCount > 0) {
            throw new RuntimeException("该分类下存在子分类，无法删除");
        }
        return baseMapper.deleteById(categoryId) > 0;
    }
}