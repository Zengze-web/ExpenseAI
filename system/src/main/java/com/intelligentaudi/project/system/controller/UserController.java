package com.intelligentaudi.project.system.controller;

import com.intelligentaudi.project.common.constant.MessageConstant;
import com.intelligentaudi.project.system.dto.LoginRequest;
import com.intelligentaudi.project.system.dto.LoginResponse;
import com.intelligentaudi.project.system.dto.RegisterRequest;
import com.intelligentaudi.project.common.dto.ResponseResult;
import com.intelligentaudi.project.system.dto.UserUpdateRequest;
import com.intelligentaudi.project.system.entity.User;
import com.intelligentaudi.project.system.service.UserService;
import com.intelligentaudi.project.common.utils.SecurityUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 用户入口控制器。
 *
 * <p>负责登录、注册、个人信息查看与维护，以及管理员侧的用户管理操作。</p>
 */
@RestController
@RequestMapping("/user")
public class UserController {

    @Autowired
    private UserService userService;

    /**
     * 用户登录。
     *
     * @param request 登录参数
     * @return 登录结果和令牌信息
     */
    @PostMapping("/login")
    public ResponseResult<LoginResponse> login(@RequestBody LoginRequest request) {
        LoginResponse response = userService.login(request);
        return ResponseResult.success(response);
    }

    /**
     * 用户注册。
     *
     * @param request 注册参数
     * @return 注册结果
     */
    @PostMapping("/register")
    public ResponseResult<String> register(@RequestBody RegisterRequest request) {
        userService.register(request);
        return ResponseResult.success(MessageConstant.USER_CREATE_SUCCESS);
    }

    /**
     * 更新用户信息。
     *
     * @param updateRequest 用户更新参数
     * @param id 用户ID
     * @return 更新结果
     */
    @PutMapping("/{id}")
    public ResponseResult<String> updateUser(@RequestBody UserUpdateRequest updateRequest, @PathVariable Long id) {
        Long currentUserId = SecurityUtils.getCurrentUserId();
        boolean isAdmin = SecurityUtils.isAdmin();
        if (!isAdmin && !id.equals(currentUserId)) {
            throw new RuntimeException(MessageConstant.NO_PERMISSION_MODIFY_OTHER_USER);
        }
        userService.updateUser(id, updateRequest);
        return ResponseResult.success(MessageConstant.USER_UPDATE_SUCCESS);
    }

    /**
     * 根据ID查询用户信息。
     *
     * @param id 用户ID
     * @return 用户信息
     */
    @GetMapping("/{id}")
    public ResponseResult<User> getUserById(@PathVariable Long id) {
        Long currentUserId = SecurityUtils.getCurrentUserId();
        boolean isAdmin = SecurityUtils.isAdmin();
        if (!isAdmin && !id.equals(currentUserId)) {
            throw new RuntimeException(MessageConstant.NO_PERMISSION_VIEW_OTHER_USER);
        }
        User user = userService.getUserById(id);
        return ResponseResult.success(user);
    }

    /**
     * 查询当前登录用户信息。
     *
     * @return 当前用户信息
     */
    @GetMapping("/me")
    public ResponseResult<User> getCurrentUser() {
        Long currentUserId = SecurityUtils.getCurrentUserId();
        User user = userService.getUserById(currentUserId);
        return ResponseResult.success(user);
    }

    /**
     * 删除用户。
     *
     * @param id 用户ID
     * @return 删除结果
     */
    @DeleteMapping("/{id}")
    public ResponseResult<Void> delete(@PathVariable Long id) {
        if (!SecurityUtils.isAdmin()) {
            throw new RuntimeException(MessageConstant.ONLY_ADMIN_CAN_DELETE_USER);
        }
        userService.deleteUser(id);
        return ResponseResult.success();
    }

    /**
     * 修改用户状态。
     *
     * @param id 用户ID
     * @param status 用户状态
     * @return 修改结果
     */
    @PutMapping("/{id}/status")
    public ResponseResult<String> updateUserStatus(@PathVariable Long id, @RequestParam Integer status) {
        if (!SecurityUtils.isAdmin()) {
            throw new RuntimeException(MessageConstant.ONLY_ADMIN_CAN_UPDATE_USER_STATUS);
        }
        userService.updateUserStatus(id, status);
        return ResponseResult.success(MessageConstant.USER_STATUS_UPDATE_SUCCESS);
    }

    /**
     * 用户退出登录。
     *
     * @return 退出结果
     */
    @PostMapping("/logout")
    public ResponseResult<Void> logout() {
        userService.logout();
        return ResponseResult.success();
    }
}
