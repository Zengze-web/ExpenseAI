package com.intelligentaudi.project.system.dto;

import lombok.Data;

/**
 * 注册请求DTO
 */
@Data
public class RegisterRequest {
    
    /**
     * 用户名
     */
    private String username;
    
    /**
     * 密码
     */
    private String password;
    
    /**
     * 姓名
     */
    private String name;
    
    /**
     * 部门ID
     */
    private Long departmentId;
    
    /**
     * 职位
     */
    private String position;
    
    /**
     * 手机号
     */
    private String phone;
    
    /**
     * 邮箱
     */
    private String email;
    
}
// 说明：异常处理已经下沉到全局异常处理器，这里不再重复在控制器层做样板处理。
