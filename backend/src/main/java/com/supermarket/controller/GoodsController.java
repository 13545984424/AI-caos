package com.supermarket.controller;

import com.supermarket.entity.Goods;
import com.supermarket.service.GoodsService;
import com.supermarket.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/goods")
public class GoodsController {

    @Autowired
    private GoodsService goodsService;

    @GetMapping("/list")
    public Result<?> getGoodsList() {
        List<Goods> list = goodsService.list();
        return Result.success(list);
    }

    @GetMapping("/{id}")
    public Result<?> getGoodsById(@PathVariable Integer id) {
        Goods goods = goodsService.getById(id);
        return Result.success(goods);
    }

    @GetMapping("/barcode/{barcode}")
    public Result<?> getGoodsByBarcode(@PathVariable String barcode) {
        Goods goods = goodsService.getGoodsByBarcode(barcode);
        return Result.success(goods);
    }

    @GetMapping("/search")
    public Result<?> searchGoods(@RequestParam String keyword) {
        List<Goods> list = goodsService.searchGoods(keyword);
        return Result.success(list);
    }

    @GetMapping("/cashier/list")
    public Result<?> getCashierGoodsList() {
        List<Goods> list = goodsService.getCashierGoodsList();
        return Result.success(list);
    }

    @PostMapping("/upload")
    public Result<?> uploadImage(@RequestParam("file") MultipartFile file, @RequestParam("goodsId") Integer goodsId) {
        if (file.isEmpty()) {
            return Result.error("请选择要上传的图片");
        }
        try {
            String originalFilename = file.getOriginalFilename();
            String extension = originalFilename.substring(originalFilename.lastIndexOf("."));
            String fileName = UUID.randomUUID().toString() + extension;

            String uploadDir = System.getProperty("user.dir") + "/uploads/goods/";
            File dir = new File(uploadDir);
            if (!dir.exists()) {
                dir.mkdirs();
            }

            File destFile = new File(uploadDir + fileName);
            file.transferTo(destFile);

            String imageUrl = "/uploads/goods/" + fileName;
            goodsService.updateGoodsImageUrl(goodsId, imageUrl);

            return Result.success(imageUrl);
        } catch (IOException e) {
            return Result.error("图片上传失败: " + e.getMessage());
        }
    }

    @PostMapping
    public Result<?> addGoods(@RequestBody Goods goods) {
        boolean result = goodsService.addGoods(goods);
        return Result.success(result);
    }

    @PutMapping
    public Result<?> updateGoods(@RequestBody Goods goods) {
        boolean result = goodsService.updateGoods(goods);
        return Result.success(result);
    }

    @DeleteMapping("/{id}")
    public Result<?> deleteGoods(@PathVariable Integer id) {
        boolean result = goodsService.deleteGoods(id);
        return Result.success(result);
    }

    @PutMapping("/{id}/price")
    public Result<?> updatePrice(@PathVariable Integer id, @RequestParam BigDecimal newPrice) {
        boolean result = goodsService.updatePrice(id, newPrice);
        return Result.success(result);
    }

    @PutMapping("/{id}/status")
    public Result<?> updateStatus(@PathVariable Integer id, @RequestBody StatusUpdateRequest request) {
        boolean result = goodsService.updateStatus(id, request.getStatus());
        return Result.success(result);
    }

    private static class StatusUpdateRequest {
        private Integer status;

        public Integer getStatus() {
            return status;
        }

        public void setStatus(Integer status) {
            this.status = status;
        }
    }
}