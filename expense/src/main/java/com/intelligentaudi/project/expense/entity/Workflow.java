package com.intelligentaudi.project.expense.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 审批流程实体类
 */
@Data
@TableName("workflow")
public class Workflow implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    /**
     * 流程 ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /**
     * 流程名称
     */
    @TableField("workflow_name")
    private String name;
    
    /**
     * 流程类型（报销审批、请假审批等）
     */
    @TableField("workflow_type")
    private String type;
    
    /**
     * 流程配置（JSON 格式）
     */
    private String config;
    
    /**
     * 状态（0:禁用 1:启用）
     */
    private Integer status;
    
    /**
     * 描述
     */
    private String description;
    
    /**
     * 创建时间
     */
    private LocalDateTime createTime;
    
    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
    
}
