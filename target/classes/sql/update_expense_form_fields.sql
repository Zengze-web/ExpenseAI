ALTER TABLE expense
    ADD COLUMN category_code VARCHAR(64) NULL COMMENT '报销种类编码' AFTER department_name,
    ADD COLUMN category_name VARCHAR(128) NULL COMMENT '报销种类名称' AFTER category_code,
    MODIFY COLUMN reason VARCHAR(1000) NOT NULL COMMENT '详情事由描述';
