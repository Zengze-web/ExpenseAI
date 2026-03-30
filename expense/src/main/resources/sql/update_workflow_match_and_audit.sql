ALTER TABLE expense
    ADD COLUMN IF NOT EXISTS matched_workflow_rule_id BIGINT NULL COMMENT '自动匹配规则ID' AFTER workflow_id,
    ADD COLUMN IF NOT EXISTS audit_status VARCHAR(16) DEFAULT 'PASS' COMMENT '智能审核状态' AFTER matched_workflow_rule_id,
    ADD COLUMN IF NOT EXISTS current_audit_batch_no VARCHAR(64) NULL COMMENT '当前审核批次号' AFTER audit_status,
    ADD COLUMN IF NOT EXISTS risk_score INT DEFAULT 0 COMMENT '风险分数' AFTER current_audit_batch_no,
    ADD COLUMN IF NOT EXISTS risk_level VARCHAR(16) DEFAULT 'LOW' COMMENT '风险等级' AFTER risk_score,
    ADD COLUMN IF NOT EXISTS audit_suggestion VARCHAR(16) DEFAULT 'PASS' COMMENT '审核建议' AFTER risk_level,
    ADD COLUMN IF NOT EXISTS audit_blocked TINYINT DEFAULT 0 COMMENT '是否被阻断' AFTER audit_suggestion,
    ADD COLUMN IF NOT EXISTS reasons_summary VARCHAR(500) NULL COMMENT '智能审核原因摘要' AFTER audit_blocked,
    ADD COLUMN IF NOT EXISTS last_audit_time DATETIME NULL COMMENT '最近一次审核时间' AFTER reasons_summary;

ALTER TABLE audit_rule
    ADD COLUMN IF NOT EXISTS rule_code VARCHAR(64) NULL COMMENT '规则编码' AFTER id,
    ADD COLUMN IF NOT EXISTS target_value VARCHAR(100) NULL COMMENT '规则目标值' AFTER rule_type,
    ADD COLUMN IF NOT EXISTS severity VARCHAR(16) DEFAULT 'WARN' COMMENT '风险级别（BLOCK/WARN）' AFTER target_value,
    ADD COLUMN IF NOT EXISTS priority INT DEFAULT 10 COMMENT '优先级' AFTER severity,
    ADD COLUMN IF NOT EXISTS score_value INT DEFAULT 0 COMMENT '风险分值' AFTER priority;

ALTER TABLE audit_result
    ADD COLUMN IF NOT EXISTS audit_batch_no VARCHAR(64) NULL COMMENT '审核批次号' AFTER rule_id,
    ADD COLUMN IF NOT EXISTS rule_code VARCHAR(64) NULL COMMENT '规则编码' AFTER audit_batch_no,
    ADD COLUMN IF NOT EXISTS rule_name VARCHAR(100) NULL COMMENT '规则名称' AFTER rule_code,
    ADD COLUMN IF NOT EXISTS severity VARCHAR(16) NULL COMMENT '命中级别' AFTER rule_name,
    ADD COLUMN IF NOT EXISTS score_contribution INT DEFAULT 0 COMMENT '风险分贡献' AFTER audit_result,
    ADD COLUMN IF NOT EXISTS related_expense_id BIGINT NULL COMMENT '关联相似报销单ID' AFTER audit_message,
    ADD COLUMN IF NOT EXISTS similarity_score DECIMAL(5,4) NULL COMMENT '相似度得分' AFTER related_expense_id,
    ADD COLUMN IF NOT EXISTS evidence_json TEXT NULL COMMENT '命中证据' AFTER similarity_score;

ALTER TABLE audit_log
    ADD COLUMN IF NOT EXISTS audit_batch_no VARCHAR(64) NULL COMMENT '审核批次号' AFTER expense_id,
    ADD COLUMN IF NOT EXISTS audit_status VARCHAR(16) NULL COMMENT '审核状态' AFTER audit_type,
    ADD COLUMN IF NOT EXISTS risk_score INT DEFAULT 0 COMMENT '风险分数' AFTER audit_status,
    ADD COLUMN IF NOT EXISTS risk_level VARCHAR(16) NULL COMMENT '风险等级' AFTER risk_score,
    ADD COLUMN IF NOT EXISTS suggestion VARCHAR(16) NULL COMMENT '审核建议' AFTER risk_level,
    ADD COLUMN IF NOT EXISTS reasons_summary VARCHAR(500) NULL COMMENT '命中原因摘要' AFTER suggestion;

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
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='工作流匹配规则表';

INSERT INTO audit_rule (rule_code, rule_name, rule_type, target_value, severity, priority, score_value, rule_expression, threshold_value, status, description)
SELECT * FROM (
    SELECT 'TOTAL_AMOUNT_LIMIT_BLOCK', '报销总额上限', 'total_amount_limit', NULL, 'BLOCK', 100, 80, 'total_amount <= threshold_value', 20000.00, 1, '报销总额超过上限时阻断提交'
) AS tmp
WHERE NOT EXISTS (SELECT 1 FROM audit_rule WHERE rule_code = 'TOTAL_AMOUNT_LIMIT_BLOCK');

INSERT INTO audit_rule (rule_code, rule_name, rule_type, target_value, severity, priority, score_value, rule_expression, threshold_value, status, description)
SELECT * FROM (
    SELECT 'EXPENSE_TIME_LIMIT_BLOCK', '报销时效限制', 'time_limit', NULL, 'BLOCK', 90, 70, 'datediff(now(), expense_date) <= threshold_value', 30.00, 1, '费用发生时间超过 30 天时阻断提交'
) AS tmp
WHERE NOT EXISTS (SELECT 1 FROM audit_rule WHERE rule_code = 'EXPENSE_TIME_LIMIT_BLOCK');

INSERT INTO audit_rule (rule_code, rule_name, rule_type, target_value, severity, priority, score_value, rule_expression, threshold_value, status, description)
SELECT * FROM (
    SELECT 'DETAIL_SUM_MATCH_BLOCK', '明细汇总校验', 'detail_sum_check', NULL, 'BLOCK', 95, 75, 'total_amount == sum(detail.amount)', NULL, 1, '报销总额必须与费用明细汇总一致'
) AS tmp
WHERE NOT EXISTS (SELECT 1 FROM audit_rule WHERE rule_code = 'DETAIL_SUM_MATCH_BLOCK');

INSERT INTO audit_rule (rule_code, rule_name, rule_type, target_value, severity, priority, score_value, rule_expression, threshold_value, status, description)
SELECT * FROM (
    SELECT 'EXPENSE_TYPE_LIMIT_BLOCK', '交通费限额', 'detail_type_limit', '交通费', 'BLOCK', 85, 45, 'detail.amount <= threshold_value', 200.00, 1, '单笔交通费不得超过 200'
) AS tmp
WHERE NOT EXISTS (SELECT 1 FROM audit_rule WHERE rule_code = 'EXPENSE_TYPE_LIMIT_BLOCK' AND target_value = '交通费');

INSERT INTO audit_rule (rule_code, rule_name, rule_type, target_value, severity, priority, score_value, rule_expression, threshold_value, status, description)
SELECT * FROM (
    SELECT 'EXPENSE_TYPE_LIMIT_BLOCK', '餐饮费限额', 'detail_type_limit', '餐饮费', 'BLOCK', 85, 45, 'detail.amount <= threshold_value', 500.00, 1, '单笔餐饮费不得超过 500'
) AS tmp
WHERE NOT EXISTS (SELECT 1 FROM audit_rule WHERE rule_code = 'EXPENSE_TYPE_LIMIT_BLOCK' AND target_value = '餐饮费');

INSERT INTO audit_rule (rule_code, rule_name, rule_type, target_value, severity, priority, score_value, rule_expression, threshold_value, status, description)
SELECT * FROM (
    SELECT 'EXPENSE_TYPE_LIMIT_BLOCK', '住宿费限额', 'detail_type_limit', '住宿费', 'BLOCK', 85, 45, 'detail.amount <= threshold_value', 1000.00, 1, '单笔住宿费不得超过 1000'
) AS tmp
WHERE NOT EXISTS (SELECT 1 FROM audit_rule WHERE rule_code = 'EXPENSE_TYPE_LIMIT_BLOCK' AND target_value = '住宿费');

INSERT INTO audit_rule (rule_code, rule_name, rule_type, target_value, severity, priority, score_value, rule_expression, threshold_value, status, description)
SELECT * FROM (
    SELECT 'HIGH_AMOUNT_WARN', '高额报销预警', 'high_amount_warning', NULL, 'WARN', 70, 25, 'total_amount > threshold_value', 5000.00, 1, '报销金额达到预警阈值时给予风险提醒'
) AS tmp
WHERE NOT EXISTS (SELECT 1 FROM audit_rule WHERE rule_code = 'HIGH_AMOUNT_WARN');

INSERT INTO audit_rule (rule_code, rule_name, rule_type, target_value, severity, priority, score_value, rule_expression, threshold_value, status, description)
SELECT * FROM (
    SELECT 'DUPLICATE_EXPENSE_BLOCK', '疑似重复报销', 'duplicate_similarity', NULL, 'BLOCK', 110, 85, 'similarity >= 0.95', NULL, 1, '检测到高度疑似重复报销时阻断提交'
) AS tmp
WHERE NOT EXISTS (SELECT 1 FROM audit_rule WHERE rule_code = 'DUPLICATE_EXPENSE_BLOCK');

INSERT INTO audit_rule (rule_code, rule_name, rule_type, target_value, severity, priority, score_value, rule_expression, threshold_value, status, description)
SELECT * FROM (
    SELECT 'SIMILAR_EXPENSE_WARN', '相似异常报销', 'duplicate_similarity', NULL, 'WARN', 60, 40, 'similarity >= 0.80', NULL, 1, '检测到相似异常报销时给出预警'
) AS tmp
WHERE NOT EXISTS (SELECT 1 FROM audit_rule WHERE rule_code = 'SIMILAR_EXPENSE_WARN');

INSERT INTO workflow_match_rule (rule_name, workflow_id, workflow_type, category_code, department_id, min_amount, max_amount, risk_level, priority, status, description)
SELECT * FROM (
    SELECT '高金额报销走大额流程', 2, 'expense', NULL, NULL, 5000.00, NULL, NULL, 100, 1, '高金额报销单走大额审批流程'
) AS tmp
WHERE NOT EXISTS (SELECT 1 FROM workflow_match_rule WHERE rule_name = '高金额报销走大额流程');

INSERT INTO workflow_match_rule (rule_name, workflow_id, workflow_type, category_code, department_id, min_amount, max_amount, risk_level, priority, status, description)
SELECT * FROM (
    SELECT '高风险报销走大额流程', 2, 'expense', NULL, NULL, NULL, NULL, 'HIGH', 95, 1, '高风险报销单走大额审批流程'
) AS tmp
WHERE NOT EXISTS (SELECT 1 FROM workflow_match_rule WHERE rule_name = '高风险报销走大额流程');

INSERT INTO workflow_match_rule (rule_name, workflow_id, workflow_type, category_code, department_id, min_amount, max_amount, risk_level, priority, status, description)
SELECT * FROM (
    SELECT '普通报销默认流程', 1, 'expense', NULL, NULL, NULL, NULL, NULL, 10, 1, '默认使用普通报销审批流程'
) AS tmp
WHERE NOT EXISTS (SELECT 1 FROM workflow_match_rule WHERE rule_name = '普通报销默认流程');
