package com.intelligentaudi.project.expense.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.intelligentaudi.project.common.constant.MessageConstant;
import com.intelligentaudi.project.expense.dto.ApprovalRequest;
import com.intelligentaudi.project.expense.dto.ExpenseResponse;
import com.intelligentaudi.project.expense.entity.ApprovalRecord;
import com.intelligentaudi.project.expense.entity.Expense;
import com.intelligentaudi.project.expense.entity.ExpenseWorkflow;
import com.intelligentaudi.project.system.entity.User;
import com.intelligentaudi.project.expense.entity.Workflow;
import com.intelligentaudi.project.expense.mapper.ApprovalRecordMapper;
import com.intelligentaudi.project.expense.mapper.ExpenseMapper;
import com.intelligentaudi.project.system.mapper.UserMapper;
import com.intelligentaudi.project.expense.mapper.WorkflowMapper;
import com.intelligentaudi.project.expense.service.ApprovalService;
import com.intelligentaudi.project.expense.service.WorkflowEngineService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Caching;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
/**
 * 人工审批应用服务。
 *
 * <p>智能审核只能做提交前风控，真正的通过/驳回决定仍由人工在这里完成。</p>
 */
public class ApprovalServiceImpl implements ApprovalService {

    @Autowired
    private ApprovalRecordMapper approvalRecordMapper;

    @Autowired
    private ExpenseMapper expenseMapper;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private WorkflowMapper workflowMapper;

    @Autowired
    private WorkflowEngineService workflowEngineService;

    @Override
    @Transactional
    @Caching(evict = {
            @CacheEvict(value = "stats:expense", allEntries = true),
            @CacheEvict(value = "stats:approval", allEntries = true),
            @CacheEvict(value = "stats:trend", allEntries = true),
            @CacheEvict(value = "stats:efficiency", allEntries = true)
    })
    public void processApproval(ApprovalRequest request) {
        // 审批处理分两层：
        // 1）先落人工审批记录
        // 2）再根据审批结果驱动 workflow runtime 向后流转
        Expense expense = expenseMapper.selectById(request.getExpenseId());
        if (expense == null) {
            throw new RuntimeException(MessageConstant.EXPENSE_NOT_FOUND);
        }
        if (expense.getStatus() == null || (expense.getStatus() != 1 && expense.getStatus() != 2)) {
            throw new RuntimeException(MessageConstant.EXPENSE_STATUS_INVALID_FOR_APPROVAL);
        }
        if (expense.getCurrentApproverId() == null || !expense.getCurrentApproverId().equals(request.getApproverId())) {
            throw new RuntimeException(MessageConstant.USER_IS_NOT_CURRENT_APPROVER);
        }

        User approver = userMapper.selectById(request.getApproverId());
        if (approver == null) {
            throw new RuntimeException(MessageConstant.APPROVER_NOT_FOUND);
        }

        ApprovalRecord record = new ApprovalRecord();
        record.setExpenseId(request.getExpenseId());
        record.setApproverId(request.getApproverId());
        record.setApproverName(approver.getName());
        record.setOpinion(request.getOpinion());
        record.setResult(request.getResult());
        record.setApprovalTime(LocalDateTime.now());
        approvalRecordMapper.insert(record);

        ExpenseWorkflow workflowInstance = workflowEngineService.getInstanceByBusinessId(request.getExpenseId());
        if (workflowInstance == null) {
            throw new RuntimeException(MessageConstant.WORKFLOW_INSTANCE_NOT_FOUND);
        }

        boolean processResult = workflowEngineService.processTask(
                workflowInstance.getId(),
                workflowInstance.getCurrentNodeId(),
                request.getApproverId(),
                request.getResult(),
                request.getOpinion()
        );
        if (!processResult) {
            throw new RuntimeException(MessageConstant.APPROVAL_PROCESS_FAILED);
        }

        updateExpenseStatus(expense, workflowInstance);
    }

    // expense 是前端展示用投影，workflow 实例才是运行时真实状态。
    // 每次审批后都要把运行结果同步回 expense。
    private void updateExpenseStatus(Expense expense, ExpenseWorkflow workflowInstance) {
        ExpenseWorkflow updatedInstance = workflowEngineService.getInstanceById(workflowInstance.getId());

        if (updatedInstance.getStatus() == 2) {
            Integer result = updatedInstance.getResult();
            if (result == 1) {
                expense.setStatus(3);
            } else if (result == 2) {
                expense.setStatus(4);
            }
            expense.setCompleteTime(LocalDateTime.now());
            expense.setCurrentApproverId(null);
            expense.setCurrentApproverName(null);
        } else if (updatedInstance.getStatus() == 1) {
            Long nextApproverId = workflowEngineService.getCurrentApprover(updatedInstance.getId());
            if (nextApproverId != null) {
                User nextApprover = userMapper.selectById(nextApproverId);
                if (nextApprover != null) {
                    expense.setStatus(2);
                    expense.setCurrentApproverId(nextApproverId);
                    expense.setCurrentApproverName(nextApprover.getName());
                }
            }
        }

        expenseMapper.updateById(expense);
    }

    @Override
    public IPage<ExpenseResponse> getPendingApprovals(Page<Expense> page, Long approverId) {
        QueryWrapper<Expense> wrapper = new QueryWrapper<>();
        wrapper.eq("current_approver_id", approverId);
        wrapper.in("status", 1, 2);
        wrapper.orderByDesc("submit_time");

        IPage<Expense> expensePage = expenseMapper.selectPage(page, wrapper);

        IPage<ExpenseResponse> resultPage = new Page<>();
        resultPage.setCurrent(expensePage.getCurrent());
        resultPage.setSize(expensePage.getSize());
        resultPage.setTotal(expensePage.getTotal());

        List<ExpenseResponse> records = new ArrayList<>();
        for (Expense expense : expensePage.getRecords()) {
            records.add(convertToExpenseResponse(expense));
        }
        resultPage.setRecords(records);

        return resultPage;
    }

    @Override
    public IPage<ApprovalRecord> getApprovalHistory(Page<ApprovalRecord> page, Long expenseId) {
        QueryWrapper<ApprovalRecord> wrapper = new QueryWrapper<>();
        wrapper.eq("expense_id", expenseId);
        wrapper.orderByDesc("approval_time");
        return approvalRecordMapper.selectPage(page, wrapper);
    }

    @Override
    public IPage<ApprovalRecord> getMyApprovals(Page<ApprovalRecord> page, Long approverId) {
        QueryWrapper<ApprovalRecord> wrapper = new QueryWrapper<>();
        wrapper.eq("approver_id", approverId);
        wrapper.orderByDesc("approval_time");
        return approvalRecordMapper.selectPage(page, wrapper);
    }

    // 待审批列表需要同时展示流程状态和智能审核摘要，
    // 让审批人不用再次打开详情页也能先做判断。
    private ExpenseResponse convertToExpenseResponse(Expense expense) {
        ExpenseResponse response = new ExpenseResponse();
        BeanUtils.copyProperties(expense, response);
        response.setStatusDesc(getStatusDesc(expense.getStatus()));

        if (expense.getWorkflowId() != null) {
            Workflow workflow = workflowMapper.selectById(expense.getWorkflowId());
            if (workflow != null) {
                response.setWorkflowName(workflow.getName());
            }
        }
        if (expense.getStatus() != null && expense.getStatus() == 0 && expense.getAuditBlocked() != null && expense.getAuditBlocked() == 1) {
            response.setWorkflowMatchMessage("当前单据已被智能审核拦截，请修改后重新提交");
        }
        return response;
    }

    private String getStatusDesc(Integer status) {
        switch (status) {
            case 0:
                return "草稿";
            case 1:
                return "待审批";
            case 2:
                return "审批中";
            case 3:
                return "已通过";
            case 4:
                return "已拒绝";
            case 5:
                return "已撤回";
            default:
                return "未知";
        }
    }
}
