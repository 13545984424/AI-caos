package com.supermarket.controller;

import com.supermarket.entity.Category;
import com.supermarket.service.CategoryService;
import com.supermarket.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/goods/category")
public class CategoryController {

    @Autowired
    private CategoryService categoryService;

    @GetMapping("/list")
    public Result<?> getCategoryList() {
        List<Category> list = categoryService.list();
        return Result.success(list);
    }

    @GetMapping("/{id}")
    public Result<?> getCategoryById(@PathVariable Integer id) {
        Category category = categoryService.getById(id);
        return Result.success(category);
    }

    @PostMapping
    public Result<?> addCategory(@RequestBody Category category) {
        boolean result = categoryService.addCategory(category);
        return Result.success(result);
    }

    @PutMapping
    public Result<?> updateCategory(@RequestBody Category category) {
        boolean result = categoryService.updateCategory(category);
        return Result.success(result);
    }

    @DeleteMapping("/{id}")
    public Result<?> deleteCategory(@PathVariable Integer id) {
        boolean result = categoryService.deleteCategory(id);
        return Result.success(result);
    }
}