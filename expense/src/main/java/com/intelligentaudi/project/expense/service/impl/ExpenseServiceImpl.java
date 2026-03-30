package com.intelligentaudi.project.expense.service.impl;

import cn.hutool.core.util.RandomUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.intelligentaudi.project.common.constant.MessageConstant;
import com.intelligentaudi.project.expense.dto.ExpenseCreateRequest;
import com.intelligentaudi.project.expense.dto.ExpenseResponse;
import com.intelligentaudi.project.expense.entity.Expense;
import com.intelligentaudi.project.expense.entity.ExpenseDetail;
import com.intelligentaudi.project.system.entity.User;
import com.intelligentaudi.project.expense.entity.Workflow;
import com.intelligentaudi.project.common.exception.ExpenseException;
import com.intelligentaudi.project.expense.mapper.ExpenseDetailMapper;
import com.intelligentaudi.project.expense.mapper.ExpenseMapper;
import com.intelligentaudi.project.expense.mapper.WorkflowMapper;
import com.intelligentaudi.project.expense.service.ExpenseAuditService;
import com.intelligentaudi.project.expense.service.ExpenseService;
import com.intelligentaudi.project.system.service.UserService;
import com.intelligentaudi.project.expense.service.WorkflowEngineService;
import com.intelligentaudi.project.expense.service.WorkflowMatchService;
import com.intelligentaudi.project.expense.vo.AuditSummaryVO;
import com.intelligentaudi.project.expense.vo.WorkflowMatchResultVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
/**
 * 报销业务应用服务。
 *
 * <p>这是报销领域的核心编排层，负责草稿保存、提交申请、明细持久化、
 * 智能审核触发、流程匹配以及审批流启动。</p>
 */
public class ExpenseServiceImpl implements ExpenseService {

    @Autowired
    private UserService userService;

    @Autowired
    private WorkflowEngineService workflowEngineService;

    @Autowired
    private WorkflowMatchService workflowMatchService;

    @Autowired
    private ExpenseAuditService expenseAuditService;

    @Autowired
    private ExpenseMapper expenseMapper;

    @Autowired
    private ExpenseDetailMapper expenseDetailMapper;

    @Autowired
    private WorkflowMapper workflowMapper;

    @Override
    @Transactional
    public ExpenseResponse createExpense(ExpenseCreateRequest request, Long userId) {
        User user = userService.getUserById(userId);
        if (user == null) {
            throw new RuntimeException(MessageConstant.USER_NOT_FOUND);
        }

        validateExpenseRequest(request);

        Expense expense = new Expense();
        expense.setExpenseNo(generateExpenseNo());
        expense.setApplicantId(userId);
        expense.setApplicantName(user.getName());
        expense.setDepartmentId(user.getDepartmentId());
        expense.setDepartmentName(user.getDepartmentName());
        applyRequestToExpense(expense, request);
        resetSubmissionState(expense);
        expense.setStatus(0);

        expenseMapper.insert(expense);
        replaceExpenseDetails(expense.getId(), request);

        // 先落库，再尝试提交流程。
        // 这样在审核未通过或流程未匹配时，单据仍然可以保留为草稿。
        if (isSubmitRequest(request)) {
            handleSubmitFlow(expense.getId());
        }

        return getExpenseDetail(expense.getId(), userId, false);
    }

    @Override
    public IPage<ExpenseResponse> getExpenseList(Page<Expense> page,
                                                 Long userId,
                                                 boolean isAdmin,
                                                 Integer status,
                                                 String startDate,
                                                 String endDate,
                                                 String expenseType,
                                                 Long departmentId) {
        LambdaQueryWrapper<Expense> queryWrapper = new LambdaQueryWrapper<>();

        if (!isAdmin) {
            queryWrapper.eq(Expense::getApplicantId, userId);
        }

        if (status != null) {
            queryWrapper.eq(Expense::getStatus, status);
        }
        if (startDate != null && !startDate.isEmpty()) {
            queryWrapper.ge(Expense::getCreateTime, startDate + " 00:00:00");
        }
        if (endDate != null && !endDate.isEmpty()) {
            queryWrapper.le(Expense::getCreateTime, endDate + " 23:59:59");
        }
        if (departmentId != null) {
            queryWrapper.eq(Expense::getDepartmentId, departmentId);
        }

        queryWrapper.orderByDesc(Expense::getCreateTime);
        IPage<Expense> expensePage = expenseMapper.selectPage(page, queryWrapper);

        return expensePage.convert(expense -> {
            ExpenseResponse response = buildExpenseResponse(expense);
            LambdaQueryWrapper<ExpenseDetail> detailWrapper = new LambdaQueryWrapper<>();
            detailWrapper.eq(ExpenseDetail::getExpenseId, expense.getId());
            if (expenseType != null && !expenseType.isEmpty()) {
                detailWrapper.eq(ExpenseDetail::getExpenseType, expenseType);
            }
            List<ExpenseDetail> details = expenseDetailMapper.selectList(detailWrapper);
            response.setDetails(CollectionUtils.isNotEmpty(details) ? toDetailResponses(details) : Collections.emptyList());
            response.setAuditHits(Collections.emptyList());
            return response;
        });
    }

    @Override
    public ExpenseResponse getExpenseDetail(Long expenseId, Long currentUserId, boolean isAdmin) {
        if (expenseId == null) {
            throw new ExpenseException(MessageConstant.EXPENSE_ID_NOT_NULL);
        }
        Expense expense = expenseMapper.selectById(expenseId);
        if (expense == null) {
            throw new ExpenseException(MessageConstant.EXPENSE_NOT_FOUND);
        }
        assertCanAccessExpense(expense, currentUserId, isAdmin);

        ExpenseResponse response = buildExpenseResponse(expense);
        LambdaQueryWrapper<ExpenseDetail> detailWrapper = new LambdaQueryWrapper<>();
        detailWrapper.eq(ExpenseDetail::getExpenseId, expenseId)
                .orderByDesc(ExpenseDetail::getExpenseDate);
        List<ExpenseDetail> details = expenseDetailMapper.selectList(detailWrapper);
        response.setDetails(CollectionUtils.isNotEmpty(details) ? toDetailResponses(details) : Collections.emptyList());

        if (expense.getCurrentAuditBatchNo() != null && !expense.getCurrentAuditBatchNo().trim().isEmpty()) {
            AuditSummaryVO auditSummary = expenseAuditService.getLatestAuditSummary(expenseId);
            response.setAuditHits(auditSummary.getHits());
        } else {
            response.setAuditHits(Collections.emptyList());
        }

        return response;
    }

    @Override
    @Transactional
    public ExpenseResponse updateExpense(Long expenseId,
                                         ExpenseCreateRequest request,
                                         Long currentUserId,
                                         boolean isAdmin) {
        Expense expense = expenseMapper.selectById(expenseId);
        if (expense == null) {
            throw new RuntimeException(MessageConstant.EXPENSE_NOT_FOUND);
        }

        assertCanAccessExpense(expense, currentUserId, isAdmin);
        if (expense.getStatus() == null || expense.getStatus() != 0) {
            throw new RuntimeException(MessageConstant.EXPENSE_STATUS_INVALID_FOR_UPDATE);
        }

        validateExpenseRequest(request);

        applyRequestToExpense(expense, request);
        resetSubmissionState(expense);
        expense.setStatus(0);
        expenseMapper.updateById(expense);
        replaceExpenseDetails(expenseId, request);

        if (isSubmitRequest(request)) {
            handleSubmitFlow(expenseId);
        }

        return getExpenseDetail(expenseId, currentUserId, isAdmin);
    }

    @Override
    @Transactional
    public void deleteExpense(Long expenseId, Long currentUserId, boolean isAdmin) {
        Expense expense = expenseMapper.selectById(expenseId);
        if (expense == null) {
            throw new RuntimeException(MessageConstant.EXPENSE_NOT_FOUND);
        }

        assertCanAccessExpense(expense, currentUserId, isAdmin);
        if (expense.getStatus() == null || expense.getStatus() != 0) {
            throw new RuntimeException(MessageConstant.EXPENSE_STATUS_INVALID_FOR_DELETE);
        }

        LambdaQueryWrapper<ExpenseDetail> detailWrapper = new LambdaQueryWrapper<>();
        detailWrapper.eq(ExpenseDetail::getExpenseId, expenseId);
        expenseDetailMapper.delete(detailWrapper);
        expenseMapper.deleteById(expenseId);
    }

    @Override
    public void withdrawExpense(Long expenseId, Long currentUserId, boolean isAdmin) {
        Expense expense = expenseMapper.selectById(expenseId);
        if (expense == null) {
            throw new RuntimeException(MessageConstant.EXPENSE_NOT_FOUND);
        }

        assertCanAccessExpense(expense, currentUserId, isAdmin);
        if (expense.getStatus() == null || (expense.getStatus() != 1 && expense.getStatus() != 2)) {
            throw new RuntimeException(MessageConstant.EXPENSE_STATUS_INVALID_FOR_WITHDRAW);
        }

        expense.setStatus(5);
        expenseMapper.updateById(expense);
    }

    private void handleSubmitFlow(Long expenseId) {
        // 提交流程分为五步：
        // 1. 执行智能审核
        // 2. 命中阻断规则则保留草稿
        // 3. 未阻断则自动匹配流程
        // 4. 未匹配到流程则继续保留草稿
        // 5. 匹配成功后启动审批流
        AuditSummaryVO auditSummary = expenseAuditService.auditOnSubmit(expenseId);
        Expense latestExpense = expenseMapper.selectById(expenseId);

        if (auditSummary.isBlocked()) {
            // 表单数据保留，但当前单据不允许进入审批流。
            Expense updateExpense = new Expense();
            updateExpense.setId(expenseId);
            updateExpense.setStatus(0);
            updateExpense.setWorkflowId(null);
            updateExpense.setMatchedWorkflowRuleId(null);
            updateExpense.setCurrentApproverId(null);
            updateExpense.setCurrentApproverName(null);
            updateExpense.setSubmitTime(null);
            expenseMapper.updateById(updateExpense);
            return;
        }

        WorkflowMatchResultVO matchResult = workflowMatchService.matchExpenseWorkflow(latestExpense);
        if (!matchResult.isMatched()) {
            // 流程未匹配时按“暂不能提交”处理，而不是按保存失败处理。
            Expense updateExpense = new Expense();
            updateExpense.setId(expenseId);
            updateExpense.setStatus(0);
            updateExpense.setWorkflowId(null);
            updateExpense.setMatchedWorkflowRuleId(null);
            updateExpense.setCurrentApproverId(null);
            updateExpense.setCurrentApproverName(null);
            updateExpense.setSubmitTime(null);
            expenseMapper.updateById(updateExpense);
            return;
        }

        Expense updateExpense = new Expense();
        updateExpense.setId(expenseId);
        updateExpense.setWorkflowId(matchResult.getWorkflowId());
        updateExpense.setMatchedWorkflowRuleId(matchResult.getRuleId());
        updateExpense.setStatus(1);
        updateExpense.setSubmitTime(LocalDateTime.now());
        expenseMapper.updateById(updateExpense);

        workflowEngineService.startInstance(matchResult.getWorkflowId(), expenseId, null);
    }

    // 这里同时校验表单完整性和业务规则，例如明细汇总一致性，
    // 因此放在应用服务层统一处理。
    private void validateExpenseRequest(ExpenseCreateRequest request) {
        if (request == null) {
            throw new RuntimeException(MessageConstant.EXPENSE_REQUEST_NOT_NULL);
        }
        if (!hasText(request.getCategoryCode())) {
            throw new RuntimeException(MessageConstant.EXPENSE_CATEGORY_NOT_NULL);
        }
        if (!hasText(request.getReason())) {
            throw new RuntimeException(MessageConstant.EXPENSE_DESCRIPTION_NOT_NULL);
        }
        if (request.getDetails() == null || request.getDetails().isEmpty()) {
            throw new RuntimeException(MessageConstant.EXPENSE_DETAIL_NOT_EMPTY);
        }

        BigDecimal detailTotal = BigDecimal.ZERO;
        for (ExpenseCreateRequest.ExpenseDetailRequest detail : request.getDetails()) {
            if (!hasText(detail.getExpenseType())) {
                throw new RuntimeException(MessageConstant.EXPENSE_DETAIL_TYPE_NOT_NULL);
            }
            if (detail.getAmount() == null || detail.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
                throw new RuntimeException(MessageConstant.EXPENSE_DETAIL_AMOUNT_INVALID);
            }
            if (!hasText(detail.getExpenseDate())) {
                throw new RuntimeException(MessageConstant.EXPENSE_DETAIL_DATE_NOT_NULL);
            }
            parseExpenseDate(detail.getExpenseDate());
            detailTotal = detailTotal.add(detail.getAmount());
        }

        if (detailTotal.compareTo(BigDecimal.ZERO) <= 0) {
            throw new RuntimeException(MessageConstant.EXPENSE_TOTAL_AMOUNT_INVALID);
        }
        if (request.getTotalAmount() != null && request.getTotalAmount().compareTo(detailTotal) != 0) {
            throw new RuntimeException(MessageConstant.EXPENSE_TOTAL_AMOUNT_MISMATCH);
        }
    }

    // 这里负责规范化报销单头部字段。
    // 明细行仍然是审核和金额汇总的真实来源。
    private void applyRequestToExpense(Expense expense, ExpenseCreateRequest request) {
        expense.setCategoryCode(request.getCategoryCode().trim());
        expense.setCategoryName(resolveCategoryName(request));
        expense.setReason(request.getReason().trim());
        expense.setTotalAmount(calculateTotalAmount(request));
    }

    // 只要用户编辑了草稿，就视为之前的审核和流程状态失效。
    // 重新提交时必须从干净状态重新计算。
    private void resetSubmissionState(Expense expense) {
        expense.setWorkflowId(null);
        expense.setMatchedWorkflowRuleId(null);
        expense.setCurrentApproverId(null);
        expense.setCurrentApproverName(null);
        expense.setCurrentAuditBatchNo(null);
        expense.setAuditStatus("PASS");
        expense.setRiskScore(0);
        expense.setRiskLevel("LOW");
        expense.setAuditSuggestion("PASS");
        expense.setAuditBlocked(0);
        expense.setReasonsSummary(null);
        expense.setLastAuditTime(null);
        expense.setSubmitTime(null);
        expense.setCompleteTime(null);
    }

    private String resolveCategoryName(ExpenseCreateRequest request) {
        if (hasText(request.getCategoryName())) {
            return request.getCategoryName().trim();
        }
        return request.getCategoryCode().trim();
    }

    private BigDecimal calculateTotalAmount(ExpenseCreateRequest request) {
        BigDecimal total = BigDecimal.ZERO;
        if (request.getDetails() != null) {
            for (ExpenseCreateRequest.ExpenseDetailRequest detail : request.getDetails()) {
                if (detail.getAmount() != null) {
                    total = total.add(detail.getAmount());
                }
            }
        }
        return total;
    }

    private void assertCanAccessExpense(Expense expense, Long currentUserId, boolean isAdmin) {
        if (!isAdmin && !expense.getApplicantId().equals(currentUserId)) {
            throw new RuntimeException(MessageConstant.EXPENSE_PERMISSION_DENIED);
        }
    }

    // 草稿编辑采用整批替换明细的方式。
    // 这样比按差异更新更简单，也更容易保持聚合内部一致性。
    private void replaceExpenseDetails(Long expenseId, ExpenseCreateRequest request) {
        LambdaQueryWrapper<ExpenseDetail> deleteWrapper = new LambdaQueryWrapper<>();
        deleteWrapper.eq(ExpenseDetail::getExpenseId, expenseId);
        expenseDetailMapper.delete(deleteWrapper);

        List<ExpenseDetail> details = request.getDetails().stream().map(detailRequest -> {
            ExpenseDetail detail = new ExpenseDetail();
            detail.setExpenseId(expenseId);
            detail.setExpenseType(detailRequest.getExpenseType());
            detail.setAmount(detailRequest.getAmount());
            detail.setExpenseDate(parseExpenseDate(detailRequest.getExpenseDate()));
            detail.setDescription(detailRequest.getDescription());
            detail.setAttachmentPath(detailRequest.getAttachmentPath());
            return detail;
        }).collect(Collectors.toList());

        for (ExpenseDetail detail : details) {
            expenseDetailMapper.insert(detail);
        }
    }

    private List<ExpenseResponse.ExpenseDetailResponse> toDetailResponses(List<ExpenseDetail> details) {
        return details.stream().map(detail -> {
            ExpenseResponse.ExpenseDetailResponse detailResponse = new ExpenseResponse.ExpenseDetailResponse();
            BeanUtils.copyProperties(detail, detailResponse);
            return detailResponse;
        }).collect(Collectors.toList());
    }

    private LocalDateTime parseExpenseDate(String rawDate) {
        try {
            return LocalDate.parse(rawDate, DateTimeFormatter.ofPattern("yyyy-MM-dd")).atStartOfDay();
        } catch (DateTimeParseException e) {
            throw new RuntimeException(MessageConstant.EXPENSE_DETAIL_DATE_FORMAT_INVALID);
        }
    }

    private boolean hasText(String value) {
        return value != null && !value.trim().isEmpty();
    }

    private boolean isSubmitRequest(ExpenseCreateRequest request) {
        return request.getStatus() != null && request.getStatus() == 1;
    }

    private String generateExpenseNo() {
        String date = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        String randomNumbers = RandomUtil.randomNumbers(6);
        return "EXP" + date + randomNumbers;
    }

    // 返回对象是给前端展示用的读模型，
    // 会把报销头信息、流程展示信息和审核提示统一组装好。
    private ExpenseResponse buildExpenseResponse(Expense expense) {
        ExpenseResponse response = new ExpenseResponse();
        BeanUtils.copyProperties(expense, response);
        response.setStatusDesc(getStatusDesc(expense.getStatus()));

        if (expense.getWorkflowId() != null) {
            Workflow workflow = workflowMapper.selectById(expense.getWorkflowId());
            if (workflow != null) {
                response.setWorkflowName(workflow.getName());
            }
        }

        response.setWorkflowMatchMessage(resolveWorkflowMatchMessage(expense));
        return response;
    }

    private String resolveWorkflowMatchMessage(Expense expense) {
        if (expense.getStatus() != null && expense.getStatus() == 0) {
            if (expense.getAuditBlocked() != null && expense.getAuditBlocked() == 1) {
                return "当前单据已被智能审核拦截，请修改后重新提交";
            }
            if (expense.getCurrentAuditBatchNo() != null && expense.getWorkflowId() == null) {
                return "当前单据未匹配到审批流程，请联系管理员";
            }
            return "提交后系统将自动匹配审批流程";
        }
        if (expense.getWorkflowId() != null) {
            return "系统已自动匹配审批流程";
        }
        return "";
    }

    private String getStatusDesc(Integer status) {
        if (status == null) {
            return "未知状态";
        }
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
                return "未知状态";
        }
    }
}
