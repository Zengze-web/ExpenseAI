package com.intelligentaudi.project.system.dto;

import lombok.Data;

/**
 * 登录响应DTO
 */
@Data
public class LoginResponse {
    
    /**
     * 用户ID
     */
    private Long userId;
    
    /**
     * 用户名
     */
    private String username;
    
    /**
     * 姓名
     */
    private String name;
    
    /**
     * 部门名称
     */
    private String departmentName;
    
    /**
     * 职位
     */
    private String position;
    
    /**
     * 角色
     */
    private String role;
    
    /**
     * token
     */
    private String token;
    
    /**
     * 过期时间
     */
    private Long expireTime;
    
}
