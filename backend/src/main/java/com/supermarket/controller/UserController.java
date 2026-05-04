package com.supermarket.controller;

import com.supermarket.entity.User;
import com.supermarket.entity.Role;
import com.supermarket.service.UserService;
import com.supermarket.service.RoleService;
import com.supermarket.util.LoginRequest;
import com.supermarket.util.LoginResponse;
import com.supermarket.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/user")
public class UserController {

    @Autowired
    private UserService userService;

    @Autowired
    private RoleService roleService;

    @PostMapping("/login")
    public Result<?> login(@RequestBody LoginRequest request) {
        try {
            LoginResponse response = userService.login(
                request.getUsername(), 
                request.getPassword(),
                request.getRoleId()
            );
            return Result.success(response);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/roles")
    public Result<?> getRoleList() {
        List<Role> list = roleService.list();
        return Result.success(list);
    }

    @GetMapping("/list")
    public Result<?> getUserList() {
        List<User> list = userService.list();
        return Result.success(list);
    }

    @GetMapping("/{id}")
    public Result<?> getUserById(@PathVariable Integer id) {
        User user = userService.getById(id);
        return Result.success(user);
    }

    @PostMapping
    public Result<?> addUser(@RequestBody User user) {
        try {
            boolean result = userService.register(user);
            return Result.success(result);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PostMapping("/register")
    public Result<?> register(@RequestBody User user) {
        try {
            boolean result = userService.register(user);
            return Result.success(result);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PutMapping
    public Result<?> updateUser(@RequestBody User user) {
        boolean result = userService.updateById(user);
        return Result.success(result);
    }

    @DeleteMapping("/{id}")
    public Result<?> deleteUser(@PathVariable Integer id) {
        boolean result = userService.removeById(id);
        return Result.success(result);
    }

    @PutMapping("/{id}/status")
    public Result<?> updateStatus(@PathVariable Integer id, @RequestParam Integer status) {
        boolean result = userService.updateUserStatus(id, status);
        return Result.success(result);
    }

    @PostMapping("/{id}/reset-password")
    public Result<?> resetPassword(@PathVariable Integer id) {
        String newPassword = userService.resetPassword(id);
        return Result.success("密码已重置为: " + newPassword);
    }
}