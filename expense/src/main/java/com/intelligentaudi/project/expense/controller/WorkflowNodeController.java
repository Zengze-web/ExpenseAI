package com.intelligentaudi.project.expense.controller;

import com.intelligentaudi.project.common.dto.ResponseResult;
import com.intelligentaudi.project.expense.entity.WorkflowNode;
import com.intelligentaudi.project.expense.service.WorkflowNodeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 审批节点管理控制器。
 *
 * <p>负责工作流节点的新增、修改、删除、排序和节点查询。</p>
 */
@RestController
@RequestMapping("/workflow/node")
public class WorkflowNodeController {

    @Autowired
    private WorkflowNodeService workflowNodeService;

    /**
     * 新增审批节点。
     *
     * @param node 节点信息
     * @return 新增后的节点
     */
    @PostMapping
    public ResponseResult<WorkflowNode> addNode(@RequestBody WorkflowNode node) {
        WorkflowNode addedNode = workflowNodeService.addNode(node);
        return ResponseResult.success(addedNode);
    }

    /**
     * 更新审批节点。
     *
     * @param id 节点ID
     * @param node 节点信息
     * @return 更新后的节点
     */
    @PutMapping("/{id}")
    public ResponseResult<WorkflowNode> updateNode(@PathVariable Long id, @RequestBody WorkflowNode node) {
        WorkflowNode updatedNode = workflowNodeService.updateNode(id, node);
        return ResponseResult.success(updatedNode);
    }

    /**
     * 删除审批节点。
     *
     * @param id 节点ID
     * @return 删除结果
     */
    @DeleteMapping("/{id}")
    public ResponseResult<Void> deleteNode(@PathVariable Long id) {
        workflowNodeService.deleteNode(id);
        return ResponseResult.success();
    }

    /**
     * 查询节点详情。
     *
     * @param id 节点ID
     * @return 节点详情
     */
    @GetMapping("/{id}")
    public ResponseResult<WorkflowNode> getNodeById(@PathVariable Long id) {
        WorkflowNode node = workflowNodeService.getNodeById(id);
        return ResponseResult.success(node);
    }

    /**
     * 查询指定工作流的节点列表。
     *
     * @param workflowId 工作流ID
     * @return 节点列表
     */
    @GetMapping("/workflow/{workflowId}")
    public ResponseResult<List<WorkflowNode>> getNodesByWorkflowId(@PathVariable Long workflowId) {
        List<WorkflowNode> nodes = workflowNodeService.getNodesByWorkflowId(workflowId);
        return ResponseResult.success(nodes);
    }

    /**
     * 调整节点顺序。
     *
     * @param workflowId 工作流ID
     * @param nodeIds 节点ID顺序列表
     * @return 调整结果
     */
    @PutMapping("/order")
    public ResponseResult<Void> adjustNodeOrder(@RequestParam Long workflowId, @RequestBody List<Long> nodeIds) {
        workflowNodeService.adjustNodeOrder(workflowId, nodeIds);
        return ResponseResult.success();
    }

    /**
     * 查询首个审批节点。
     *
     * @param workflowId 工作流ID
     * @return 首个节点
     */
    @GetMapping("/first/{workflowId}")
    public ResponseResult<WorkflowNode> getFirstNode(@PathVariable Long workflowId) {
        WorkflowNode node = workflowNodeService.getFirstNode(workflowId);
        return ResponseResult.success(node);
    }

    /**
     * 查询下一个审批节点。
     *
     * @param workflowId 工作流ID
     * @param currentOrder 当前节点顺序
     * @return 下一个节点
     */
    @GetMapping("/next")
    public ResponseResult<WorkflowNode> getNextNode(@RequestParam Long workflowId, @RequestParam Integer currentOrder) {
        WorkflowNode node = workflowNodeService.getNextNode(workflowId, currentOrder);
        return ResponseResult.success(node);
    }
}
