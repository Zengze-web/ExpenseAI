package com.intelligentaudi.project.expense.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.intelligentaudi.project.expense.dto.ApprovalRequest;
import com.intelligentaudi.project.expense.dto.ExpenseResponse;
import com.intelligentaudi.project.common.dto.ResponseResult;
import com.intelligentaudi.project.expense.entity.ApprovalRecord;
import com.intelligentaudi.project.expense.entity.Expense;
import com.intelligentaudi.project.expense.service.ApprovalService;
import com.intelligentaudi.project.common.utils.SecurityUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 审批入口控制器。
 *
 * <p>主要面向审批人，提供审批处理、待审批列表和审批历史查询能力。</p>
 */
@RestController
@RequestMapping("/approval")
public class ApprovalController {

    @Autowired
    private ApprovalService approvalService;

    /**
     * 处理审批操作。
     *
     * @param request 审批参数
     * @return 处理结果
     */
    @PostMapping("/process")
    public ResponseResult<Void> processApproval(@RequestBody ApprovalRequest request) {
        request.setApproverId(SecurityUtils.getCurrentUserId());
        approvalService.processApproval(request);
        return ResponseResult.success();
    }

    /**
     * 查询当前审批人的待审批列表。
     *
     * @param page 页码
     * @param size 每页条数
     * @return 待审批分页结果
     */
    @GetMapping("/pending")
    public ResponseResult<IPage<ExpenseResponse>> getPendingApprovals(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        Long approverId = SecurityUtils.getCurrentUserId();
        Page<Expense> pageInfo = new Page<>(page, size);
        IPage<ExpenseResponse> result = approvalService.getPendingApprovals(pageInfo, approverId);
        return ResponseResult.success(result);
    }

    /**
     * 查询某张报销单的审批历史。
     *
     * @param expenseId 报销单ID
     * @param page 页码
     * @param size 每页条数
     * @return 审批历史分页结果
     */
    @GetMapping("/history/{expenseId}")
    public ResponseResult<IPage<ApprovalRecord>> getApprovalHistory(
            @PathVariable Long expenseId,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        Page<ApprovalRecord> pageInfo = new Page<>(page, size);
        IPage<ApprovalRecord> result = approvalService.getApprovalHistory(pageInfo, expenseId);
        return ResponseResult.success(result);
    }

    /**
     * 查询当前用户的审批记录。
     *
     * @param page 页码
     * @param size 每页条数
     * @return 我的审批分页结果
     */
    @GetMapping("/my")
    public ResponseResult<IPage<ApprovalRecord>> getMyApprovals(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        Long approverId = SecurityUtils.getCurrentUserId();
        Page<ApprovalRecord> pageInfo = new Page<>(page, size);
        IPage<ApprovalRecord> result = approvalService.getMyApprovals(pageInfo, approverId);
        return ResponseResult.success(result);
    }
}
