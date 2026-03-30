package com.intelligentaudi.project.expense.config;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.intelligentaudi.project.system.entity.Department;
import com.intelligentaudi.project.expense.entity.Expense;
import com.intelligentaudi.project.system.entity.User;
import com.intelligentaudi.project.expense.entity.Workflow;
import com.intelligentaudi.project.system.mapper.DepartmentMapper;
import com.intelligentaudi.project.expense.mapper.ExpenseMapper;
import com.intelligentaudi.project.system.mapper.UserMapper;
import com.intelligentaudi.project.expense.mapper.WorkflowMapper;
import com.intelligentaudi.project.common.utils.PasswordUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

@Component
public class SampleDataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(SampleDataInitializer.class);

    private final DepartmentMapper departmentMapper;
    private final UserMapper userMapper;
    private final WorkflowMapper workflowMapper;
    private final ExpenseMapper expenseMapper;
    private final PasswordUtils passwordUtils;

    public SampleDataInitializer(DepartmentMapper departmentMapper,
                                 UserMapper userMapper,
                                 WorkflowMapper workflowMapper,
                                 ExpenseMapper expenseMapper,
                                 PasswordUtils passwordUtils) {
        this.departmentMapper = departmentMapper;
        this.userMapper = userMapper;
        this.workflowMapper = workflowMapper;
        this.expenseMapper = expenseMapper;
        this.passwordUtils = passwordUtils;
    }

    @Override
    public void run(String... args) {
        Department tech = ensureDepartment("技术部", "系统研发部门");
        Department finance = ensureDepartment("财务部", "财务管理部门");

        User admin = ensureUser("admin", "系统管理员", "admin", tech.getId(), "管理员");
        ensureUser("lisi", "李四", "finance", finance.getId(), "财务专员");

        Workflow workflow = ensureWorkflow("标准报销流程", "expense", "默认报销审批流程");

        int inserted = ensureRecentSixMonthExpenseTrend(admin, tech, workflow);
        if (inserted > 0) {
            log.info("Inserted {} sample expense rows for monthly trend backfill.", inserted);
        }
    }

    private int ensureRecentSixMonthExpenseTrend(User applicant, Department department, Workflow workflow) {
        int inserted = 0;
        LocalDate today = LocalDate.now();
        YearMonth current = YearMonth.from(today);

        for (int offset = 5; offset >= 0; offset--) {
            YearMonth target = current.minusMonths(offset);
            LocalDateTime monthStart = target.atDay(1).atStartOfDay();
            LocalDateTime monthEnd = target.plusMonths(1).atDay(1).atStartOfDay();

            QueryWrapper<Expense> existsWrapper = new QueryWrapper<>();
            existsWrapper.ge("create_time", monthStart).lt("create_time", monthEnd);
            Long count = expenseMapper.selectCount(existsWrapper);
            if (count != null && count > 0) {
                continue;
            }

            Expense expense = new Expense();
            LocalDateTime createdAt = monthStart.plusDays(5).plusHours(10);
            String suffix = String.valueOf(ThreadLocalRandom.current().nextInt(1000, 9999));
            expense.setExpenseNo("AUTO" + target.toString().replace("-", "") + suffix);
            expense.setApplicantId(applicant.getId());
            expense.setApplicantName(applicant.getName());
            expense.setDepartmentId(department.getId());
            expense.setDepartmentName(department.getName());
            expense.setTotalAmount(BigDecimal.valueOf(ThreadLocalRandom.current().nextDouble(300, 2800)));
            expense.setReason("趋势图补充样例数据");
            expense.setStatus(3);
            expense.setWorkflowId(workflow.getId());
            expense.setSubmitTime(createdAt.plusHours(2));
            expense.setCompleteTime(createdAt.plusDays(1));
            expense.setCreateTime(createdAt);
            expense.setUpdateTime(createdAt.plusDays(1));
            expenseMapper.insert(expense);
            inserted++;
        }
        return inserted;
    }

    private Department ensureDepartment(String name, String description) {
        QueryWrapper<Department> query = new QueryWrapper<>();
        query.eq("name", name);
        List<Department> existing = departmentMapper.selectList(query);
        if (existing != null && !existing.isEmpty()) {
            return existing.get(0);
        }

        Department department = new Department();
        department.setName(name);
        department.setDescription(description);
        department.setLevel(1);
        department.setCreateTime(LocalDateTime.now());
        department.setUpdateTime(LocalDateTime.now());
        departmentMapper.insert(department);
        return department;
    }

    private User ensureUser(String username, String name, String role, Long departmentId, String position) {
        QueryWrapper<User> query = new QueryWrapper<>();
        query.eq("username", username);
        List<User> existing = userMapper.selectList(query);
        if (existing != null && !existing.isEmpty()) {
            return existing.get(0);
        }

        User user = new User();
        user.setUsername(username);
        user.setPassword(passwordUtils.encryptPassword("123456"));
        user.setName(name);
        user.setDepartmentId(departmentId);
        user.setPosition(position);
        user.setPhone("13800000000");
        user.setEmail(username + "@example.com");
        user.setRole(role);
        user.setStatus(1);
        user.setCreateTime(LocalDateTime.now());
        user.setUpdateTime(LocalDateTime.now());
        userMapper.insert(user);
        return user;
    }

    private Workflow ensureWorkflow(String name, String type, String description) {
        QueryWrapper<Workflow> query = new QueryWrapper<>();
        query.eq("workflow_name", name);
        List<Workflow> existing = workflowMapper.selectList(query);
        if (existing != null && !existing.isEmpty()) {
            return existing.get(0);
        }

        Workflow workflow = new Workflow();
        workflow.setName(name);
        workflow.setType(type);
        workflow.setDescription(description);
        workflow.setStatus(1);
        workflow.setCreateTime(LocalDateTime.now());
        workflow.setUpdateTime(LocalDateTime.now());
        workflowMapper.insert(workflow);
        return workflow;
    }
}
