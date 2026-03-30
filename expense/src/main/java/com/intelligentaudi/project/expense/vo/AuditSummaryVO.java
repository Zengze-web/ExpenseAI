package com.intelligentaudi.project.expense.vo;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class AuditSummaryVO {
    private String auditBatchNo;
    private String auditStatus;
    private Integer riskScore;
    private String riskLevel;
    private String suggestion;
    private String reasonsSummary;
    private boolean blocked;
    private List<AuditHitVO> hits = new ArrayList<>();
}
