package com.intelligentaudi.project.expense.service.impl;

import com.intelligentaudi.project.expense.entity.Expense;
import com.intelligentaudi.project.expense.entity.Workflow;
import com.intelligentaudi.project.expense.entity.WorkflowMatchRule;
import com.intelligentaudi.project.expense.mapper.WorkflowMapper;
import com.intelligentaudi.project.expense.service.WorkflowMatchRuleService;
import com.intelligentaudi.project.expense.service.WorkflowMatchService;
import com.intelligentaudi.project.expense.vo.WorkflowMatchResultVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
/**
 * 审批流程自动匹配服务。
 *
 * <p>普通用户不再自己选择 workflow，而是由系统按管理员配置的规则自动匹配。
 * 这样既能保证流程控制权在后台，也能让匹配结果稳定且可解释。</p>
 */
public class WorkflowMatchServiceImpl implements WorkflowMatchService {

    @Autowired
    private WorkflowMatchRuleService workflowMatchRuleService;

    @Autowired
    private WorkflowMapper workflowMapper;

    @Override
    public WorkflowMatchResultVO matchExpenseWorkflow(Expense expense) {
        WorkflowMatchResultVO result = new WorkflowMatchResultVO();
        if (expense == null) {
            result.setMatched(false);
            result.setMessage("报销单不存在，无法匹配审批流程");
            return result;
        }

        List<WorkflowMatchRule> matchedRules = workflowMatchRuleService.getEnabledRules()
                .stream()
                .filter(rule -> matchesRule(rule, expense))
                .sorted(Comparator
                        // 先按规则具体程度排序，再按管理员配置的优先级排序。
                        // 这是多条规则同时命中时的冲突解决策略。
                        .comparingInt((WorkflowMatchRule rule) -> calculateSpecificity(rule, expense)).reversed()
                        .thenComparing(WorkflowMatchRule::getPriority, Comparator.nullsLast(Comparator.reverseOrder()))
                        .thenComparing(WorkflowMatchRule::getId))
                .collect(Collectors.toList());

        if (matchedRules.isEmpty()) {
            result.setMatched(false);
            result.setMessage("当前单据未匹配到审批流程，请联系管理员");
            return result;
        }

        WorkflowMatchRule selectedRule = matchedRules.get(0);
        Workflow workflow = workflowMapper.selectById(selectedRule.getWorkflowId());
        if (workflow == null || workflow.getStatus() == null || workflow.getStatus() != 1) {
            result.setMatched(false);
            result.setMessage("已匹配到规则，但对应流程不存在或未启用，请联系管理员");
            return result;
        }

        result.setMatched(true);
        result.setWorkflowId(workflow.getId());
        result.setWorkflowName(workflow.getName());
        result.setRuleId(selectedRule.getId());
        result.setRuleName(selectedRule.getRuleName());
        result.setMessage("系统已自动匹配审批流程：" + workflow.getName());
        return result;
    }

    // 规则中配置了的维度必须命中；未配置的维度视为通配。
    private boolean matchesRule(WorkflowMatchRule rule, Expense expense) {
        if (!matchesCategory(rule.getCategoryCode(), expense.getCategoryCode())) {
            return false;
        }
        if (!matchesDepartment(rule.getDepartmentId(), expense.getDepartmentId())) {
            return false;
        }
        if (!matchesAmount(rule.getMinAmount(), rule.getMaxAmount(), expense.getTotalAmount())) {
            return false;
        }
        return matchesRiskLevel(rule.getRiskLevel(), expense.getRiskLevel());
    }

    private boolean matchesCategory(String ruleCategory, String expenseCategory) {
        return ruleCategory == null || ruleCategory.trim().isEmpty()
                || Objects.equals(ruleCategory.trim(), expenseCategory);
    }

    private boolean matchesDepartment(Long ruleDepartmentId, Long expenseDepartmentId) {
        return ruleDepartmentId == null || Objects.equals(ruleDepartmentId, expenseDepartmentId);
    }

    private boolean matchesAmount(BigDecimal minAmount, BigDecimal maxAmount, BigDecimal expenseAmount) {
        if (expenseAmount == null) {
            return false;
        }
        if (minAmount != null && expenseAmount.compareTo(minAmount) < 0) {
            return false;
        }
        return maxAmount == null || expenseAmount.compareTo(maxAmount) <= 0;
    }

    private boolean matchesRiskLevel(String ruleRiskLevel, String expenseRiskLevel) {
        return ruleRiskLevel == null || ruleRiskLevel.trim().isEmpty()
                || Objects.equals(ruleRiskLevel.trim().toUpperCase(), normalizeRiskLevel(expenseRiskLevel));
    }

    private String normalizeRiskLevel(String rawRiskLevel) {
        return rawRiskLevel == null ? "LOW" : rawRiskLevel.trim().toUpperCase();
    }

    // 具体程度只影响多个已命中规则之间的优先级，不影响是否命中。
    private int calculateSpecificity(WorkflowMatchRule rule, Expense expense) {
        int score = 0;
        if (rule.getCategoryCode() != null && !rule.getCategoryCode().trim().isEmpty()) {
            score += 3;
        }
        if (rule.getDepartmentId() != null) {
            score += 2;
        }
        if (rule.getMinAmount() != null || rule.getMaxAmount() != null) {
            score += 2;
        }
        if (rule.getRiskLevel() != null && !rule.getRiskLevel().trim().isEmpty()) {
            score += 1;
        }
        if (expense.getTotalAmount() != null && rule.getMinAmount() != null && rule.getMaxAmount() != null) {
            score += 1;
        }
        return score;
    }
}
