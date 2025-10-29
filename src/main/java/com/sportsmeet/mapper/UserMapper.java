package com.sportsmeet.mapper;

import com.sportsmeet.entity.User;
import org.apache.ibatis.annotations.Mapper;
import java.util.List;

@Mapper
public interface UserMapper {
    User selectByUsername(String username);
    User selectById(Long id);
    List<User> selectAll();
    int insert(User user);
    int update(User user);
    int delete(Long id);
    List<User> selectByRole(String role);
}
