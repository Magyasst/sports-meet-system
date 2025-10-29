package com.sportsmeet.service;

import com.sportsmeet.entity.User;
import java.util.List;

public interface UserService {
    User login(String username, String password);
    List<User> getAllUsers();
    User getUserById(Long id);
    boolean register(User user);
    boolean updateUser(User user);
    boolean deleteUser(Long id);
    List<User> getUsersByRole(String role);
}
