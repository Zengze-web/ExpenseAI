package com.intelligentaudi.project.expense.dto;

import lombok.Data;
import com.intelligentaudi.project.expense.vo.AuditHitVO;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 报销单响应对象。
 */
@Data
public class ExpenseResponse {
    private Long id;
    private String expenseNo;
    private Long applicantId;
    private String applicantName;
    private Long departmentId;
    private String departmentName;
    private String categoryCode;
    private String categoryName;
    private BigDecimal totalAmount;
    private String reason;
    private Integer status;
    private String statusDesc;
    private Long currentApproverId;
    private String currentApproverName;
    private Long workflowId;
    private String workflowName;
    private Long matchedWorkflowRuleId;
    private String auditStatus;
    private String currentAuditBatchNo;
    private Integer riskScore;
    private String riskLevel;
    private String auditSuggestion;
    private Integer auditBlocked;
    private String reasonsSummary;
    private String workflowMatchMessage;
    private LocalDateTime lastAuditTime;
    private LocalDateTime submitTime;
    private LocalDateTime completeTime;
    private LocalDateTime createTime;
    private List<ExpenseDetailResponse> details;
    private List<AuditHitVO> auditHits;

    @Data
    public static class ExpenseDetailResponse {
        private Long id;
        private String expenseType;
        private BigDecimal amount;
        private LocalDateTime expenseDate;
        private String description;
        private String attachmentPath;
    }
}
