package com.intelligentaudi.project.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.intelligentaudi.project.system.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * 用户Mapper接口
 */
@Mapper

public interface UserMapper extends BaseMapper<User> {
    
    /**
     * 根据用户名查询用户及其角色信息
     * @param username 用户名
     * @return 用户信息
     */
    @Select("SELECT u.*, COALESCE(r.role_code, u.role) as role FROM user u " +
            "LEFT JOIN user_role ur ON u.id = ur.user_id " +
            "LEFT JOIN role r ON ur.role_id = r.id " +
            "WHERE u.username = #{username}")
    User getUserByUsernameWithRole(@Param("username") String username);
    
}
