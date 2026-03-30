package com.intelligentaudi.project.expense.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.intelligentaudi.project.common.constant.MessageConstant;
import com.intelligentaudi.project.expense.entity.WorkflowNode;
import com.intelligentaudi.project.expense.mapper.WorkflowNodeMapper;
import com.intelligentaudi.project.expense.service.WorkflowNodeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 审批节点管理服务实现类
 */
@Service
public class WorkflowNodeServiceImpl implements WorkflowNodeService {
    
    @Autowired
    private WorkflowNodeMapper workflowNodeMapper;
    
    @Override
    @Transactional
    public WorkflowNode addNode(WorkflowNode node) {
        // 获取当前工作流的最大节点顺序
        LambdaQueryWrapper<WorkflowNode> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(WorkflowNode::getWorkflowId, node.getWorkflowId());
        wrapper.orderByDesc(WorkflowNode::getNodeOrder);
        List<WorkflowNode> nodes = workflowNodeMapper.selectList(wrapper);
        
        // 计算新节点的顺序
        int order = 1;
        if (!nodes.isEmpty()) {
            order = nodes.get(0).getNodeOrder() + 1;
        }
        node.setNodeOrder(order);
        
        // 保存节点
        workflowNodeMapper.insert(node);
        return node;
    }
    
    @Override
    @Transactional
    public WorkflowNode updateNode(Long id, WorkflowNode node) {
        // 查询节点是否存在
        WorkflowNode existingNode = workflowNodeMapper.selectById(id);
        if (existingNode == null) {
            throw new RuntimeException(MessageConstant.WORKFLOW_NODE_NOT_FOUND);
        }
        
        // 更新节点信息
        node.setId(id);
        // 保持节点顺序不变
        node.setNodeOrder(existingNode.getNodeOrder());
        workflowNodeMapper.updateById(node);
        return workflowNodeMapper.selectById(id);
    }
    
    @Override
    @Transactional
    public void deleteNode(Long id) {
        // 查询节点是否存在
        WorkflowNode node = workflowNodeMapper.selectById(id);
        if (node == null) {
            throw new RuntimeException(MessageConstant.WORKFLOW_NODE_NOT_FOUND);
        }
        
        Long workflowId = node.getWorkflowId();
        Integer nodeOrder = node.getNodeOrder();
        
        // 删除节点
        workflowNodeMapper.deleteById(id);
        
        // 更新后续节点的顺序
        LambdaQueryWrapper<WorkflowNode> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(WorkflowNode::getWorkflowId, workflowId);
        wrapper.gt(WorkflowNode::getNodeOrder, nodeOrder);
        List<WorkflowNode> nodes = workflowNodeMapper.selectList(wrapper);
        
        for (WorkflowNode n : nodes) {
            n.setNodeOrder(n.getNodeOrder() - 1);
            workflowNodeMapper.updateById(n);
        }
    }
    
    @Override
    public WorkflowNode getNodeById(Long id) {
        WorkflowNode node = workflowNodeMapper.selectById(id);
        if (node == null) {
            throw new RuntimeException(MessageConstant.WORKFLOW_NODE_NOT_FOUND);
        }
        return node;
    }
    
    @Override
    public List<WorkflowNode> getNodesByWorkflowId(Long workflowId) {
        return workflowNodeMapper.selectByWorkflowId(workflowId);
    }
    
    @Override
    @Transactional
    public void adjustNodeOrder(Long workflowId, List<Long> nodeIds) {
        // 按顺序更新节点的顺序值
        for (int i = 0; i < nodeIds.size(); i++) {
            WorkflowNode node = workflowNodeMapper.selectById(nodeIds.get(i));
            if (node == null) {
                throw new RuntimeException(MessageConstant.WORKFLOW_NODE_NOT_FOUND + ": " + nodeIds.get(i));
            }
            if (!node.getWorkflowId().equals(workflowId)) {
                throw new RuntimeException(MessageConstant.WORKFLOW_NODE_NOT_BELONG_TO_WORKFLOW_PREFIX + nodeIds.get(i));
            }
            node.setNodeOrder(i + 1);
            workflowNodeMapper.updateById(node);
        }
    }
    
    @Override
    public WorkflowNode getFirstNode(Long workflowId) {
        return workflowNodeMapper.selectFirstNode(workflowId);
    }
    
    @Override
    public WorkflowNode getNextNode(Long workflowId, Integer currentOrder) {
        return workflowNodeMapper.selectNextNode(workflowId, currentOrder);
    }
    
}
