package com.intelligentaudi.project.expense.vo;

import lombok.Data;

@Data
public class WorkflowMatchResultVO {
    private boolean matched;
    private Long workflowId;
    private String workflowName;
    private Long ruleId;
    private String ruleName;
    private String message;
}
