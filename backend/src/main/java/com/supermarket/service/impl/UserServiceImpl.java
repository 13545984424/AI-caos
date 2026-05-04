package com.supermarket.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.supermarket.entity.User;
import com.supermarket.entity.Role;
import com.supermarket.entity.Permission;
import com.supermarket.entity.RolePermission;
import com.supermarket.mapper.UserMapper;
import com.supermarket.mapper.RoleMapper;
import com.supermarket.mapper.RolePermissionMapper;
import com.supermarket.mapper.PermissionMapper;
import com.supermarket.service.UserService;
import com.supermarket.util.LoginResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private RoleMapper roleMapper;

    @Autowired
    private RolePermissionMapper rolePermissionMapper;

    @Autowired
    private PermissionMapper permissionMapper;

    @Override
    public LoginResponse login(String username, String password) {
        return login(username, password, null);
    }

    @Override
    public LoginResponse login(String username, String password, Integer roleId) {
        User user = getUserByUsername(username);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        if (user.getStatus() == 0) {
            throw new RuntimeException("用户已被禁用");
        }
        if (!passwordEncoder.matches(password, user.getPassword())) {
            throw new RuntimeException("密码错误");
        }
        if (roleId != null && !roleId.equals(user.getRoleId())) {
            Role role = roleMapper.selectById(roleId);
            String roleName = role != null ? role.getRoleName() : "未知角色";
            throw new RuntimeException("该用户不属于" + roleName + "角色，无法登录");
        }

        LoginResponse response = new LoginResponse();
        response.setToken("jwt-token-placeholder");

        LoginResponse.UserInfo userInfo = new LoginResponse.UserInfo();
        userInfo.setUserId(user.getUserId());
        userInfo.setUsername(user.getUsername());
        userInfo.setRealName(user.getRealName());

        if (user.getRoleId() != null) {
            Role role = roleMapper.selectById(user.getRoleId());
            if (role != null) {
                userInfo.setRoleName(role.getRoleName());
                userInfo.setRoleId(role.getRoleId());
            }

            LambdaQueryWrapper<RolePermission> rpWrapper = new LambdaQueryWrapper<>();
            rpWrapper.eq(RolePermission::getRoleId, user.getRoleId());
            List<RolePermission> rolePermissions = rolePermissionMapper.selectList(rpWrapper);

            List<String> permissionKeys = new ArrayList<>();
            for (RolePermission rp : rolePermissions) {
                Permission permission = permissionMapper.selectById(rp.getPermissionId());
                if (permission != null && permission.getPermissionKey() != null) {
                    permissionKeys.add(permission.getPermissionKey());
                }
            }
            response.setPermissions(permissionKeys);
        }
        response.setUserInfo(userInfo);
        return response;
    }

    @Override
    public User getUserByUsername(String username) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getUsername, username);
        return baseMapper.selectOne(wrapper);
    }

    @Override
    public boolean updateUserStatus(Integer userId, Integer status) {
        User user = baseMapper.selectById(userId);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        user.setStatus(status);
        return baseMapper.updateById(user) > 0;
    }

    @Override
    public String resetPassword(Integer userId) {
        User user = baseMapper.selectById(userId);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        String newPassword = "123456";
        user.setPassword(passwordEncoder.encode(newPassword));
        baseMapper.updateById(user);
        return newPassword;
    }

    @Override
    public boolean register(User user) {
        User existingUser = getUserByUsername(user.getUsername());
        if (existingUser != null) {
            throw new RuntimeException("用户名已存在");
        }
        String encryptedPassword = passwordEncoder.encode(user.getPassword());
        user.setPassword(encryptedPassword);
        if (user.getStatus() == null) {
            user.setStatus(1);
        }
        if (user.getRoleId() == null) {
            user.setRoleId(3);
        }
        return baseMapper.insert(user) > 0;
    }
}