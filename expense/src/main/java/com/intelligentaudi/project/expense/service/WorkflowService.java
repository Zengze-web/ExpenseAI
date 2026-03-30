package com.intelligentaudi.project.expense.service;

import com.intelligentaudi.project.expense.entity.Workflow;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 工作流管理服务接口
 */

public interface WorkflowService {
    
    /**
     * 创建工作流
     */
    Workflow createWorkflow(Workflow workflow);
    
    /**
     * 更新工作流
     */
    Workflow updateWorkflow(Long id, Workflow workflow);
    
    /**
     * 删除工作流
     */
    void deleteWorkflow(Long id);
    
    /**
     * 获取工作流详情
     */
    Workflow getWorkflowById(Long id);
    
    /**
     * 获取工作流列表
     */
    IPage<Workflow> getWorkflowList(Page<Workflow> page, String type, Integer status);
    
    /**
     * 启用/禁用工作流
     */
    void updateWorkflowStatus(Long id, Integer status);
    
    /**
     * 获取所有启用的工作流
     */
    List<Workflow> getEnabledWorkflows(String type);
    
}
