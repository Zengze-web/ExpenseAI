package com.intelligentaudi.project.expense.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.intelligentaudi.project.expense.entity.Workflow;
import org.apache.ibatis.annotations.Mapper;

/**
 * 工作流Mapper接口
 */
@Mapper

public interface WorkflowMapper extends BaseMapper<Workflow> {
    
    // 后续可添加自定义查询方法
    
}
