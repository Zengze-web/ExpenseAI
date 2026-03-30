package com.intelligentaudi.project.expense.vo;

import lombok.Data;

@Data
public class AuditHitVO {
    private Long ruleId;
    private String ruleCode;
    private String ruleName;
    private String severity;
    private Integer auditResult;
    private Integer scoreContribution;
    private String message;
    private Long relatedExpenseId;
    private Double similarityScore;
    private String evidenceJson;
}
