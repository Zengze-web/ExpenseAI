package com.intelligentaudi.project.expense.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 报销明细实体类
 */
@Data
@TableName("expense_detail")
public class ExpenseDetail implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    /**
     * 明细ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /**
     * 报销单ID
     */
    private Long expenseId;
    
    /**
     * 费用类型（交通费、餐饮费、住宿费等）
     */
    private String expenseType;
    
    /**
     * 金额
     */
    private BigDecimal amount;
    
    /**
     * 发生日期
     */
    private LocalDateTime expenseDate;
    
    /**
     * 描述
     */
    private String description;
    
    /**
     * 附件路径
     */
    private String attachmentPath;
    
    /**
     * 创建时间
     */
    private LocalDateTime createTime;
    
    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
    
}
