package com.supermarket.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.supermarket.entity.Permission;

import java.util.List;

public interface PermissionService extends IService<Permission> {
    List<Permission> getPermissionList();
    List<Permission> getPermissionsByRoleId(Integer roleId);
    boolean assignPermissions(Integer roleId, List<Integer> permissionIds);
}