package com.intelligentaudi.project.system.controller;

import com.intelligentaudi.project.common.constant.MessageConstant;
import com.intelligentaudi.project.common.dto.ResponseResult;
import com.intelligentaudi.project.system.entity.Department;
import com.intelligentaudi.project.system.service.DepartmentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 部门管理控制器。
 *
 * <p>负责部门的新增、修改、删除和组织树查询。</p>
 */
@RestController
@RequestMapping("/department")
public class DepartmentController {

    @Autowired
    private DepartmentService departmentService;

    /**
     * 创建部门。
     *
     * @param department 部门信息
     * @return 创建结果
     */
    @PostMapping
    public ResponseResult<String> createDepartment(@RequestBody Department department) {
        departmentService.createDepartment(department);
        return ResponseResult.success(MessageConstant.DEPARTMENT_CREATE_SUCCESS);
    }

    /**
     * 更新部门。
     *
     * @param department 部门信息
     * @param id 部门ID
     * @return 更新结果
     */
    @PutMapping("/{id}")
    public ResponseResult<String> updateDepartment(@RequestBody Department department, @PathVariable Long id) {
        departmentService.updateDepartment(id, department);
        return ResponseResult.success(MessageConstant.DEPARTMENT_UPDATE_SUCCESS);
    }

    /**
     * 删除部门。
     *
     * @param id 部门ID
     * @return 删除结果
     */
    @DeleteMapping("/{id}")
    public ResponseResult<String> deleteDepartment(@PathVariable Long id) {
        departmentService.deleteDepartment(id);
        return ResponseResult.success(MessageConstant.DEPARTMENT_DELETE_SUCCESS);
    }

    /**
     * 根据ID查询部门。
     *
     * @param id 部门ID
     * @return 部门信息
     */
    @GetMapping("/{id}")
    public ResponseResult<Department> getDepartmentById(@PathVariable Long id) {
        Department department = departmentService.getDepartmentById(id);
        return ResponseResult.success(department);
    }

    /**
     * 查询全部部门。
     *
     * @return 部门列表
     */
    @GetMapping
    public ResponseResult<List<Department>> getAllDepartments() {
        List<Department> departments = departmentService.getAllDepartments();
        return ResponseResult.success(departments);
    }

    /**
     * 查询指定父部门下的子部门。
     *
     * @param parentId 父部门ID
     * @return 子部门列表
     */
    @GetMapping("/parent/{parentId}")
    public ResponseResult<List<Department>> getDepartmentsByParentId(@PathVariable Long parentId) {
        List<Department> departments = departmentService.getDepartmentsByParentId(parentId);
        return ResponseResult.success(departments);
    }
}
