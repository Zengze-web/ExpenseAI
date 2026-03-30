package com.intelligentaudi.project.system.dto;

import lombok.Data;

/**
 * 用户更新
 */
@Data
public class UserUpdateRequest {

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
