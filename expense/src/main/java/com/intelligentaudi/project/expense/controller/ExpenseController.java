package com.intelligentaudi.project.expense.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.intelligentaudi.project.expense.dto.ExpenseCreateRequest;
import com.intelligentaudi.project.expense.dto.ExpenseResponse;
import com.intelligentaudi.project.common.dto.ResponseResult;
import com.intelligentaudi.project.expense.entity.Expense;
import com.intelligentaudi.project.expense.service.ExpenseService;
import com.intelligentaudi.project.common.utils.SecurityUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 报销单入口控制器。
 *
 * <p>负责处理用户侧的新增、列表、详情、编辑、删除和撤回请求。</p>
 */
@RestController
@RequestMapping("/expense")
public class ExpenseController {

    @Autowired
    private ExpenseService expenseService;

    /**
     * 创建报销单。
     *
     * @param request 报销申请参数
     * @return 创建后的报销单信息
     */
    @PostMapping("/create")
    public ResponseResult<ExpenseResponse> createExpense(@RequestBody ExpenseCreateRequest request) {
        Long userId = SecurityUtils.getCurrentUserId();
        ExpenseResponse response = expenseService.createExpense(request, userId);
        return ResponseResult.success(response);
    }

    /**
     * 分页查询报销单列表。
     *
     * @param page 页码
     * @param size 每页条数
     * @param status 报销状态
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @param expenseType 费用类型
     * @param departmentId 部门ID
     * @return 报销单分页结果
     */
    @GetMapping("/list")
    public ResponseResult<IPage<ExpenseResponse>> getExpenseList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate,
            @RequestParam(required = false) String expenseType,
            @RequestParam(required = false) Long departmentId) {

        Long userId = SecurityUtils.getCurrentUserId();
        boolean isAdmin = SecurityUtils.isAdmin() || SecurityUtils.isFinance();

        Page<Expense> pageInfo = new Page<>(page, size);
        IPage<ExpenseResponse> result = expenseService.getExpenseList(
                pageInfo, userId, isAdmin, status, startDate, endDate, expenseType, departmentId);
        return ResponseResult.success(result);
    }

    /**
     * 查询报销单详情。
     *
     * @param id 报销单ID
     * @return 报销单详情
     */
    @GetMapping("/detail/{id}")
    public ResponseResult<ExpenseResponse> getExpenseDetail(@PathVariable Long id) {
        Long userId = SecurityUtils.getCurrentUserId();
        boolean isAdmin = SecurityUtils.isAdmin() || SecurityUtils.isFinance();
        ExpenseResponse response = expenseService.getExpenseDetail(id, userId, isAdmin);
        return ResponseResult.success(response);
    }

    /**
     * 更新报销单。
     *
     * @param id 报销单ID
     * @param request 更新参数
     * @return 更新后的报销单信息
     */
    @PutMapping("/update/{id}")
    public ResponseResult<ExpenseResponse> updateExpense(@PathVariable Long id,
                                                         @RequestBody ExpenseCreateRequest request) {
        Long userId = SecurityUtils.getCurrentUserId();
        boolean isAdmin = SecurityUtils.isAdmin() || SecurityUtils.isFinance();
        ExpenseResponse response = expenseService.updateExpense(id, request, userId, isAdmin);
        return ResponseResult.success(response);
    }

    /**
     * 删除报销单。
     *
     * @param id 报销单ID
     * @return 删除结果
     */
    @DeleteMapping("/delete/{id}")
    public ResponseResult<Void> deleteExpense(@PathVariable Long id) {
        Long userId = SecurityUtils.getCurrentUserId();
        boolean isAdmin = SecurityUtils.isAdmin() || SecurityUtils.isFinance();
        expenseService.deleteExpense(id, userId, isAdmin);
        return ResponseResult.success();
    }

    /**
     * 撤回报销单。
     *
     * @param id 报销单ID
     * @return 撤回结果
     */
    @PutMapping("/withdraw/{id}")
    public ResponseResult<Void> withdrawExpense(@PathVariable Long id) {
        Long userId = SecurityUtils.getCurrentUserId();
        boolean isAdmin = SecurityUtils.isAdmin();
        expenseService.withdrawExpense(id, userId, isAdmin);
        return ResponseResult.success();
    }
}
