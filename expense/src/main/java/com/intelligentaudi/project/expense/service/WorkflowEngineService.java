package com.intelligentaudi.project.expense.service;

import com.intelligentaudi.project.expense.entity.ExpenseWorkflow;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * 工作流执行引擎服务接口
 */
public interface WorkflowEngineService {
    
    /**
     * 启动工作流实例
     * @param workflowId 工作流ID
     * @param businessId 业务ID（如报销单ID）
     * @param variables 流程变量
     * @return 工作流实例
     */
    ExpenseWorkflow startInstance(Long workflowId, Long businessId, Map<String, Object> variables);
    
    /**
     * 处理审批任务
     * @param instanceId 工作流实例ID
     * @param nodeId 节点ID
     * @param approverId 审批人ID
     * @param result 审批结果（1:通过 2:拒绝）
     * @param opinion 审批意见
     * @return 处理结果
     */
    boolean processTask(Long instanceId, Long nodeId, Long approverId, Integer result, String opinion);
    
    /**
     * 获取工作流实例
     * @param instanceId 实例ID
     * @return 工作流实例
     */
    ExpenseWorkflow getInstanceById(Long instanceId);
    
    /**
     * 根据业务ID获取工作流实例
     * @param businessId 业务ID
     * @return 工作流实例
     */
    ExpenseWorkflow getInstanceByBusinessId(Long businessId);
    
    /**
     * 终止工作流实例
     * @param instanceId 实例ID
     */
    void terminateInstance(Long instanceId);
    
    /**
     * 获取工作流实例列表
     * @param page 分页参数
     * @param workflowId 工作流ID
     * @param status 实例状态
     * @return 实例列表
     */
    IPage<ExpenseWorkflow> getInstanceList(Page<ExpenseWorkflow> page, Long workflowId, Integer status);
    
    /**
     * 获取当前审批人
     * @param instanceId 实例ID
     * @return 审批人ID
     */
    Long getCurrentApprover(Long instanceId);
    
    /**
     * 获取下一个审批节点
     * @param instanceId 实例ID
     * @return 下一个节点ID
     */
    Long getNextNodeId(Long instanceId);
    
}
