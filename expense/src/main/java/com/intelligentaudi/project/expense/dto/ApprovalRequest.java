package com.intelligentaudi.project.expense.dto;

import lombok.Data;

/**
 * 审批请求DTO
 */
@Data
public class ApprovalRequest {
    
    /**
     * 报销单ID
     */
    private Long expenseId;
    
    /**
     * 审批结果（1:通过 2:拒绝）
     */
    private Integer result;
    
    /**
     * 审批意见
     */
    private String opinion;
    
    /**
     * 审批人ID
     */
    private Long approverId;
    
}
