package com.intelligentaudi.project.expense.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 报销单工作流实例实体类
 */
@Data
@TableName("expense_workflow")
public class ExpenseWorkflow implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    /**
     * 实例ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /**
     * 报销单ID
     */
    private Long expenseId;
    
    /**
     * 工作流ID
     */
    private Long workflowId;
    
    /**
     * 当前节点ID
     */
    private Long currentNodeId;
    
    /**
     * 状态（1:运行中 2:已完成 3:已终止）
     */
    private Integer status;
    
    /**
     * 创建时间
     */
    private LocalDateTime createTime;
    
    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
    /**
     * 审批结果
     */
    private Integer result;
}