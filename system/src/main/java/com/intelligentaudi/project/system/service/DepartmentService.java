package com.intelligentaudi.project.system.service;

import com.intelligentaudi.project.system.entity.Department;
import java.util.List;

/**
 * 部门服务接口
 */
public interface DepartmentService {
    
    /**
     * 创建部门
     */
    void createDepartment(Department department);
    
    /**
     * 更新部门
     */
    void updateDepartment(Long id, Department department);
    
    /**
     * 删除部门
     */
    void deleteDepartment(Long id);
    
    /**
     * 根据ID获取部门
     */
    Department getDepartmentById(Long id);
    
    /**
     * 获取所有部门
     */
    List<Department> getAllDepartments();
    
    /**
     * 根据父部门ID获取子部门
     */
    List<Department> getDepartmentsByParentId(Long parentId);
}