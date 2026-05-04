package com.supermarket.controller;

import com.supermarket.service.StockService;
import com.supermarket.util.PageResult;
import com.supermarket.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/stock")
public class StockController {

    @Autowired
    private StockService stockService;

    @GetMapping("/list")
    public Result<?> getStockList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String goodsName,
            @RequestParam(required = false) Integer categoryId,
            @RequestParam(required = false) Integer stockStatus) {
        PageResult result = stockService.getStockList(page, pageSize, goodsName, categoryId, stockStatus);
        return Result.success(result);
    }

    @GetMapping("/alert")
    public Result<?> getStockAlertList() {
        PageResult result = stockService.getStockAlertList();
        return Result.success(result);
    }

    @PutMapping("/adjust")
    public Result<?> adjustStock(
            @RequestParam Integer goodsId,
            @RequestParam Integer quantity,
            @RequestParam(required = false) String remark) {
        try {
            boolean result = stockService.adjustStock(goodsId, quantity, remark);
            return Result.success(result);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/turnover")
    public Result<?> getTurnoverAnalysis(
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {
        PageResult result = stockService.getTurnoverAnalysis(startDate, endDate);
        return Result.success(result);
    }
}