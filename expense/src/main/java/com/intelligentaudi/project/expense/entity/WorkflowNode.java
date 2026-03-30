package com.intelligentaudi.project.expense.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 审批节点实体类
 */
@Data
@TableName("workflow_node")
public class WorkflowNode implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    /**
     * 节点ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /**
     * 工作流ID
     */
    private Long workflowId;
    
    /**
     * 节点名称
     */
    private String nodeName;
    
    /**
     * 节点类型（审批、抄送等）
     */
    private String nodeType;
    
    /**
     * 审批人类型（部门负责人、指定人等）
     */
    private String approverType;
    
    /**
     * 指定审批人ID
     */
    private Long approverId;
    
    /**
     * 节点顺序
     */
    private Integer nodeOrder;
    
    /**
     * 创建时间
     */
    private LocalDateTime createTime;
    
    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
    
}