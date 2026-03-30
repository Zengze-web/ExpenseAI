-- Insert necessary related data

-- Insert department data (ignore duplicates)
INSERT IGNORE INTO department (id, name, leader_id, parent_id, level, description)
VALUES
    (101, 'R&D Department', NULL, NULL, 1, 'Research and Development Department'),
    (102, 'Finance Department', NULL, NULL, 1, 'Finance Department'),
    (103, 'Marketing Department', NULL, NULL, 1, 'Marketing Department');

-- Insert user data (ignore duplicates)
INSERT IGNORE INTO user (id, username, password, name, department_id, position, phone, email, status)
VALUES
    (1002, 'lisi', '123456', 'Li Si', 102, 'Finance Specialist', '13800138002', 'lisi@example.com', 1),
    (1003, 'zhaoliu', '123456', 'Zhao Liu', 101, 'Developer', '13800138003', 'zhaoliu@example.com', 1),
    (1004, 'sunba', '123456', 'Sun Ba', 103, 'Marketing Specialist', '13800138004', 'sunba@example.com', 1),
    (1005, 'zhoujiu', '123456', 'Zhou Jiu', 102, 'Finance Specialist', '13800138005', 'zhoujiu@example.com', 1),
    (2001, 'wangwu', '123456', 'Wang Wu', 102, 'Finance Manager', '13800138006', 'wangwu@example.com', 1),
    (2002, 'qianqi', '123456', 'Qian Qi', 101, 'R&D Manager', '13800138007', 'qianqi@example.com', 1);

-- Insert workflow data (ignore duplicates)
INSERT IGNORE INTO workflow (id, workflow_name, workflow_type, description, status)
VALUES
    (5001, 'Normal Expense Approval', 'expense', 'Normal expense approval process', 1),
    (5002, 'R&D Department Expense', 'expense', 'R&D department expense process', 1),
    (5003, 'Marketing Department Expense', 'expense', 'Marketing department expense process', 1),
    (5004, 'Finance Department Expense', 'expense', 'Finance department expense process', 1);

-- Insert expense data (ignore duplicates)
INSERT IGNORE INTO expense 
 (expense_no, applicant_id, applicant_name, department_id, department_name, 
  total_amount, reason, status, current_approver_id, current_approver_name, 
  workflow_id, submit_time, complete_time, create_time, update_time) 
 values 
     ('BX20260303004', 1004, 'Sun Ba', 103, 'Marketing Department', 4500.00, '2026 Q1 Marketing Campaign Expense', 3, NULL, NULL, 5003, 
      '2026-02-28 10:00:00', '2026-03-01 17:20:00', NOW(), NOW()), 
 
     ('BX20260303002', 1002, 'Li Si', 102, 'Finance Department', 856.00, 'Office Equipment Purchase (Printer + Paper)', 1, 2001, 'Wang Wu', 5001, 
      '2026-03-01 09:30:00', NULL, NOW(), NOW()), 
 
     ('BX20260303003', 1003, 'Zhao Liu', 101, 'R&D Department', 2560.80, 'Technical Seminar Expense (Registration + Transportation)', 2, 2002, 'Qian Qi', 5002, 
      '2026-03-02 14:15:00', NULL, NOW(), NOW()), 
 
     ('BX20260303005', 1005, 'Zhou Jiu', 102, 'Finance Department', 680.20, 'Team Building Meal Expense (Exceeding Standard)', 4, 2001, 'Wang Wu', 5004, 
      '2026-03-02 11:00:00', '2026-03-02 16:40:00', NOW(), NOW());
