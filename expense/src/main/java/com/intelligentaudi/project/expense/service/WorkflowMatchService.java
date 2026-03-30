package com.intelligentaudi.project.expense.service;

import com.intelligentaudi.project.expense.entity.Expense;
import com.intelligentaudi.project.expense.vo.WorkflowMatchResultVO;

public interface WorkflowMatchService {

    WorkflowMatchResultVO matchExpenseWorkflow(Expense expense);
}
