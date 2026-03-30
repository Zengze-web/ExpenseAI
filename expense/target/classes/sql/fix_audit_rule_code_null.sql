UPDATE audit_rule
SET rule_code = 'EXPENSE_TYPE_LIMIT_BLOCK'
WHERE status = 1
  AND (rule_code IS NULL OR TRIM(rule_code) = '')
  AND rule_name IN ('交通费限额', '餐饮费限额', '住宿费限额');

UPDATE audit_rule
SET rule_code = 'EXPENSE_TIME_LIMIT_BLOCK'
WHERE status = 1
  AND (rule_code IS NULL OR TRIM(rule_code) = '')
  AND rule_name = '报销时间限制';

UPDATE audit_rule
SET rule_code = 'HIGH_AMOUNT_WARN'
WHERE status = 1
  AND (rule_code IS NULL OR TRIM(rule_code) = '')
  AND rule_name = '大额报销预警';
