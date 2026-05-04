package com.supermarket.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.supermarket.entity.Category;

public interface CategoryService extends IService<Category> {
    boolean addCategory(Category category);
    boolean updateCategory(Category category);
    boolean deleteCategory(Integer categoryId);
}