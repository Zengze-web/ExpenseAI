package com.intelligentaudi.project.expense.service;

import com.intelligentaudi.project.expense.dto.ApprovalRequest;
import com.intelligentaudi.project.expense.entity.ApprovalRecord;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

/**
 * 审批服务接口
 */
public interface ApprovalService {
    
    /**
     * 处理审批
     */
    void processApproval(ApprovalRequest request);
    
    /**
     * 获取待审批列表
     */
    IPage<com.intelligentaudi.project.expense.dto.ExpenseResponse> getPendingApprovals(Page<com.intelligentaudi.project.expense.entity.Expense> page, Long approverId);
    
    /**
     * 获取审批历史
     */
    IPage<ApprovalRecord> getApprovalHistory(Page<ApprovalRecord> page, Long expenseId);
    
    /**
     * 获取我的审批记录
     */
    IPage<ApprovalRecord> getMyApprovals(Page<ApprovalRecord> page, Long approverId);
    
}
