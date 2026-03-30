package com.intelligentaudi.project.expense.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.intelligentaudi.project.common.dto.ResponseResult;
import com.intelligentaudi.project.expense.entity.WorkflowMatchRule;
import com.intelligentaudi.project.expense.service.WorkflowMatchRuleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 流程匹配规则管理控制器。
 *
 * <p>由管理员维护审批流程匹配规则，普通用户不会直接操作这部分配置。</p>
 */
@RestController
@RequestMapping("/workflow-match")
public class WorkflowMatchRuleController {

    @Autowired
    private WorkflowMatchRuleService workflowMatchRuleService;

    /**
     * 创建流程匹配规则。
     *
     * @param rule 规则信息
     * @return 创建后的规则
     */
    @PostMapping
    public ResponseResult<WorkflowMatchRule> createRule(@RequestBody WorkflowMatchRule rule) {
        return ResponseResult.success(workflowMatchRuleService.createRule(rule));
    }

    /**
     * 更新流程匹配规则。
     *
     * @param id 规则ID
     * @param rule 规则信息
     * @return 更新后的规则
     */
    @PutMapping("/{id}")
    public ResponseResult<WorkflowMatchRule> updateRule(@PathVariable Long id,
                                                        @RequestBody WorkflowMatchRule rule) {
        return ResponseResult.success(workflowMatchRuleService.updateRule(id, rule));
    }

    /**
     * 删除流程匹配规则。
     *
     * @param id 规则ID
     * @return 删除结果
     */
    @DeleteMapping("/{id}")
    public ResponseResult<Void> deleteRule(@PathVariable Long id) {
        workflowMatchRuleService.deleteRule(id);
        return ResponseResult.success();
    }

    /**
     * 查询规则详情。
     *
     * @param id 规则ID
     * @return 规则详情
     */
    @GetMapping("/{id}")
    public ResponseResult<WorkflowMatchRule> getRule(@PathVariable Long id) {
        return ResponseResult.success(workflowMatchRuleService.getRuleById(id));
    }

    /**
     * 分页查询规则列表。
     *
     * @param page 页码
     * @param size 每页条数
     * @param status 规则状态
     * @return 规则分页结果
     */
    @GetMapping("/list")
    public ResponseResult<IPage<WorkflowMatchRule>> getRuleList(@RequestParam(defaultValue = "1") Integer page,
                                                                @RequestParam(defaultValue = "10") Integer size,
                                                                @RequestParam(required = false) Integer status) {
        return ResponseResult.success(workflowMatchRuleService.getRuleList(new Page<>(page, size), status));
    }

    /**
     * 查询启用中的规则列表。
     *
     * @return 启用规则列表
     */
    @GetMapping("/enabled")
    public ResponseResult<List<WorkflowMatchRule>> getEnabledRules() {
        return ResponseResult.success(workflowMatchRuleService.getEnabledRules());
    }
}
