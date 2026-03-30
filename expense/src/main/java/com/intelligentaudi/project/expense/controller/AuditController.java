package com.intelligentaudi.project.expense.controller;

import com.intelligentaudi.project.common.dto.ResponseResult;
import com.intelligentaudi.project.expense.service.ExpenseAuditService;
import com.intelligentaudi.project.expense.vo.AuditSummaryVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 智能审核查询控制器。
 *
 * <p>当前主要提供报销单最新审核结论查询接口。</p>
 */
@RestController
@RequestMapping("/audit")
public class AuditController {

    @Autowired
    private ExpenseAuditService expenseAuditService;

    /**
     * 查询报销单最新审核结果。
     *
     * @param expenseId 报销单ID
     * @return 审核摘要
     */
    @GetMapping("/expense/{expenseId}/latest")
    public ResponseResult<AuditSummaryVO> getLatestAuditSummary(@PathVariable Long expenseId) {
        return ResponseResult.success(expenseAuditService.getLatestAuditSummary(expenseId));
    }
}
