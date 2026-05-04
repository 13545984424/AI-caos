package com.supermarket.controller;

import com.supermarket.entity.Role;
import com.supermarket.entity.Permission;
import com.supermarket.service.RoleService;
import com.supermarket.service.PermissionService;
import com.supermarket.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/role")
public class RoleController {

    @Autowired
    private RoleService roleService;

    @Autowired
    private PermissionService permissionService;

    @GetMapping("/list")
    public Result<?> getRoleList() {
        List<Role> list = roleService.getRoleList();
        return Result.success(list);
    }

    @GetMapping("/{id}")
    public Result<?> getRoleById(@PathVariable Integer id) {
        Role role = roleService.getById(id);
        return Result.success(role);
    }

    @GetMapping("/{id}/permissions")
    public Result<?> getRolePermissions(@PathVariable Integer id) {
        List<Permission> permissions = roleService.getPermissionsByRoleId(id);
        return Result.success(permissions);
    }

    @PostMapping
    public Result<?> addRole(@RequestBody Role role) {
        boolean result = roleService.addRole(role);
        return Result.success(result);
    }

    @PutMapping
    public Result<?> updateRole(@RequestBody Role role) {
        boolean result = roleService.updateRole(role);
        return Result.success(result);
    }

    @DeleteMapping("/{id}")
    public Result<?> deleteRole(@PathVariable Integer id) {
        boolean result = roleService.deleteRole(id);
        return Result.success(result);
    }

    @GetMapping("/permissions")
    public Result<?> getAllPermissions() {
        List<Permission> permissions = permissionService.getPermissionList();
        return Result.success(permissions);
    }

    @PostMapping("/{id}/permissions")
    public Result<?> assignPermissions(@PathVariable Integer id, @RequestBody Map<String, List<Integer>> request) {
        List<Integer> permissionIds = request.get("permissionIds");
        boolean result = roleService.assignPermissions(id, permissionIds);
        return Result.success(result);
    }
}