package com.intelligentaudi.project.expense.service;

import com.intelligentaudi.project.expense.vo.AuditSummaryVO;

public interface ExpenseAuditService {

    AuditSummaryVO auditOnSubmit(Long expenseId);

    AuditSummaryVO getLatestAuditSummary(Long expenseId);
}
