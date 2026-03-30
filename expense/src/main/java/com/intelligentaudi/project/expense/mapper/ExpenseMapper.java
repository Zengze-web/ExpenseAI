package com.intelligentaudi.project.expense.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.intelligentaudi.project.expense.entity.Expense;
import org.apache.ibatis.annotations.Mapper;

/**
 * 报销单Mapper接口
 */
@Mapper

public interface ExpenseMapper extends BaseMapper<Expense> {
    
    // 后续可添加自定义查询方法
    
}
