package com.intelligentaudi.project.expense.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 报销单聚合根。
 */
@Data
@TableName("expense")
public class Expense implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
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
    private Long currentApproverId;
    private String currentApproverName;
    private Long workflowId;
    private Long matchedWorkflowRuleId;
    private String auditStatus;
    private String currentAuditBatchNo;
    private Integer riskScore;
    private String riskLevel;
    private String auditSuggestion;
    private Integer auditBlocked;
    private String reasonsSummary;
    private LocalDateTime lastAuditTime;
    private LocalDateTime submitTime;
    private LocalDateTime completeTime;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
