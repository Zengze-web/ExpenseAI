package com.intelligentaudi.project.expense.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.intelligentaudi.project.common.constant.MessageConstant;
import com.intelligentaudi.project.expense.entity.Workflow;
import com.intelligentaudi.project.expense.entity.WorkflowMatchRule;
import com.intelligentaudi.project.expense.mapper.WorkflowMapper;
import com.intelligentaudi.project.expense.mapper.WorkflowMatchRuleMapper;
import com.intelligentaudi.project.expense.service.WorkflowMatchRuleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class WorkflowMatchRuleServiceImpl implements WorkflowMatchRuleService {

    @Autowired
    private WorkflowMatchRuleMapper workflowMatchRuleMapper;

    @Autowired
    private WorkflowMapper workflowMapper;

    @Override
    @Transactional
    public WorkflowMatchRule createRule(WorkflowMatchRule rule) {
        validateRule(rule, null);
        if (rule.getPriority() == null) {
            rule.setPriority(10);
        }
        if (rule.getStatus() == null) {
            rule.setStatus(1);
        }
        workflowMatchRuleMapper.insert(rule);
        return workflowMatchRuleMapper.selectById(rule.getId());
    }

    @Override
    @Transactional
    public WorkflowMatchRule updateRule(Long id, WorkflowMatchRule rule) {
        WorkflowMatchRule existingRule = getRuleById(id);
        validateRule(rule, id);
        rule.setId(existingRule.getId());
        workflowMatchRuleMapper.updateById(rule);
        return workflowMatchRuleMapper.selectById(id);
    }

    @Override
    @Transactional
    public void deleteRule(Long id) {
        getRuleById(id);
        workflowMatchRuleMapper.deleteById(id);
    }

    @Override
    public WorkflowMatchRule getRuleById(Long id) {
        WorkflowMatchRule rule = workflowMatchRuleMapper.selectById(id);
        if (rule == null) {
            throw new RuntimeException(MessageConstant.WORKFLOW_MATCH_RULE_NOT_FOUND);
        }
        return rule;
    }

    @Override
    public IPage<WorkflowMatchRule> getRuleList(Page<WorkflowMatchRule> page, Integer status) {
        LambdaQueryWrapper<WorkflowMatchRule> wrapper = new LambdaQueryWrapper<>();
        if (status != null) {
            wrapper.eq(WorkflowMatchRule::getStatus, status);
        }
        wrapper.orderByDesc(WorkflowMatchRule::getPriority)
                .orderByAsc(WorkflowMatchRule::getId);
        return workflowMatchRuleMapper.selectPage(page, wrapper);
    }

    @Override
    public List<WorkflowMatchRule> getEnabledRules() {
        LambdaQueryWrapper<WorkflowMatchRule> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(WorkflowMatchRule::getStatus, 1)
                .orderByDesc(WorkflowMatchRule::getPriority)
                .orderByAsc(WorkflowMatchRule::getId);
        return workflowMatchRuleMapper.selectList(wrapper);
    }

    private void validateRule(WorkflowMatchRule rule, Long currentId) {
        if (rule == null) {
            throw new RuntimeException(MessageConstant.WORKFLOW_MATCH_RULE_NOT_NULL);
        }
        if (rule.getWorkflowId() == null) {
            throw new RuntimeException(MessageConstant.WORKFLOW_MATCH_RULE_WORKFLOW_NOT_NULL);
        }
        Workflow workflow = workflowMapper.selectById(rule.getWorkflowId());
        if (workflow == null) {
            throw new RuntimeException(MessageConstant.WORKFLOW_MATCH_RULE_WORKFLOW_NOT_FOUND);
        }
        if (workflow.getStatus() == null || workflow.getStatus() != 1) {
            throw new RuntimeException(MessageConstant.WORKFLOW_MATCH_RULE_WORKFLOW_DISABLED);
        }
        if (rule.getRuleName() == null || rule.getRuleName().trim().isEmpty()) {
            throw new RuntimeException(MessageConstant.WORKFLOW_MATCH_RULE_NAME_NOT_NULL);
        }

        LambdaQueryWrapper<WorkflowMatchRule> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(WorkflowMatchRule::getRuleName, rule.getRuleName().trim());
        if (currentId != null) {
            wrapper.ne(WorkflowMatchRule::getId, currentId);
        }
        if (workflowMatchRuleMapper.selectCount(wrapper) > 0) {
            throw new RuntimeException(MessageConstant.WORKFLOW_MATCH_RULE_NAME_EXISTS);
        }

        if (rule.getMinAmount() != null && rule.getMaxAmount() != null
                && rule.getMinAmount().compareTo(rule.getMaxAmount()) > 0) {
            throw new RuntimeException(MessageConstant.WORKFLOW_MATCH_RULE_AMOUNT_RANGE_INVALID);
        }
    }
}
