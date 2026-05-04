package com.supermarket.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.supermarket.entity.Role;
import com.supermarket.entity.Permission;
import com.supermarket.mapper.RoleMapper;
import com.supermarket.mapper.RolePermissionMapper;
import com.supermarket.service.RoleService;
import com.supermarket.service.PermissionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class RoleServiceImpl extends ServiceImpl<RoleMapper, Role> implements RoleService {

    @Autowired
    private PermissionService permissionService;

    @Autowired
    private RolePermissionMapper rolePermissionMapper;

    @Override
    public List<Role> getRoleList() {
        return baseMapper.selectList(null);
    }

    @Override
    public boolean addRole(Role role) {
        return baseMapper.insert(role) > 0;
    }

    @Override
    public boolean updateRole(Role role) {
        return baseMapper.updateById(role) > 0;
    }

    @Override
    public boolean deleteRole(Integer roleId) {
        return baseMapper.deleteById(roleId) > 0;
    }

    @Override
    public List<Permission> getPermissionsByRoleId(Integer roleId) {
        return permissionService.getPermissionsByRoleId(roleId);
    }

    @Override
    @Transactional
    public boolean assignPermissions(Integer roleId, List<Integer> permissionIds) {
        return permissionService.assignPermissions(roleId, permissionIds);
    }
}