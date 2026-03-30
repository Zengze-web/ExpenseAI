package com.intelligentaudi.project.expense.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.intelligentaudi.project.common.dto.ResponseResult;
import com.intelligentaudi.project.expense.entity.Workflow;
import com.intelligentaudi.project.expense.service.WorkflowService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 工作流管理控制器。
 *
 * <p>负责审批流程模板的新增、修改、删除和状态管理。</p>
 */
@RestController
@RequestMapping("/workflow")
public class WorkflowController {

    @Autowired
    private WorkflowService workflowService;

    /**
     * 创建工作流。
     *
     * @param workflow 工作流信息
     * @return 创建后的工作流
     */
    @PostMapping
    public ResponseResult<Workflow> createWorkflow(@RequestBody Workflow workflow) {
        Workflow createdWorkflow = workflowService.createWorkflow(workflow);
        return ResponseResult.success(createdWorkflow);
    }

    /**
     * 更新工作流。
     *
     * @param id 工作流ID
     * @param workflow 工作流信息
     * @return 更新后的工作流
     */
    @PutMapping("/{id}")
    public ResponseResult<Workflow> updateWorkflow(@PathVariable Long id, @RequestBody Workflow workflow) {
        Workflow updatedWorkflow = workflowService.updateWorkflow(id, workflow);
        return ResponseResult.success(updatedWorkflow);
    }

    /**
     * 删除工作流。
     *
     * @param id 工作流ID
     * @return 删除结果
     */
    @DeleteMapping("/{id}")
    public ResponseResult<Void> deleteWorkflow(@PathVariable Long id) {
        workflowService.deleteWorkflow(id);
        return ResponseResult.success();
    }

    /**
     * 查询工作流详情。
     *
     * @param id 工作流ID
     * @return 工作流详情
     */
    @GetMapping("/{id}")
    public ResponseResult<Workflow> getWorkflowById(@PathVariable Long id) {
        Workflow workflow = workflowService.getWorkflowById(id);
        return ResponseResult.success(workflow);
    }

    /**
     * 分页查询工作流列表。
     *
     * @param page 页码
     * @param size 每页条数
     * @param type 工作流类型
     * @param status 工作流状态
     * @return 工作流分页结果
     */
    @GetMapping("/list")
    public ResponseResult<IPage<Workflow>> getWorkflowList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) Integer status) {
        Page<Workflow> pageInfo = new Page<>(page, size);
        IPage<Workflow> workflowList = workflowService.getWorkflowList(pageInfo, type, status);
        return ResponseResult.success(workflowList);
    }

    /**
     * 修改工作流状态。
     *
     * @param id 工作流ID
     * @param status 工作流状态
     * @return 修改结果
     */
    @PutMapping("/{id}/status")
    public ResponseResult<Void> updateWorkflowStatus(@PathVariable Long id, @RequestParam Integer status) {
        workflowService.updateWorkflowStatus(id, status);
        return ResponseResult.success();
    }

    /**
     * 查询启用中的工作流。
     *
     * @param type 工作流类型
     * @return 工作流列表
     */
    @GetMapping("/enabled")
    public ResponseResult<List<Workflow>> getEnabledWorkflows(@RequestParam(required = false) String type) {
        List<Workflow> workflows = workflowService.getEnabledWorkflows(type);
        return ResponseResult.success(workflows);
    }
}
