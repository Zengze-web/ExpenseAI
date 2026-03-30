package com.intelligentaudi.project.expense.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@TableName("audit_log")
public class AuditLog implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;
    private Long expenseId;
    private String auditBatchNo;
    private String auditType;
    private String auditStatus;
    private Integer riskScore;
    private String riskLevel;
    private String suggestion;
    private String reasonsSummary;
    private Long auditorId;
    private String auditorName;
    private LocalDateTime auditTime;
    private String auditContent;
    private LocalDateTime createTime;
}
