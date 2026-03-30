package com.intelligentaudi.project.expense.controller;

import com.intelligentaudi.project.common.dto.ResponseResult;
import com.intelligentaudi.project.expense.service.StatisticsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

/**
 * 统计分析控制器。
 *
 * <p>提供报销统计、审批统计、趋势统计和审批效率统计接口。</p>
 */
@RestController
@RequestMapping("/statistics")
public class StatisticsController {

    @Autowired
    private StatisticsService statisticsService;

    /**
     * 获取报销统计数据。
     *
     * @return 报销统计结果
     */
    @GetMapping("/expense")
    public ResponseResult getExpenseStats() {
        return statisticsService.getExpenseStats();
    }

    /**
     * 获取审批统计数据。
     *
     * @return 审批统计结果
     */
    @GetMapping("/approval")
    public ResponseResult getApprovalStats() {
        return statisticsService.getApprovalStats();
    }

    /**
     * 获取报销趋势数据。
     *
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 趋势统计结果
     */
    @GetMapping("/expense/trend")
    public ResponseResult getExpenseTrend(
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        return statisticsService.getExpenseTrend(startDate, endDate);
    }

    /**
     * 获取审批效率数据。
     *
     * @return 审批效率统计结果
     */
    @GetMapping("/approval/efficiency")
    public ResponseResult getApprovalEfficiency() {
        return statisticsService.getApprovalEfficiency();
    }
}
