package com.intelligentaudi.project.system.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 部门实体类
 */
@Data
@TableName("department")
public class Department implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    /**
     * 部门ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /**
     * 部门名称
     */
    private String name;
    
    /**
     * 部门负责人ID
     */
    private Long leaderId;
    
    /**
     * 父部门ID
     */
    private Long parentId;
    
    /**
     * 部门层级
     */
    private Integer level;
    
    /**
     * 部门描述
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
