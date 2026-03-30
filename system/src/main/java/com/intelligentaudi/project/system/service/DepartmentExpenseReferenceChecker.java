package com.intelligentaudi.project.system.service;

/**
 * 检查部门是否已经被报销业务引用。
 */
public interface DepartmentExpenseReferenceChecker {

    /**
     * 判断指定部门下是否存在报销单据引用。
     *
     * @param departmentId 部门ID
     * @return true 表示存在引用
     */
    boolean hasExpenseReference(Long departmentId);
}
