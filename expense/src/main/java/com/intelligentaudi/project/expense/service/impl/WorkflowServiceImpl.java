package com.intelligentaudi.project.expense.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.intelligentaudi.project.common.constant.MessageConstant;
import com.intelligentaudi.project.expense.entity.Expense;
import com.intelligentaudi.project.expense.entity.ExpenseWorkflow;
import com.intelligentaudi.project.expense.entity.Workflow;
import com.intelligentaudi.project.expense.mapper.ExpenseMapper;
import com.intelligentaudi.project.expense.mapper.ExpenseWorkflowMapper;
import com.intelligentaudi.project.expense.mapper.WorkflowMapper;
import com.intelligentaudi.project.expense.service.WorkflowService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 工作流服务实现
 */
@Service
public class WorkflowServiceImpl implements WorkflowService {

    @Autowired
    private WorkflowMapper workflowMapper;

    @Autowired
    private ExpenseWorkflowMapper expenseWorkflowMapper;

    @Autowired
    private ExpenseMapper expenseMapper;

    @Override
    @Transactional
    public Workflow createWorkflow(Workflow workflow) {
        LambdaQueryWrapper<Workflow> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Workflow::getName, workflow.getName());
        if (workflowMapper.selectCount(wrapper) > 0) {
            throw new RuntimeException(MessageConstant.WORKFLOW_NAME_ALREADY_EXISTS);
        }

        if (workflow.getStatus() == null) {
            workflow.setStatus(1);
        }

        workflowMapper.insert(workflow);
        return workflow;
    }

    @Override
    @Transactional
    public Workflow updateWorkflow(Long id, Workflow workflow) {
        Workflow existingWorkflow = workflowMapper.selectById(id);
        if (existingWorkflow == null) {
            throw new RuntimeException(MessageConstant.WORKFLOW_NOT_FOUND);
        }

        LambdaQueryWrapper<Workflow> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Workflow::getName, workflow.getName());
        wrapper.ne(Workflow::getId, id);
        if (workflowMapper.selectCount(wrapper) > 0) {
            throw new RuntimeException(MessageConstant.WORKFLOW_NAME_ALREADY_EXISTS);
        }

        workflow.setId(id);
        workflowMapper.updateById(workflow);
        return workflowMapper.selectById(id);
    }

    @Override
    @Transactional
    public void deleteWorkflow(Long id) {
        Workflow workflow = workflowMapper.selectById(id);
        if (workflow == null) {
            throw new RuntimeException(MessageConstant.WORKFLOW_NOT_FOUND);
        }

        LambdaQueryWrapper<ExpenseWorkflow> runningInstanceWrapper = new LambdaQueryWrapper<>();
        runningInstanceWrapper.eq(ExpenseWorkflow::getWorkflowId, id);
        runningInstanceWrapper.eq(ExpenseWorkflow::getStatus, 1);
        if (expenseWorkflowMapper.selectCount(runningInstanceWrapper) > 0) {
            throw new RuntimeException(MessageConstant.WORKFLOW_HAS_RUNNING_INSTANCES);
        }

        // expense.workflow_id 与 workflow.id 存在外键关联。
        // 只要已经被报销单引用，就不能再物理删除流程模板。
        LambdaQueryWrapper<Expense> expenseRefWrapper = new LambdaQueryWrapper<>();
        expenseRefWrapper.eq(Expense::getWorkflowId, id);
        if (expenseMapper.selectCount(expenseRefWrapper) > 0) {
            throw new RuntimeException(MessageConstant.WORKFLOW_REFERENCED_BY_EXPENSE);
        }

        workflowMapper.deleteById(id);
    }

    @Override
    public Workflow getWorkflowById(Long id) {
        Workflow workflow = workflowMapper.selectById(id);
        if (workflow == null) {
            throw new RuntimeException(MessageConstant.WORKFLOW_NOT_FOUND);
        }
        return workflow;
    }

    @Override
    public IPage<Workflow> getWorkflowList(Page<Workflow> page, String type, Integer status) {
        LambdaQueryWrapper<Workflow> wrapper = new LambdaQueryWrapper<>();

        if (type != null && !type.isEmpty()) {
            wrapper.eq(Workflow::getType, type);
        }
        if (status != null) {
            wrapper.eq(Workflow::getStatus, status);
        }

        wrapper.orderByDesc(Workflow::getCreateTime);
        return workflowMapper.selectPage(page, wrapper);
    }

    @Override
    @Transactional
    public void updateWorkflowStatus(Long id, Integer status) {
        Workflow workflow = workflowMapper.selectById(id);
        if (workflow == null) {
            throw new RuntimeException(MessageConstant.WORKFLOW_NOT_FOUND);
        }

        if (status != 0 && status != 1) {
            throw new RuntimeException(MessageConstant.WORKFLOW_STATUS_VALUE_INVALID);
        }

        Workflow updateWorkflow = new Workflow();
        updateWorkflow.setId(id);
        updateWorkflow.setStatus(status);
        workflowMapper.updateById(updateWorkflow);
    }

    @Override
    public List<Workflow> getEnabledWorkflows(String type) {
        LambdaQueryWrapper<Workflow> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Workflow::getStatus, 1);
        if (type != null && !type.isEmpty()) {
            wrapper.eq(Workflow::getType, type);
        }

        return workflowMapper.selectList(wrapper);
    }
}
