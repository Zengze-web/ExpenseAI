package com.intelligentaudi.project.expense.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.intelligentaudi.project.expense.entity.ExpenseWorkflow;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * 报销单工作流实例Mapper接口
 */
@Mapper

public interface ExpenseWorkflowMapper extends BaseMapper<ExpenseWorkflow> {
    
    /**
     * 根据报销单ID获取工作流实例
     */
    @Select("SELECT * FROM expense_workflow WHERE expense_id = #{expenseId}")
    ExpenseWorkflow selectByExpenseId(@Param("expenseId") Long expenseId);
    
    /**
     * 根据工作流ID和状态获取实例数量
     */
    @Select("SELECT COUNT(*) FROM expense_workflow WHERE workflow_id = #{workflowId} AND status = #{status}")
    Integer countByWorkflowIdAndStatus(@Param("workflowId") Long workflowId, @Param("status") Integer status);
    
}
