package com.intelligentaudi.project.expense.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("workflow_match_rule")
public class WorkflowMatchRule implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;
    private String ruleName;
    private Long workflowId;
    private String workflowType;
    private String categoryCode;
    private Long departmentId;
    private BigDecimal minAmount;
    private BigDecimal maxAmount;
    private String riskLevel;
    private Integer priority;
    private Integer status;
    private String description;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
