package com.supermarket.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.supermarket.entity.Role;
import com.supermarket.entity.Permission;

import java.util.List;

public interface RoleService extends IService<Role> {
    List<Role> getRoleList();
    boolean addRole(Role role);
    boolean updateRole(Role role);
    boolean deleteRole(Integer roleId);
    List<Permission> getPermissionsByRoleId(Integer roleId);
    boolean assignPermissions(Integer roleId, List<Integer> permissionIds);
}