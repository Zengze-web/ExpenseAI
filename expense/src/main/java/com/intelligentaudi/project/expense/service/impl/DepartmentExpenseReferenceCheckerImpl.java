package com.intelligentaudi.project.expense.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.intelligentaudi.project.expense.entity.Expense;
import com.intelligentaudi.project.expense.mapper.ExpenseMapper;
import com.intelligentaudi.project.system.service.DepartmentExpenseReferenceChecker;
import org.springframework.stereotype.Service;

/**
 * 报销模块提供的部门引用检查实现。
 */
@Service
public class DepartmentExpenseReferenceCheckerImpl implements DepartmentExpenseReferenceChecker {

    private final ExpenseMapper expenseMapper;

    public DepartmentExpenseReferenceCheckerImpl(ExpenseMapper expenseMapper) {
        this.expenseMapper = expenseMapper;
    }

    @Override
    public boolean hasExpenseReference(Long departmentId) {
        LambdaQueryWrapper<Expense> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Expense::getDepartmentId, departmentId);
        return expenseMapper.selectCount(wrapper) > 0;
    }
}
