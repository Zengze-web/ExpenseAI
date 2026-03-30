package com.intelligentaudi.project.expense.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * 报销单新增或更新请求。
 */
@Data
public class ExpenseCreateRequest {

    /**
     * 报销种类编码。
     */
    private String categoryCode;

    /**
     * 报销种类名称。
     */
    private String categoryName;

    /**
     * 详情事由描述或补充说明。
     */
    private String reason;

    /**
     * 报销单总金额。
     */
    private BigDecimal totalAmount;

    /**
     * 报销明细列表。
     */
    private List<ExpenseDetailRequest> details;

    /**
     * 工作流ID。
     *
     * <p>当前由系统自动匹配，前端普通用户不再主动选择。</p>
     */
    private Long workflowId;

    /**
     * 报销单状态：0-草稿，1-提交审批。
     */
    private Integer status;

    @Data
    public static class ExpenseDetailRequest {
        private String expenseType;
        private BigDecimal amount;
        private String expenseDate;
        private String description;
        private String attachmentPath;
    }
}
