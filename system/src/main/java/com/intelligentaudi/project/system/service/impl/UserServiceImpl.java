package com.intelligentaudi.project.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.intelligentaudi.project.common.constant.MessageConstant;
import com.intelligentaudi.project.system.dto.LoginRequest;
import com.intelligentaudi.project.system.dto.LoginResponse;
import com.intelligentaudi.project.system.dto.RegisterRequest;
import com.intelligentaudi.project.system.dto.UserUpdateRequest;
import com.intelligentaudi.project.system.entity.User;
import com.intelligentaudi.project.common.exception.LoginException;
import com.intelligentaudi.project.system.mapper.UserMapper;
import com.intelligentaudi.project.system.service.UserService;
import com.intelligentaudi.project.common.utils.JwtUtils;
import com.intelligentaudi.project.common.utils.PasswordUtils;
import com.intelligentaudi.project.common.utils.SecurityUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserServiceImpl implements UserService {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private PasswordUtils passwordUtils;

    @Autowired
    private JwtUtils jwtUtils;

    @Override
    public LoginResponse login(LoginRequest request) {
        if (StringUtils.isBlank(request.getUsername())) {
            throw new LoginException(MessageConstant.USERNAME_NOT_NULL);
        }
        if (StringUtils.isBlank(request.getPassword())) {
            throw new LoginException(MessageConstant.PASSWORD_NOT_NULL);
        }

        User user = getUserByUsernameWithRole(request.getUsername());
        if (user == null) {
            throw new RuntimeException(MessageConstant.USERNAME_NOT_FOUND);
        }

        boolean passwordMatches;
        if (user.getPassword() != null && (user.getPassword().startsWith("$2a$") || user.getPassword().startsWith("$2b$"))) {
            passwordMatches = passwordUtils.matches(request.getPassword(), user.getPassword());
        } else {
            passwordMatches = request.getPassword().equals(user.getPassword());
        }

        if (!passwordMatches) {
            throw new RuntimeException(MessageConstant.PASSWORD_ERROR);
        }

        String normalizedRole = SecurityUtils.normalizeRole(user.getRole());
        String token = jwtUtils.generateToken(user.getId(), user.getUsername(), normalizedRole);
        LoginResponse response = new LoginResponse();
        response.setUserId(user.getId());
        response.setUsername(user.getUsername());
        response.setName(user.getName());
        response.setPosition(user.getPosition());
        response.setRole(normalizedRole);
        response.setToken(token);
        response.setExpireTime(System.currentTimeMillis() + 24 * 60 * 60 * 1000);
        return response;
    }

    @Override
    @Transactional
    public void register(RegisterRequest request) {
        if (StringUtils.isBlank(request.getUsername())) {
            throw new RuntimeException(MessageConstant.USERNAME_NOT_NULL);
        }
        if (StringUtils.isBlank(request.getPassword())) {
            throw new RuntimeException(MessageConstant.PASSWORD_NOT_NULL);
        }

        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("username", request.getUsername());
        User exists = userMapper.selectOne(queryWrapper);
        if (exists != null) {
            throw new RuntimeException(MessageConstant.USER_ALREADY_EXISTS);
        }

        User user = new User();
        user.setUsername(request.getUsername());
        user.setPassword(passwordUtils.encryptPassword(request.getPassword()));
        user.setName(request.getName());
        user.setDepartmentId(request.getDepartmentId());
        user.setPosition(request.getPosition());
        user.setPhone(request.getPhone());
        user.setEmail(request.getEmail());
        user.setRole("user");
        user.setStatus(1);
        userMapper.insert(user);
    }

    @Override
    public void updateUser(Long userId, UserUpdateRequest request) {
        User user = getUserById(userId);
        if (user == null) {
            throw new RuntimeException(MessageConstant.USER_NOT_FOUND);
        }

        if (request.getName() != null) {
            user.setName(request.getName());
        }
        if (request.getPhone() != null) {
            user.setPhone(request.getPhone());
        }
        if (request.getEmail() != null) {
            user.setEmail(request.getEmail());
        }
        if (request.getDepartmentId() != null) {
            user.setDepartmentId(request.getDepartmentId());
        }
        if (request.getPosition() != null) {
            user.setPosition(request.getPosition());
        }

        userMapper.updateById(user);
    }

    @Override
    public User getUserByUsername(String username) {
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("username", username);
        return userMapper.selectOne(queryWrapper);
    }

    @Override
    public User getUserByUsernameWithRole(String username) {
        return userMapper.getUserByUsernameWithRole(username);
    }

    @Override
    public User getUserById(Long userId) {
        return userMapper.selectById(userId);
    }

    @Override
    public void deleteUser(Long userId) {
        User user = getUserById(userId);
        if (user == null) {
            throw new LoginException(MessageConstant.USER_NOT_FOUND);
        }
        userMapper.deleteById(userId);
    }

    @Override
    public void updateUserStatus(Long userId, Integer status) {
        User user = getUserById(userId);
        if (user == null) {
            throw new LoginException(MessageConstant.USER_NOT_FOUND);
        }
        user.setStatus(status);
        userMapper.updateById(user);
    }

    @Override
    public void logout() {
        // 当前项目使用 JWT 无状态登录。
        // 退出登录时由前端删除本地令牌即可。
    }
}
