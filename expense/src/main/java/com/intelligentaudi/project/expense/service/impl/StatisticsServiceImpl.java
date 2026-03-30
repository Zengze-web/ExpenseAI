package com.intelligentaudi.project.expense.service.impl;

import com.intelligentaudi.project.common.dto.ResponseResult;
import com.intelligentaudi.project.expense.mapper.StatisticsMapper;
import com.intelligentaudi.project.expense.service.StatisticsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class StatisticsServiceImpl implements StatisticsService {

    @Autowired
    private StatisticsMapper statisticsMapper;

    @Override
    public ResponseResult getExpenseStats() {
        Map<String, Object> stats = statisticsMapper.getExpenseStats();
        if (stats == null) {
            stats = new HashMap<>();
            stats.put("totalAmount", 0);
            stats.put("approvedAmount", 0);
            stats.put("pendingAmount", 0);
        }
        return ResponseResult.success(stats);
    }

    @Override
    public ResponseResult getApprovalStats() {
        Map<String, Object> stats = statisticsMapper.getApprovalStats();
        if (stats == null) {
            stats = new HashMap<>();
            stats.put("totalTasks", 0);
            stats.put("approvedTasks", 0);
            stats.put("rejectedTasks", 0);
        }
        return ResponseResult.success(stats);
    }

    @Override
    public ResponseResult getExpenseTrend(LocalDate startDate, LocalDate endDate) {
        LocalDate end = endDate == null ? LocalDate.now() : endDate;
        LocalDate start = startDate == null ? end.minusMonths(5).withDayOfMonth(1) : startDate.withDayOfMonth(1);
        LocalDate endExclusive = end.plusDays(1);

        List<Map<String, Object>> raw = statisticsMapper.getExpenseTrend(start.atStartOfDay(), endExclusive.atStartOfDay());
        Map<String, Map<String, Object>> byMonth = raw.stream()
                .collect(Collectors.toMap(v -> String.valueOf(v.get("month")), v -> v, (a, b) -> a));

        List<Map<String, Object>> trendData = new ArrayList<>();
        YearMonth cursor = YearMonth.from(start);
        YearMonth last = YearMonth.from(end);
        while (!cursor.isAfter(last)) {
            String month = cursor.toString();
            Map<String, Object> value = byMonth.get(month);
            Map<String, Object> item = new HashMap<>();
            item.put("month", month);
            item.put("amount", value == null ? 0 : value.get("amount"));
            item.put("count", value == null ? 0 : value.get("count"));
            trendData.add(item);
            cursor = cursor.plusMonths(1);
        }

        return ResponseResult.success(trendData);
    }

    @Override
    public ResponseResult getApprovalEfficiency() {
        LocalDate today = LocalDate.now();
        LocalDate start = today.minusMonths(5).withDayOfMonth(1);
        LocalDate endExclusive = today.plusDays(1);

        List<Map<String, Object>> raw = statisticsMapper.getApprovalEfficiency(start.atStartOfDay(), endExclusive.atStartOfDay());
        Map<String, Map<String, Object>> byMonth = raw.stream()
                .collect(Collectors.toMap(v -> String.valueOf(v.get("month")), v -> v, (a, b) -> a));

        List<Map<String, Object>> efficiencyData = new ArrayList<>();
        YearMonth cursor = YearMonth.from(start);
        YearMonth last = YearMonth.from(today);
        while (!cursor.isAfter(last)) {
            String month = cursor.toString();
            Map<String, Object> value = byMonth.get(month);
            Map<String, Object> item = new HashMap<>();
            item.put("month", month);
            item.put("averageTime", value == null ? 0 : value.get("averageTime"));
            item.put("count", value == null ? 0 : value.get("count"));
            efficiencyData.add(item);
            cursor = cursor.plusMonths(1);
        }

        return ResponseResult.success(efficiencyData);
    }
}