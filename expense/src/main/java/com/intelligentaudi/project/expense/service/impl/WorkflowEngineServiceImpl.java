package com.intelligentaudi.project.expense.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.intelligentaudi.project.common.constant.MessageConstant;
import com.intelligentaudi.project.expense.entity.Expense;
import com.intelligentaudi.project.expense.entity.ExpenseWorkflow;
import com.intelligentaudi.project.system.entity.User;
import com.intelligentaudi.project.expense.entity.WorkflowNode;
import com.intelligentaudi.project.expense.mapper.ExpenseMapper;
import com.intelligentaudi.project.expense.mapper.ExpenseWorkflowMapper;
import com.intelligentaudi.project.system.mapper.UserMapper;
import com.intelligentaudi.project.expense.service.WorkflowEngineService;
import com.intelligentaudi.project.expense.service.WorkflowNodeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Map;

@Service
/**
 * 轻量审批流运行时引擎。
 *
 * <p>它本质上是项目里的流程状态机，负责实例创建、审批人解析、节点流转以及流程结束。</p>
 */
public class WorkflowEngineServiceImpl implements WorkflowEngineService {

    @Autowired
    private ExpenseWorkflowMapper expenseWorkflowMapper;

    @Autowired
    private WorkflowNodeService workflowNodeService;

    @Autowired
    private ExpenseMapper expenseMapper;

    @Autowired
    private UserMapper userMapper;

    @Override
    @Transactional
    public ExpenseWorkflow startInstance(Long workflowId, Long businessId, Map<String, Object> variables) {
        Expense expense = expenseMapper.selectById(businessId);
        if (expense == null) {
            throw new RuntimeException(MessageConstant.BUSINESS_OBJECT_NOT_FOUND);
        }

        ExpenseWorkflow existingInstance = expenseWorkflowMapper.selectByExpenseId(businessId);
        if (existingInstance != null) {
            throw new RuntimeException(MessageConstant.WORKFLOW_INSTANCE_ALREADY_EXISTS);
        }

        WorkflowNode firstNode = workflowNodeService.getFirstNode(workflowId);
        if (firstNode == null) {
            throw new RuntimeException(MessageConstant.WORKFLOW_NODE_NOT_CONFIGURED);
        }

        ExpenseWorkflow instance = new ExpenseWorkflow();
        instance.setWorkflowId(workflowId);
        instance.setExpenseId(businessId);
        instance.setCurrentNodeId(firstNode.getId());
        instance.setStatus(1);
        expenseWorkflowMapper.insert(instance);

        // 流程模板只定义审批人类型，真正的审批人要在运行时结合组织数据解析。
        Long firstApproverId = determineApprover(firstNode, expense);
        if (firstApproverId == null) {
            throw new RuntimeException(MessageConstant.FIRST_APPROVER_NOT_FOUND);
        }

        User approver = userMapper.selectById(firstApproverId);
        if (approver == null) {
            throw new RuntimeException(MessageConstant.APPROVER_NOT_FOUND);
        }

        expense.setCurrentApproverId(firstApproverId);
        expense.setCurrentApproverName(approver.getName());
        expense.setStatus(1);
        expenseMapper.updateById(expense);
        return instance;
    }

    @Override
    @Transactional
    public boolean processTask(Long instanceId, Long nodeId, Long approverId, Integer result, String opinion) {
        // 先做运行时校验，避免出现越权审批、跳节点审批等问题。
        ExpenseWorkflow instance = expenseWorkflowMapper.selectById(instanceId);
        if (instance == null) {
            throw new RuntimeException(MessageConstant.WORKFLOW_INSTANCE_NOT_FOUND);
        }
        if (instance.getStatus() == null || instance.getStatus() != 1) {
            throw new RuntimeException(MessageConstant.WORKFLOW_INSTANCE_STATUS_INVALID_FOR_PROCESS);
        }
        if (!instance.getCurrentNodeId().equals(nodeId)) {
            throw new RuntimeException(MessageConstant.CURRENT_NODE_NOT_TASK_NODE);
        }

        Expense expense = expenseMapper.selectById(instance.getExpenseId());
        if (expense == null) {
            throw new RuntimeException(MessageConstant.BUSINESS_OBJECT_NOT_FOUND);
        }
        if (expense.getCurrentApproverId() == null || !expense.getCurrentApproverId().equals(approverId)) {
            throw new RuntimeException(MessageConstant.USER_IS_NOT_CURRENT_APPROVER);
        }

        if (result == 2) {
            // 当前业务模型里，驳回会直接结束整个审批流。
            instance.setStatus(3);
            expenseWorkflowMapper.updateById(instance);

            expense.setStatus(4);
            expense.setCompleteTime(LocalDateTime.now());
            expense.setCurrentApproverId(null);
            expense.setCurrentApproverName(null);
            expenseMapper.updateById(expense);
            return true;
        }

        if (result != 1) {
            throw new RuntimeException(MessageConstant.APPROVAL_RESULT_INVALID);
        }

        WorkflowNode currentNode = workflowNodeService.getNodeById(nodeId);
        WorkflowNode nextNode = workflowNodeService.getNextNode(instance.getWorkflowId(), currentNode.getNodeOrder());
        if (nextNode == null) {
            // 没有下一节点时，说明流程已经审批完成。
            instance.setStatus(2);
            instance.setCurrentNodeId(null);
            expenseWorkflowMapper.updateById(instance);

            expense.setStatus(3);
            expense.setCompleteTime(LocalDateTime.now());
            expense.setCurrentApproverId(null);
            expense.setCurrentApproverName(null);
            expenseMapper.updateById(expense);
            return true;
        }

        Long nextApproverId = determineApprover(nextNode, expense);
        if (nextApproverId == null) {
            throw new RuntimeException(MessageConstant.NEXT_APPROVER_NOT_FOUND);
        }

        User nextApprover = userMapper.selectById(nextApproverId);
        if (nextApprover == null) {
            throw new RuntimeException(MessageConstant.NEXT_APPROVER_NOT_EXISTS);
        }

        instance.setCurrentNodeId(nextNode.getId());
        expenseWorkflowMapper.updateById(instance);

        expense.setCurrentApproverId(nextApproverId);
        expense.setCurrentApproverName(nextApprover.getName());
        expense.setStatus(2);
        expenseMapper.updateById(expense);
        return true;
    }

    @Override
    public ExpenseWorkflow getInstanceById(Long instanceId) {
        ExpenseWorkflow instance = expenseWorkflowMapper.selectById(instanceId);
        if (instance == null) {
            throw new RuntimeException(MessageConstant.WORKFLOW_INSTANCE_NOT_FOUND);
        }
        return instance;
    }

    @Override
    public ExpenseWorkflow getInstanceByBusinessId(Long businessId) {
        ExpenseWorkflow instance = expenseWorkflowMapper.selectByExpenseId(businessId);
        if (instance == null) {
            throw new RuntimeException(MessageConstant.WORKFLOW_INSTANCE_NOT_FOUND);
        }
        return instance;
    }

    @Override
    @Transactional
    public void terminateInstance(Long instanceId) {
        ExpenseWorkflow instance = expenseWorkflowMapper.selectById(instanceId);
        if (instance == null) {
            throw new RuntimeException(MessageConstant.WORKFLOW_INSTANCE_NOT_FOUND);
        }
        if (instance.getStatus() == null || instance.getStatus() != 1) {
            throw new RuntimeException(MessageConstant.WORKFLOW_INSTANCE_STATUS_INVALID_FOR_TERMINATE);
        }

        instance.setStatus(3);
        expenseWorkflowMapper.updateById(instance);

        Expense expense = expenseMapper.selectById(instance.getExpenseId());
        if (expense != null) {
            expense.setStatus(5);
            expense.setCompleteTime(LocalDateTime.now());
            expense.setCurrentApproverId(null);
            expense.setCurrentApproverName(null);
            expenseMapper.updateById(expense);
        }
    }

    @Override
    public IPage<ExpenseWorkflow> getInstanceList(Page<ExpenseWorkflow> page, Long workflowId, Integer status) {
        LambdaQueryWrapper<ExpenseWorkflow> wrapper = new LambdaQueryWrapper<>();
        if (workflowId != null) {
            wrapper.eq(ExpenseWorkflow::getWorkflowId, workflowId);
        }
        if (status != null) {
            wrapper.eq(ExpenseWorkflow::getStatus, status);
        }
        wrapper.orderByDesc(ExpenseWorkflow::getCreateTime);
        return expenseWorkflowMapper.selectPage(page, wrapper);
    }

    @Override
    public Long getCurrentApprover(Long instanceId) {
        ExpenseWorkflow instance = expenseWorkflowMapper.selectById(instanceId);
        if (instance == null) {
            throw new RuntimeException(MessageConstant.WORKFLOW_INSTANCE_NOT_FOUND);
        }
        Expense expense = expenseMapper.selectById(instance.getExpenseId());
        if (expense == null) {
            throw new RuntimeException(MessageConstant.BUSINESS_OBJECT_NOT_FOUND);
        }
        return expense.getCurrentApproverId();
    }

    @Override
    public Long getNextNodeId(Long instanceId) {
        ExpenseWorkflow instance = expenseWorkflowMapper.selectById(instanceId);
        if (instance == null) {
            throw new RuntimeException(MessageConstant.WORKFLOW_INSTANCE_NOT_FOUND);
        }
        WorkflowNode currentNode = workflowNodeService.getNodeById(instance.getCurrentNodeId());
        WorkflowNode nextNode = workflowNodeService.getNextNode(instance.getWorkflowId(), currentNode.getNodeOrder());
        return nextNode != null ? nextNode.getId() : null;
    }

    // 节点里配置的是审批人类型，这里负责把它解析成具体用户。
    private Long determineApprover(WorkflowNode node, Expense expense) {
        String approverType = node.getApproverType();
        switch (approverType) {
            case "departmentLeader":
                return findDepartmentLeader(expense.getDepartmentId());
            case "finance":
                return findFinanceApprover();
            case "generalManager":
                return findGeneralManager();
            case "specified":
                return node.getApproverId();
            default:
                throw new RuntimeException(MessageConstant.UNSUPPORTED_APPROVER_TYPE_PREFIX + approverType);
        }
    }

    // 优先按明确组织数据查找；样例数据不完整时再退化到角色或管理员兜底，
    // 避免演示环境因为基础数据不全而直接卡死。
    private Long findDepartmentLeader(Long departmentId) {
        LambdaQueryWrapper<User> deptLeaderWrapper = new LambdaQueryWrapper<>();
        deptLeaderWrapper.eq(User::getDepartmentId, departmentId)
                .eq(User::getPosition, "部门经理");
        User deptLeader = userMapper.selectOne(deptLeaderWrapper);
        if (deptLeader != null) {
            return deptLeader.getId();
        }

        LambdaQueryWrapper<User> roleWrapper = new LambdaQueryWrapper<>();
        roleWrapper.eq(User::getDepartmentId, departmentId)
                .eq(User::getRole, "dept_manager");
        User deptManager = userMapper.selectOne(roleWrapper);
        if (deptManager != null) {
            return deptManager.getId();
        }

        return findAdminUser();
    }

    // 财务审批优先按财务部门查找，再按财务角色兜底。
    private Long findFinanceApprover() {
        LambdaQueryWrapper<User> financeWrapper = new LambdaQueryWrapper<>();
        financeWrapper.eq(User::getDepartmentId, 3)
                .eq(User::getPosition, "财务专员");
        User finance = userMapper.selectOne(financeWrapper);
        if (finance != null) {
            return finance.getId();
        }

        LambdaQueryWrapper<User> financeRoleWrapper = new LambdaQueryWrapper<>();
        financeRoleWrapper.in(User::getRole, "finance", "finance_admin");
        User financeRoleUser = userMapper.selectOne(financeRoleWrapper);
        if (financeRoleUser != null) {
            return financeRoleUser.getId();
        }

        return findAdminUser();
    }

    private Long findGeneralManager() {
        LambdaQueryWrapper<User> gmWrapper = new LambdaQueryWrapper<>();
        gmWrapper.eq(User::getPosition, "总经理");
        User gm = userMapper.selectOne(gmWrapper);
        if (gm != null) {
            return gm.getId();
        }
        return findAdminUser();
    }

    private Long findAdminUser() {
        LambdaQueryWrapper<User> adminWrapper = new LambdaQueryWrapper<>();
        adminWrapper.eq(User::getRole, "admin");
        User admin = userMapper.selectOne(adminWrapper);
        return admin != null ? admin.getId() : null;
    }
}
