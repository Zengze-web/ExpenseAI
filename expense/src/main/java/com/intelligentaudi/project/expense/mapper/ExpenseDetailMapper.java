package com.intelligentaudi.project.expense.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.intelligentaudi.project.expense.entity.ExpenseDetail;
import org.apache.ibatis.annotations.Mapper;

/**
 * 报销明细Mapper接口
 */
@Mapper
public interface ExpenseDetailMapper extends BaseMapper<ExpenseDetail> {
    
    // 后续可添加自定义查询方法
    
}
