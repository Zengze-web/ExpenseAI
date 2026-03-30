package com.intelligentaudi.project.expense.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Mapper
public interface StatisticsMapper {

    @Select("SELECT " +
            "IFNULL(SUM(total_amount), 0) AS totalAmount, " +
            "IFNULL(SUM(CASE WHEN status = 3 THEN total_amount ELSE 0 END), 0) AS approvedAmount, " +
            "IFNULL(SUM(CASE WHEN status IN (1, 2) THEN total_amount ELSE 0 END), 0) AS pendingAmount " +
            "FROM expense")
    Map<String, Object> getExpenseStats();

    @Select("SELECT " +
            "COUNT(*) AS totalTasks, " +
            "SUM(CASE WHEN result = 1 THEN 1 ELSE 0 END) AS approvedTasks, " +
            "SUM(CASE WHEN result = 2 THEN 1 ELSE 0 END) AS rejectedTasks " +
            "FROM approval_record")
    Map<String, Object> getApprovalStats();

    @Select("SELECT DATE_FORMAT(create_time, '%Y-%m') AS month, " +
            "IFNULL(SUM(total_amount), 0) AS amount, " +
            "COUNT(*) AS count " +
            "FROM expense " +
            "WHERE create_time >= #{start} AND create_time < #{end} " +
            "GROUP BY DATE_FORMAT(create_time, '%Y-%m') " +
            "ORDER BY month")
    List<Map<String, Object>> getExpenseTrend(@Param("start") LocalDateTime start,
                                              @Param("end") LocalDateTime end);

    @Select("SELECT DATE_FORMAT(complete_time, '%Y-%m') AS month, " +
            "ROUND(AVG(TIMESTAMPDIFF(HOUR, submit_time, complete_time)) / 24, 2) AS averageTime, " +
            "COUNT(*) AS count " +
            "FROM expense " +
            "WHERE submit_time IS NOT NULL " +
            "AND complete_time IS NOT NULL " +
            "AND complete_time >= #{start} AND complete_time < #{end} " +
            "GROUP BY DATE_FORMAT(complete_time, '%Y-%m') " +
            "ORDER BY month")
    List<Map<String, Object>> getApprovalEfficiency(@Param("start") LocalDateTime start,
                                                    @Param("end") LocalDateTime end);
}
