-- 创建数据库
CREATE DATABASE IF NOT EXISTS intelligentaudi DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE intelligentaudi;

-- 创建部门表
CREATE TABLE IF NOT EXISTS department (
                                          id BIGINT AUTO_INCREMENT PRIMARY KEY,
                                          name VARCHAR(255) NOT NULL COMMENT '部门名称',
                                          leader_id BIGINT COMMENT '部门负责人ID',
                                          parent_id BIGINT COMMENT '父部门ID',
                                          level INT COMMENT '部门层级',
                                          description VARCHAR(500) COMMENT '部门描述',
                                          create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                                          update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='部门表';

-- 创建用户表
CREATE TABLE IF NOT EXISTS user (
                                    id BIGINT AUTO_INCREMENT PRIMARY KEY,
                                    username VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名',
                                    password VARCHAR(100) NOT NULL COMMENT '密码',
                                    name VARCHAR(50) NOT NULL COMMENT '姓名',
                                    department_id BIGINT COMMENT '部门ID',
                                    position VARCHAR(50) COMMENT '职位',
                                    phone VARCHAR(20) COMMENT '手机号',
                                    email VARCHAR(100) COMMENT '邮箱',
                                    status INT DEFAULT 1 COMMENT '状态（0:禁用 1:启用）',
                                    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                                    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
                                    FOREIGN KEY (department_id) REFERENCES department(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 创建角色表
CREATE TABLE IF NOT EXISTS role (
                                    id BIGINT AUTO_INCREMENT PRIMARY KEY,
                                    role_name VARCHAR(50) NOT NULL COMMENT '角色名称',
                                    role_code VARCHAR(50) NOT NULL UNIQUE COMMENT '角色编码',
                                    description VARCHAR(200) COMMENT '角色描述',
                                    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                                    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色表';

-- 创建用户角色关联表
CREATE TABLE IF NOT EXISTS user_role (
                                         id BIGINT AUTO_INCREMENT PRIMARY KEY,
                                         user_id BIGINT NOT NULL COMMENT '用户ID',
                                         role_id BIGINT NOT NULL COMMENT '角色ID',
                                         create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                                         FOREIGN KEY (user_id) REFERENCES user(id) ON DELETE CASCADE,
                                         FOREIGN KEY (role_id) REFERENCES role(id) ON DELETE CASCADE,
                                         UNIQUE KEY uk_user_role (user_id, role_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户角色关联表';

-- 创建权限表
CREATE TABLE IF NOT EXISTS permission (
                                          id BIGINT AUTO_INCREMENT PRIMARY KEY,
                                          perm_name VARCHAR(50) NOT NULL COMMENT '权限名称',
                                          perm_code VARCHAR(50) NOT NULL UNIQUE COMMENT '权限编码',
                                          url VARCHAR(200) COMMENT '权限路径',
                                          description VARCHAR(200) COMMENT '权限描述',
                                          create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                                          update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='权限表';

-- 创建角色权限关联表
CREATE TABLE IF NOT EXISTS role_permission (
                                               id BIGINT AUTO_INCREMENT PRIMARY KEY,
                                               role_id BIGINT NOT NULL COMMENT '角色ID',
                                               perm_id BIGINT NOT NULL COMMENT '权限ID',
                                               create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                                               FOREIGN KEY (role_id) REFERENCES role(id) ON DELETE CASCADE,
                                               FOREIGN KEY (perm_id) REFERENCES permission(id) ON DELETE CASCADE,
                                               UNIQUE KEY uk_role_perm (role_id, perm_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色权限关联表';

-- 创建工作流表
CREATE TABLE IF NOT EXISTS workflow (
                                        id BIGINT AUTO_INCREMENT PRIMARY KEY,
                                        workflow_name VARCHAR(100) NOT NULL COMMENT '流程名称',
                                        workflow_type VARCHAR(50) NOT NULL COMMENT '流程类型（报销审批、请假审批等）',
                                        description VARCHAR(200) COMMENT '流程描述',
                                        status INT DEFAULT 1 COMMENT '状态（0:禁用 1:启用）',
                                        create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                                        update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='工作流表';

-- 创建审批节点表
CREATE TABLE IF NOT EXISTS workflow_node (
                                             id BIGINT AUTO_INCREMENT PRIMARY KEY,
                                             workflow_id BIGINT NOT NULL COMMENT '工作流ID',
                                             node_name VARCHAR(50) NOT NULL COMMENT '节点名称',
                                             node_type VARCHAR(20) NOT NULL COMMENT '节点类型（审批、抄送等）',
                                             approver_type VARCHAR(20) NOT NULL COMMENT '审批人类型（部门负责人、指定人等）',
                                             approver_id BIGINT COMMENT '指定审批人ID',
                                             node_order INT NOT NULL COMMENT '节点顺序',
                                             create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                                             update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
                                             FOREIGN KEY (workflow_id) REFERENCES workflow(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='审批节点表';

-- 创建工作流匹配规则表
CREATE TABLE IF NOT EXISTS workflow_match_rule (
                                                id BIGINT AUTO_INCREMENT PRIMARY KEY,
                                                rule_name VARCHAR(100) NOT NULL COMMENT '规则名称',
                                                workflow_id BIGINT NOT NULL COMMENT '关联工作流ID',
                                                workflow_type VARCHAR(50) DEFAULT 'expense' COMMENT '工作流类型',
                                                category_code VARCHAR(64) COMMENT '报销种类编码',
                                                department_id BIGINT COMMENT '部门ID',
                                                min_amount DECIMAL(10,2) COMMENT '最小金额',
                                                max_amount DECIMAL(10,2) COMMENT '最大金额',
                                                risk_level VARCHAR(16) COMMENT '风险等级',
                                                priority INT DEFAULT 10 COMMENT '优先级',
                                                status INT DEFAULT 1 COMMENT '状态（0:禁用 1:启用）',
                                                description VARCHAR(255) COMMENT '规则描述',
                                                create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                                                update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
                                                FOREIGN KEY (workflow_id) REFERENCES workflow(id),
                                                FOREIGN KEY (department_id) REFERENCES department(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='工作流匹配规则表';

-- 创建发票表
CREATE TABLE IF NOT EXISTS invoice (
                                       id BIGINT AUTO_INCREMENT PRIMARY KEY,
                                       invoice_no VARCHAR(50) NOT NULL UNIQUE COMMENT '发票号码',
                                       invoice_code VARCHAR(50) NOT NULL COMMENT '发票代码',
                                       amount DECIMAL(10,2) NOT NULL COMMENT '发票金额',
                                       invoice_date DATE NOT NULL COMMENT '开票日期',
                                       invoice_type VARCHAR(20) NOT NULL COMMENT '发票类型',
                                       seller_name VARCHAR(100) NOT NULL COMMENT '销售方名称',
                                       buyer_name VARCHAR(100) NOT NULL COMMENT '购买方名称',
                                       attachment_path VARCHAR(255) COMMENT '发票附件路径',
                                       verify_status INT DEFAULT 0 COMMENT '验证状态（0:未验证 1:已验证 2:验证失败）',
                                       create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                                       update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='发票表';

-- 创建报销单表
CREATE TABLE IF NOT EXISTS expense (
                                       id BIGINT AUTO_INCREMENT PRIMARY KEY,
                                       expense_no VARCHAR(50) NOT NULL UNIQUE COMMENT '报销单号',
                                       applicant_id BIGINT NOT NULL COMMENT '申请人ID',
                                       applicant_name VARCHAR(50) NOT NULL COMMENT '申请人姓名',
                                       department_id BIGINT NOT NULL COMMENT '部门ID',
                                       department_name VARCHAR(255) NOT NULL COMMENT '部门名称',
                                       category_code VARCHAR(64) COMMENT '报销种类编码',
                                       category_name VARCHAR(128) COMMENT '报销种类名称',
                                       total_amount DECIMAL(10,2) NOT NULL COMMENT '报销总金额',
                                       reason VARCHAR(1000) NOT NULL COMMENT '详情事由描述',
                                       status INT DEFAULT 0 COMMENT '报销状态（0:草稿 1:待审批 2:审批中 3:已通过 4:已拒绝 5:已撤回）',
                                       current_approver_id BIGINT COMMENT '当前审批人ID',
                                       current_approver_name VARCHAR(50) COMMENT '当前审批人姓名',
                                       workflow_id BIGINT COMMENT '审批流程ID',
                                       matched_workflow_rule_id BIGINT COMMENT '自动匹配规则ID',
                                       audit_status VARCHAR(16) DEFAULT 'PASS' COMMENT '智能审核状态',
                                       current_audit_batch_no VARCHAR(64) COMMENT '当前审核批次号',
                                       risk_score INT DEFAULT 0 COMMENT '风险分数',
                                       risk_level VARCHAR(16) DEFAULT 'LOW' COMMENT '风险等级',
                                       audit_suggestion VARCHAR(16) DEFAULT 'PASS' COMMENT '审核建议',
                                       audit_blocked TINYINT DEFAULT 0 COMMENT '是否被阻断',
                                       reasons_summary VARCHAR(500) COMMENT '智能审核原因摘要',
                                       last_audit_time DATETIME COMMENT '最近一次审核时间',
                                       submit_time DATETIME COMMENT '提交时间',
                                       complete_time DATETIME COMMENT '完成时间',
                                       create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                                       update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
                                       FOREIGN KEY (applicant_id) REFERENCES user(id),
                                       FOREIGN KEY (department_id) REFERENCES department(id),
                                       FOREIGN KEY (workflow_id) REFERENCES workflow(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='报销单表';

-- 创建报销单工作流实例表
CREATE TABLE IF NOT EXISTS expense_workflow (
                                                id BIGINT AUTO_INCREMENT PRIMARY KEY,
                                                expense_id BIGINT NOT NULL COMMENT '报销单ID',
                                                workflow_id BIGINT NOT NULL COMMENT '工作流ID',
                                                current_node_id BIGINT COMMENT '当前节点ID',
                                                status INT DEFAULT 1 COMMENT '状态（1:运行中 2:已完成 3:已终止）',
                                                create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                                                update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
                                                FOREIGN KEY (expense_id) REFERENCES expense(id) ON DELETE CASCADE,
                                                FOREIGN KEY (workflow_id) REFERENCES workflow(id) ON DELETE CASCADE,
                                                FOREIGN KEY (current_node_id) REFERENCES workflow_node(id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='报销单工作流实例表';

-- 创建报销明细表
CREATE TABLE IF NOT EXISTS expense_detail (
                                              id BIGINT AUTO_INCREMENT PRIMARY KEY,
                                              expense_id BIGINT NOT NULL COMMENT '报销单ID',
                                              expense_type VARCHAR(50) NOT NULL COMMENT '费用类型（交通费、餐饮费、住宿费等）',
                                              amount DECIMAL(10,2) NOT NULL COMMENT '金额',
                                              expense_date DATETIME NOT NULL COMMENT '发生日期',
                                              description VARCHAR(500) COMMENT '描述',
                                              attachment_path VARCHAR(255) COMMENT '附件路径',
                                              create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                                              update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
                                              FOREIGN KEY (expense_id) REFERENCES expense(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='报销明细表';

-- 创建报销单发票关联表
CREATE TABLE IF NOT EXISTS expense_invoice (
                                               id BIGINT AUTO_INCREMENT PRIMARY KEY,
                                               expense_id BIGINT NOT NULL COMMENT '报销单ID',
                                               invoice_id BIGINT NOT NULL COMMENT '发票ID',
                                               create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                                               FOREIGN KEY (expense_id) REFERENCES expense(id) ON DELETE CASCADE,
                                               FOREIGN KEY (invoice_id) REFERENCES invoice(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='报销单发票关联表';

-- 创建审批记录表
CREATE TABLE IF NOT EXISTS approval_record (
                                               id BIGINT AUTO_INCREMENT PRIMARY KEY,
                                               expense_id BIGINT NOT NULL COMMENT '报销单ID',
                                               node_id BIGINT COMMENT '审批节点ID',
                                               approver_id BIGINT NOT NULL COMMENT '审批人ID',
                                               approver_name VARCHAR(50) NOT NULL COMMENT '审批人姓名',
                                               opinion VARCHAR(500) COMMENT '审批意见',
                                               result INT NOT NULL COMMENT '审批结果（1:通过 2:拒绝）',
                                               approval_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '审批时间',
                                               create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                                               FOREIGN KEY (expense_id) REFERENCES expense(id) ON DELETE CASCADE,
                                               FOREIGN KEY (approver_id) REFERENCES user(id),
                                               FOREIGN KEY (node_id) REFERENCES workflow_node(id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='审批记录表';

-- 创建审核规则表
CREATE TABLE IF NOT EXISTS audit_rule (
                                          id BIGINT AUTO_INCREMENT PRIMARY KEY,
                                          rule_code VARCHAR(64) NOT NULL COMMENT '规则编码',
                                          rule_name VARCHAR(100) NOT NULL COMMENT '规则名称',
                                          rule_type VARCHAR(50) NOT NULL COMMENT '规则类型（金额限制、时间限制等）',
                                          target_value VARCHAR(100) COMMENT '规则目标值',
                                          severity VARCHAR(16) DEFAULT 'WARN' COMMENT '风险级别（BLOCK/WARN）',
                                          priority INT DEFAULT 10 COMMENT '优先级',
                                          score_value INT DEFAULT 0 COMMENT '风险分值',
                                          rule_expression TEXT NOT NULL COMMENT '规则表达式',
                                          threshold_value DECIMAL(10,2) COMMENT '阈值',
                                          status INT DEFAULT 1 COMMENT '状态（0:禁用 1:启用）',
                                          description VARCHAR(200) COMMENT '规则描述',
                                          create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                                          update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='审核规则表';

-- 创建审核结果表
CREATE TABLE IF NOT EXISTS audit_result (
                                            id BIGINT AUTO_INCREMENT PRIMARY KEY,
                                            expense_id BIGINT NOT NULL COMMENT '报销单ID',
                                            rule_id BIGINT NOT NULL COMMENT '规则ID',
                                            audit_batch_no VARCHAR(64) COMMENT '审核批次号',
                                            rule_code VARCHAR(64) COMMENT '规则编码',
                                            rule_name VARCHAR(100) COMMENT '规则名称',
                                            severity VARCHAR(16) COMMENT '命中级别',
                                            audit_result INT NOT NULL COMMENT '审核结果（1:通过 2:拒绝 3:预警）',
                                            score_contribution INT DEFAULT 0 COMMENT '风险分贡献',
                                            audit_message VARCHAR(500) COMMENT '审核消息',
                                            related_expense_id BIGINT COMMENT '关联相似报销单ID',
                                            similarity_score DECIMAL(5,4) COMMENT '相似度得分',
                                            evidence_json TEXT COMMENT '命中证据',
                                            create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                                            FOREIGN KEY (expense_id) REFERENCES expense(id) ON DELETE CASCADE,
                                            FOREIGN KEY (rule_id) REFERENCES audit_rule(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='审核结果表';

-- 创建审核日志表
CREATE TABLE IF NOT EXISTS audit_log (
                                         id BIGINT AUTO_INCREMENT PRIMARY KEY,
                                         expense_id BIGINT NOT NULL COMMENT '报销单ID',
                                         audit_batch_no VARCHAR(64) COMMENT '审核批次号',
                                         audit_type VARCHAR(50) NOT NULL COMMENT '审核类型（自动审核、人工审核）',
                                         audit_status VARCHAR(16) COMMENT '审核状态',
                                         risk_score INT DEFAULT 0 COMMENT '风险分数',
                                         risk_level VARCHAR(16) COMMENT '风险等级',
                                         suggestion VARCHAR(16) COMMENT '审核建议',
                                         reasons_summary VARCHAR(500) COMMENT '命中原因摘要',
                                         auditor_id BIGINT COMMENT '审核人ID',
                                         auditor_name VARCHAR(50) COMMENT '审核人姓名',
                                         audit_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '审核时间',
                                         audit_content TEXT COMMENT '审核内容',
                                         create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                                         FOREIGN KEY (expense_id) REFERENCES expense(id) ON DELETE CASCADE,
                                         FOREIGN KEY (auditor_id) REFERENCES user(id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='审核日志表';

-- 插入初始数据
-- 插入部门数据
INSERT INTO department (name, leader_id, parent_id, level, description) VALUES
                                                                            ('总经办', NULL, NULL, 1, '公司总经办'),
                                                                            ('技术部', NULL, NULL, 1, '技术研发部门'),
                                                                            ('财务部', NULL, NULL, 1, '财务部门'),
                                                                            ('市场部', NULL, NULL, 1, '市场推广部门');

-- 插入用户数据（密码：123456，已加密）
INSERT INTO user (username, password, name, department_id, position, phone, email, status, role) VALUES
                                                                                               ('admin', '$2a$10$e8tF0z0mX0f0aL0b0c0d0e0f0g0h0i0j0k0l0m0n0o0p0q0r0s0t0u0v0w0x0y0z0', '系统管理员', 1, '管理员', '13800138000', 'admin@example.com', 1, 'admin'),
                                                                                               ('zhangsan', '$2a$10$e8tF0z0mX0f0aL0b0c0d0e0f0g0h0i0j0k0l0m0n0o0p0q0r0s0t0u0v0w0x0y0z0', '张三', 2, '开发工程师', '13800138001', 'zhangsan@example.com', 1, 'user'),
                                                                                               ('lisi', '$2a$10$e8tF0z0mX0f0aL0b0c0d0e0f0g0h0i0j0k0l0m0n0o0p0q0r0s0t0u0v0w0x0y0z0', '李四', 3, '财务专员', '13800138002', 'lisi@example.com', 1, 'finance_admin'),
                                                                                               ('wangwu', '$2a$10$e8tF0z0mX0f0aL0b0c0d0e0f0g0h0i0j0k0l0m0n0o0p0q0r0s0t0u0v0w0x0y0z0', '王五', 4, '市场经理', '13800138003', 'wangwu@example.com', 1, 'dept_manager');

-- 插入角色数据
INSERT INTO role (role_name, role_code, description) VALUES
                                                         ('系统管理员', 'admin', '系统最高权限'),
                                                         ('财务管理员', 'finance_admin', '财务管理权限'),
                                                         ('部门经理', 'dept_manager', '部门管理权限'),
                                                         ('普通用户', 'user', '普通用户权限');

-- 插入权限数据
INSERT INTO permission (perm_name, perm_code, url, description) VALUES
                                                                    ('用户管理', 'user_manage', '/api/user/**', '用户管理权限'),
                                                                    ('报销管理', 'expense_manage', '/api/expense/**', '报销管理权限'),
                                                                    ('审批管理', 'approval_manage', '/api/approval/**', '审批管理权限'),
                                                                    ('统计分析', 'statistics_manage', '/api/statistics/**', '统计分析权限'),
                                                                    ('智能审核', 'audit_manage', '/api/audit/**', '智能审核权限');

-- 插入工作流数据
INSERT INTO workflow (workflow_name, workflow_type, description, status) VALUES
                                                                             ('普通报销审批流程', 'expense', '普通报销单审批流程', 1),
                                                                             ('大额报销审批流程', 'expense', '大额报销单审批流程', 1);

-- 插入审批节点数据
INSERT INTO workflow_node (workflow_id, node_name, node_type, approver_type, node_order) VALUES
                                                                                             (1, '部门经理审批', 'approver', 'departmentLeader', 1),
                                                                                             (1, '财务审批', 'approver', 'finance', 2),
                                                                                             (2, '部门经理审批', 'approver', 'departmentLeader', 1),
                                                                                             (2, '财务审批', 'approver', 'finance', 2),
                                                                                             (2, '总经理审批', 'approver', 'generalManager', 3);

-- 插入角色权限关联
INSERT INTO role_permission (role_id, perm_id) VALUES
                                                   (1, 1), (1, 2), (1, 3), (1, 4), (1, 5),  -- 管理员拥有所有权限
                                                   (2, 2), (2, 3), (2, 4),                    -- 财务管理员权限
                                                   (3, 2), (3, 3),                            -- 部门经理权限
                                                   (4, 2);                                    -- 普通用户权限

-- 插入用户角色关联
INSERT INTO user_role (user_id, role_id) VALUES
                                             (1, 1),  -- admin 为系统管理员
                                             (2, 4),  -- zhangsan 为普通用户
                                             (3, 2),  -- lisi 为财务管理员
                                             (4, 3);  -- wangwu 为部门经理

-- 插入审核规则数据
INSERT INTO audit_rule (rule_code, rule_name, rule_type, target_value, severity, priority, score_value, rule_expression, threshold_value, status, description) VALUES
('TOTAL_AMOUNT_LIMIT_BLOCK', '报销总额上限', 'total_amount_limit', NULL, 'BLOCK', 100, 80, 'total_amount <= threshold_value', 20000.00, 1, '报销总额超过上限时阻断提交'),
('EXPENSE_TIME_LIMIT_BLOCK', '报销时效限制', 'time_limit', NULL, 'BLOCK', 90, 70, 'datediff(now(), expense_date) <= threshold_value', 30.00, 1, '费用发生时间超过 30 天时阻断提交'),
('DETAIL_SUM_MATCH_BLOCK', '明细汇总校验', 'detail_sum_check', NULL, 'BLOCK', 95, 75, 'total_amount == sum(detail.amount)', NULL, 1, '报销总额必须与费用明细汇总一致'),
('EXPENSE_TYPE_LIMIT_BLOCK', '交通费限额', 'detail_type_limit', '交通费', 'BLOCK', 85, 45, 'detail.amount <= threshold_value', 200.00, 1, '单笔交通费不得超过 200'),
('EXPENSE_TYPE_LIMIT_BLOCK', '餐饮费限额', 'detail_type_limit', '餐饮费', 'BLOCK', 85, 45, 'detail.amount <= threshold_value', 500.00, 1, '单笔餐饮费不得超过 500'),
('EXPENSE_TYPE_LIMIT_BLOCK', '住宿费限额', 'detail_type_limit', '住宿费', 'BLOCK', 85, 45, 'detail.amount <= threshold_value', 1000.00, 1, '单笔住宿费不得超过 1000'),
('HIGH_AMOUNT_WARN', '高额报销预警', 'high_amount_warning', NULL, 'WARN', 70, 25, 'total_amount > threshold_value', 5000.00, 1, '报销金额达到预警阈值时给予风险提醒'),
('DUPLICATE_EXPENSE_BLOCK', '疑似重复报销', 'duplicate_similarity', NULL, 'BLOCK', 110, 85, 'similarity >= 0.95', NULL, 1, '检测到高度疑似重复报销时阻断提交'),
('SIMILAR_EXPENSE_WARN', '相似异常报销', 'duplicate_similarity', NULL, 'WARN', 60, 40, 'similarity >= 0.80', NULL, 1, '检测到相似异常报销时给出预警');

INSERT INTO workflow_match_rule (rule_name, workflow_id, workflow_type, category_code, department_id, min_amount, max_amount, risk_level, priority, status, description) VALUES
('高金额报销走大额流程', 2, 'expense', NULL, NULL, 5000.00, NULL, NULL, 100, 1, '高金额报销单走大额审批流程'),
('高风险报销走大额流程', 2, 'expense', NULL, NULL, NULL, NULL, 'HIGH', 95, 1, '高风险报销单走大额审批流程'),
('普通报销默认流程', 1, 'expense', NULL, NULL, NULL, NULL, NULL, 10, 1, '默认使用普通报销审批流程');
