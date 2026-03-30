package com.intelligentaudi.project.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.intelligentaudi.project.common.constant.MessageConstant;
import com.intelligentaudi.project.system.entity.Department;
import com.intelligentaudi.project.system.entity.User;
import com.intelligentaudi.project.system.mapper.DepartmentMapper;
import com.intelligentaudi.project.system.mapper.UserMapper;
import com.intelligentaudi.project.system.service.DepartmentService;
import com.intelligentaudi.project.system.service.DepartmentExpenseReferenceChecker;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 部门服务实现
 */
@Service
public class DepartmentServiceImpl implements DepartmentService {

    @Autowired
    private DepartmentMapper departmentMapper;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private DepartmentExpenseReferenceChecker departmentExpenseReferenceChecker;

    @Transactional
    @Override
    public void createDepartment(Department department) {
        if (StringUtils.isBlank(department.getName())) {
            throw new RuntimeException(MessageConstant.DEPARTMENT_NAME_NOT_NULL);
        }

        QueryWrapper<Department> wrapper = new QueryWrapper<>();
        wrapper.eq("name", department.getName());
        if (departmentMapper.selectOne(wrapper) != null) {
            throw new RuntimeException(MessageConstant.DEPARTMENT_ALREADY_EXISTS);
        }

        if (department.getParentId() != null) {
            Department parent = departmentMapper.selectById(department.getParentId());
            if (parent != null) {
                department.setLevel(parent.getLevel() + 1);
            } else {
                department.setLevel(1);
            }
        } else {
            department.setLevel(1);
        }

        departmentMapper.insert(department);
    }

    @Transactional
    @Override
    public void updateDepartment(Long id, Department department) {
        Department existingDepartment = departmentMapper.selectById(id);
        if (existingDepartment == null) {
            throw new RuntimeException(MessageConstant.DEPARTMENT_NOT_FOUND);
        }

        if (StringUtils.isNotBlank(department.getName())) {
            QueryWrapper<Department> wrapper = new QueryWrapper<>();
            wrapper.eq("name", department.getName()).ne("id", id);
            if (departmentMapper.selectOne(wrapper) != null) {
                throw new RuntimeException(MessageConstant.DEPARTMENT_ALREADY_EXISTS);
            }
            existingDepartment.setName(department.getName());
        }

        if (department.getLeaderId() != null) {
            existingDepartment.setLeaderId(department.getLeaderId());
        }
        if (department.getParentId() != null) {
            existingDepartment.setParentId(department.getParentId());
            Department parent = departmentMapper.selectById(department.getParentId());
            if (parent != null) {
                existingDepartment.setLevel(parent.getLevel() + 1);
            } else {
                existingDepartment.setLevel(1);
            }
        }
        if (StringUtils.isNotBlank(department.getDescription())) {
            existingDepartment.setDescription(department.getDescription());
        }

        departmentMapper.updateById(existingDepartment);
    }

    @Transactional
    @Override
    public void deleteDepartment(Long id) {
        Department department = departmentMapper.selectById(id);
        if (department == null) {
            throw new RuntimeException(MessageConstant.DEPARTMENT_NOT_FOUND);
        }

        LambdaQueryWrapper<Department> childWrapper = new LambdaQueryWrapper<>();
        childWrapper.eq(Department::getParentId, id);
        if (departmentMapper.selectCount(childWrapper) > 0) {
            throw new RuntimeException(MessageConstant.DEPARTMENT_HAS_CHILDREN);
        }

        LambdaQueryWrapper<User> userWrapper = new LambdaQueryWrapper<>();
        userWrapper.eq(User::getDepartmentId, id);
        if (userMapper.selectCount(userWrapper) > 0) {
            throw new RuntimeException(MessageConstant.DEPARTMENT_HAS_USERS);
        }

        if (departmentExpenseReferenceChecker.hasExpenseReference(id)) {
            throw new RuntimeException(MessageConstant.DEPARTMENT_REFERENCED_BY_EXPENSE);
        }

        departmentMapper.deleteById(id);
    }

    @Override
    public Department getDepartmentById(Long id) {
        Department department = departmentMapper.selectById(id);
        if (department == null) {
            throw new RuntimeException(MessageConstant.DEPARTMENT_NOT_FOUND);
        }
        return department;
    }

    @Override
    public List<Department> getAllDepartments() {
        return departmentMapper.selectList(null);
    }

    @Override
    public List<Department> getDepartmentsByParentId(Long parentId) {
        QueryWrapper<Department> wrapper = new QueryWrapper<>();
        wrapper.eq("parent_id", parentId);
        return departmentMapper.selectList(wrapper);
    }
}
