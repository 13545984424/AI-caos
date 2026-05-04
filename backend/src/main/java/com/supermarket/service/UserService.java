package com.supermarket.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.supermarket.entity.User;
import com.supermarket.util.LoginResponse;

public interface UserService extends IService<User> {
    LoginResponse login(String username, String password);
    LoginResponse login(String username, String password, Integer roleId);
    User getUserByUsername(String username);
    boolean updateUserStatus(Integer userId, Integer status);
    String resetPassword(Integer userId);
    boolean register(User user);
}