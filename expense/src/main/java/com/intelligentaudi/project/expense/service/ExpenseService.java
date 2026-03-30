package com.intelligentaudi.project.expense.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.intelligentaudi.project.expense.dto.ExpenseCreateRequest;
import com.intelligentaudi.project.expense.dto.ExpenseResponse;
import com.intelligentaudi.project.expense.entity.Expense;

public interface ExpenseService {

    ExpenseResponse createExpense(ExpenseCreateRequest request, Long userId);

    IPage<ExpenseResponse> getExpenseList(Page<Expense> page,
                                          Long userId,
                                          boolean isAdmin,
                                          Integer status,
                                          String startDate,
                                          String endDate,
                                          String expenseType,
                                          Long departmentId);

    ExpenseResponse getExpenseDetail(Long expenseId, Long currentUserId, boolean isAdmin);

    ExpenseResponse updateExpense(Long expenseId, ExpenseCreateRequest request, Long currentUserId, boolean isAdmin);

    void deleteExpense(Long expenseId, Long currentUserId, boolean isAdmin);

    void withdrawExpense(Long expenseId, Long currentUserId, boolean isAdmin);
}
