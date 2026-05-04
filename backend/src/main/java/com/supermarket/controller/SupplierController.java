package com.supermarket.controller;

import com.supermarket.entity.Supplier;
import com.supermarket.service.SupplierService;
import com.supermarket.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/supplier")
public class SupplierController {

    @Autowired
    private SupplierService supplierService;

    @GetMapping("/list")
    public Result<?> getSupplierList() {
        List<Supplier> list = supplierService.list();
        return Result.success(list);
    }

    @GetMapping("/{id}")
    public Result<?> getSupplierById(@PathVariable Integer id) {
        Supplier supplier = supplierService.getById(id);
        return Result.success(supplier);
    }

    @PostMapping
    public Result<?> addSupplier(@RequestBody Supplier supplier) {
        boolean result = supplierService.addSupplier(supplier);
        return Result.success(result);
    }

    @PutMapping
    public Result<?> updateSupplier(@RequestBody Supplier supplier) {
        boolean result = supplierService.updateSupplier(supplier);
        return Result.success(result);
    }

    @DeleteMapping("/{id}")
    public Result<?> deleteSupplier(@PathVariable Integer id) {
        boolean result = supplierService.deleteSupplier(id);
        return Result.success(result);
    }
}