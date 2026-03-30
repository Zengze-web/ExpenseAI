package com.intelligentaudi.project.expense.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@TableName("audit_result")
public class AuditResult implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;
    private Long expenseId;
    private Long ruleId;
    private String auditBatchNo;
    private String ruleCode;
    private String ruleName;
    private String severity;
    private Integer auditResult;
    private Integer scoreContribution;
    private String auditMessage;
    private Long relatedExpenseId;
    private Double similarityScore;
    private String evidenceJson;
    private LocalDateTime createTime;
}
