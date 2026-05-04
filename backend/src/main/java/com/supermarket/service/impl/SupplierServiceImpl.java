package com.supermarket.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.supermarket.entity.Supplier;
import com.supermarket.mapper.SupplierMapper;
import com.supermarket.service.SupplierService;
import org.springframework.stereotype.Service;

@Service
public class SupplierServiceImpl extends ServiceImpl<SupplierMapper, Supplier> implements SupplierService {

    @Override
    public boolean addSupplier(Supplier supplier) {
        if (supplier.getStatus() == null) {
            supplier.setStatus(1);
        }
        return baseMapper.insert(supplier) > 0;
    }

    @Override
    public boolean updateSupplier(Supplier supplier) {
        return baseMapper.updateById(supplier) > 0;
    }

    @Override
    public boolean deleteSupplier(Integer supplierId) {
        return baseMapper.deleteById(supplierId) > 0;
    }
}