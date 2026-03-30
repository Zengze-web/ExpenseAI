package com.intelligentaudi.project.expense.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.intelligentaudi.project.expense.entity.ApprovalRecord;
import org.apache.ibatis.annotations.Mapper;

/**
 * 审批记录Mapper接口
 */
@Mapper
public interface ApprovalRecordMapper extends BaseMapper<ApprovalRecord> {
    
    // 后续可添加自定义查询方法
    
}
