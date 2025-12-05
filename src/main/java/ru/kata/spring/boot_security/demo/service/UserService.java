package ru.kata.spring.boot_security.demo.service;

import org.springframework.security.core.userdetails.UserDetailsService;
import ru.kata.spring.boot_security.demo.entities.Role;
import ru.kata.spring.boot_security.demo.entities.User;

import java.util.List;

public interface UserService extends UserDetailsService {
    List<User> index();
    User findById(Long id);
    void addUser(User user);
    void updateUser(User user);
    void deleteUserById(Long id);
    User findByUsername(String username);

    void addUserWithRoles(User user, List<Long> roleIds);
    void updateUserWithRoles(Long userId, User userData, List<Long> roleIds);
    List<Role> getAllRoles();
}