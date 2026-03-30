package com.intelligentaudi.project.expense.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.intelligentaudi.project.expense.entity.WorkflowMatchRule;

import java.util.List;

public interface WorkflowMatchRuleService {

    WorkflowMatchRule createRule(WorkflowMatchRule rule);

    WorkflowMatchRule updateRule(Long id, WorkflowMatchRule rule);

    void deleteRule(Long id);

    WorkflowMatchRule getRuleById(Long id);

    IPage<WorkflowMatchRule> getRuleList(Page<WorkflowMatchRule> page, Integer status);

    List<WorkflowMatchRule> getEnabledRules();
}
