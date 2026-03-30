package com.intelligentaudi.project.expense.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 审批记录实体类
 */
@Data
@TableName("approval_record")
public class ApprovalRecord implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    /**
     * 记录ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /**
     * 报销单ID
     */
    private Long expenseId;
    
    /**
     * 审批人ID
     */
    private Long approverId;
    
    /**
     * 审批人姓名
     */
    private String approverName;
    
    /**
     * 审批意见
     */
    private String opinion;
    
    /**
     * 审批结果（1:通过 2:拒绝）
     */
    private Integer result;
    
    /**
     * 审批时间
     */
    private LocalDateTime approvalTime;
    
    /**
     * 创建时间
     */
    private LocalDateTime createTime;
    
}
