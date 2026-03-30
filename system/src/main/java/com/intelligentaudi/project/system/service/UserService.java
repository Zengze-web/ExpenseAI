package com.intelligentaudi.project.system.service;

import com.intelligentaudi.project.system.dto.LoginRequest;
import com.intelligentaudi.project.system.dto.LoginResponse;
import com.intelligentaudi.project.system.dto.RegisterRequest;
import com.intelligentaudi.project.system.dto.UserUpdateRequest;
import com.intelligentaudi.project.system.entity.User;
import org.springframework.stereotype.Service;

/**
 * 用户服务接口
 */
@Service
public interface UserService {
    
    /**
     * 用户登录
     */
    LoginResponse login(LoginRequest request);
    
    /**
     * 用户注册
     */
    void register(RegisterRequest request);

    /**
     * 用户更新
     */
    void updateUser(Long id, UserUpdateRequest request);
    /**
     * 根据用户名获取用户信息
     */
    com.intelligentaudi.project.system.entity.User getUserByUsername(String username);
    
    /**
     * 根据用户名获取用户及其角色信息
     */
    com.intelligentaudi.project.system.entity.User getUserByUsernameWithRole(String username);

    User getUserById(Long userId);

    /**
     * 删除用户
     * @param id
     */
    void deleteUser(Long id);
    
    /**
     * 更新用户状态
     * @param id
     * @param status
     */
    void updateUserStatus(Long id, Integer status);

    /**
     * 用户注销
     */
    void logout();
}

