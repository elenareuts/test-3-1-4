package ru.kata.spring.boot_security.demo.service;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import ru.kata.spring.boot_security.demo.entities.User;

import java.util.List;

public interface UserService extends UserDetailsService {
    User findByUsername(String username);
    List<User> index();
    User findById(Long id);
    void addUser(User user);
    void updateUser(User user);
    void deleteUserById(Long id);
}