package com.intelligentaudi.project.expense.service;

import com.intelligentaudi.project.common.dto.ResponseResult;
import org.springframework.stereotype.Service;

import java.time.LocalDate;

/**
 * 统计服务接口
 */


public interface StatisticsService {

    /**
     * 获取费用统计数据
     */
    ResponseResult getExpenseStats();

    /**
     * 获取审批统计数据
     */
    ResponseResult getApprovalStats();

    /**
     * 获取费用趋势数据
     */
    ResponseResult getExpenseTrend(LocalDate startDate, LocalDate endDate);

    /**
     * 获取审批效率数据
     */
    ResponseResult getApprovalEfficiency();

}
