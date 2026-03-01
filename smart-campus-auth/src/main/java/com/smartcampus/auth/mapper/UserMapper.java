package com.smartcampus.auth.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.smartcampus.auth.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface UserMapper extends BaseMapper<User> {
    @Select("SELECT p.permission_code FROM sys_user u 
             LEFT JOIN sys_role r ON u.role_id = r.id 
             LEFT JOIN sys_role_permission rp ON r.id = rp.role_id 
             LEFT JOIN sys_permission p ON rp.permission_id = p.id 
             WHERE u.username = #{username}")
    List<String> getPermissionsByUsername(String username);
}