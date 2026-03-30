package com.intelligentaudi.project.expense.service;

import com.intelligentaudi.project.expense.entity.WorkflowNode;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 审批节点管理服务接口
 */


public interface WorkflowNodeService {
    
    /**
     * 添加审批节点
     */
    WorkflowNode addNode(WorkflowNode node);
    
    /**
     * 更新审批节点
     */
    WorkflowNode updateNode(Long id, WorkflowNode node);
    
    /**
     * 删除审批节点
     */
    void deleteNode(Long id);
    
    /**
     * 获取节点详情
     */
    WorkflowNode getNodeById(Long id);
    
    /**
     * 获取工作流的节点列表
     */
    List<WorkflowNode> getNodesByWorkflowId(Long workflowId);
    
    /**
     * 调整节点顺序
     */
    void adjustNodeOrder(Long workflowId, List<Long> nodeIds);
    
    /**
     * 获取工作流的第一个节点
     */
    WorkflowNode getFirstNode(Long workflowId);
    
    /**
     * 获取下一个审批节点
     */
    WorkflowNode getNextNode(Long workflowId, Integer currentOrder);
    
}
