package com.supermarket.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.supermarket.entity.Role;
import com.supermarket.entity.User;
import com.supermarket.mapper.RoleMapper;
import com.supermarket.mapper.UserMapper;
import com.supermarket.util.PageResult;
import com.supermarket.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/system")
public class SystemController {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private RoleMapper roleMapper;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @GetMapping("/user/list")
    public Result<?> getUserList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String username,
            @RequestParam(required = false) String realName,
            @RequestParam(required = false) Integer roleId,
            @RequestParam(required = false) Integer status) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        if (username != null && !username.isEmpty()) {
            wrapper.like(User::getUsername, username);
        }
        if (realName != null && !realName.isEmpty()) {
            wrapper.like(User::getRealName, realName);
        }
        if (roleId != null) {
            wrapper.eq(User::getRoleId, roleId);
        }
        if (status != null) {
            wrapper.eq(User::getStatus, status);
        }
        wrapper.orderByDesc(User::getCreateTime);

        Page<User> pageResult = new Page<>(page, pageSize);
        Page<User> result = userMapper.selectPage(pageResult, wrapper);

        List<Map<String, Object>> records = new ArrayList<>();
        for (User user : result.getRecords()) {
            Map<String, Object> map = new HashMap<>();
            map.put("userId", user.getUserId());
            map.put("username", user.getUsername());
            map.put("realName", user.getRealName());
            map.put("roleId", user.getRoleId());
            map.put("status", user.getStatus());
            map.put("createTime", user.getCreateTime());
            map.put("updateTime", user.getUpdateTime());
            if (user.getRoleId() != null) {
                Role role = roleMapper.selectById(user.getRoleId());
                if (role != null) {
                    map.put("roleName", role.getRoleName());
                }
            }
            records.add(map);
        }

        PageResult pageResult2 = new PageResult();
        pageResult2.setTotal(result.getTotal());
        pageResult2.setRecords(records);
        return Result.success(pageResult2);
    }

    @PostMapping("/user")
    public Result<?> addUser(@RequestBody User user) {
        try {
            User existing = userMapper.selectByUsername(user.getUsername());
            if (existing != null) {
                return Result.error("用户名已存在");
            }
            user.setPassword(passwordEncoder.encode(user.getPassword()));
            user.setStatus(1);
            userMapper.insert(user);
            return Result.success(user);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PutMapping("/user")
    public Result<?> updateUser(@RequestBody User user) {
        try {
            User existing = userMapper.selectById(user.getUserId());
            if (existing == null) {
                return Result.error("用户不存在");
            }
            existing.setRealName(user.getRealName());
            existing.setRoleId(user.getRoleId());
            existing.setStatus(user.getStatus());
            if (user.getPassword() != null && !user.getPassword().isEmpty()) {
                existing.setPassword(passwordEncoder.encode(user.getPassword()));
            }
            userMapper.updateById(existing);
            return Result.success(existing);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @DeleteMapping("/user/{id}")
    public Result<?> deleteUser(@PathVariable Integer id) {
        try {
            userMapper.deleteById(id);
            return Result.success(true);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PostMapping("/user/{id}/reset-password")
    public Result<?> resetPassword(@PathVariable Integer id) {
        try {
            User user = userMapper.selectById(id);
            if (user == null) {
                return Result.error("用户不存在");
            }
            user.setPassword(passwordEncoder.encode("123456"));
            userMapper.updateById(user);
            return Result.success("密码已重置为: 123456");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/role/list")
    public Result<?> getRoleList(@RequestParam(required = false) String roleName) {
        LambdaQueryWrapper<Role> wrapper = new LambdaQueryWrapper<>();
        if (roleName != null && !roleName.isEmpty()) {
            wrapper.like(Role::getRoleName, roleName);
        }
        List<Role> list = roleMapper.selectList(wrapper);

        List<Map<String, Object>> records = new ArrayList<>();
        for (Role role : list) {
            Map<String, Object> map = new HashMap<>();
            map.put("roleId", role.getRoleId());
            map.put("roleName", role.getRoleName());
            map.put("description", role.getDescription());
            map.put("createTime", role.getCreateTime());
            records.add(map);
        }

        PageResult pageResult = new PageResult();
        pageResult.setTotal((long) records.size());
        pageResult.setRecords(records);
        return Result.success(pageResult);
    }

    @PostMapping("/role")
    public Result<?> addRole(@RequestBody Role role) {
        try {
            roleMapper.insert(role);
            return Result.success(role);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PutMapping("/role")
    public Result<?> updateRole(@RequestBody Role role) {
        try {
            roleMapper.updateById(role);
            return Result.success(role);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @DeleteMapping("/role/{id}")
    public Result<?> deleteRole(@PathVariable Integer id) {
        try {
            roleMapper.deleteById(id);
            return Result.success(true);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}
