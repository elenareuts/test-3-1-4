package ru.kata.spring.boot_security.demo.service;

import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.context.annotation.Lazy;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.kata.spring.boot_security.demo.entities.Role;
import ru.kata.spring.boot_security.demo.entities.User;
import ru.kata.spring.boot_security.demo.repositories.RoleRepository;
import ru.kata.spring.boot_security.demo.repositories.UserRepository;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    @Autowired
    public UserServiceImpl(UserRepository userRepository,
                           RoleRepository roleRepository,
                           @Lazy PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional(readOnly = true)
    public User findByUsername(String username) {
        return userRepository.findByUsername(username);
    }

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user = findByUsername(username);
        if (user == null) {
            throw new UsernameNotFoundException(String.format("User '%s' not found", username));
        }

        return new org.springframework.security.core.userdetails.User(
                user.getUsername(),
                user.getPassword(),
                mapRolesAuthorities(user.getRoles())
        );
    }

    private Collection<? extends GrantedAuthority> mapRolesAuthorities(Collection<Role> roles) {
        return roles.stream()
                .map(r -> new SimpleGrantedAuthority(r.getName()))
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<User> index() {
        return userRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public User findById(Long id) {
        return userRepository.findById(id).orElse(null);
    }

    @Override
    @Transactional
    public void addUser(User user) {
        // Шифруем пароль перед сохранением
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        userRepository.save(user);
        System.out.println("User saved with roles: " + user.getRoles());
    }

    @Override
    @Transactional
    public void addUserWithRoles(User user, List<Long> selectedRoles) {
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        // Обрабатываем роли
        Set<Role> roles = new HashSet<>();
        if (selectedRoles != null && !selectedRoles.isEmpty()) {
            for (Long roleId : selectedRoles) {
                roleRepository.findById(roleId).ifPresent(roles::add);
            }
        }
        // Если не выбрано ни одной роли -  USER по умолчанию
        if (roles.isEmpty()) {
            Role userRole = roleRepository.findByName("ROLE_USER");
            if (userRole != null) {
                roles.add(userRole);
            }
        }

        user.setRoles(roles);
        userRepository.save(user);
    }

    @Override
    @Transactional
    public void updateUser(User user) {
        User existingUser = userRepository.findById(user.getId()).orElse(null);
        if (existingUser != null) {
            // Обновляем данные
            existingUser.setUsername(user.getUsername());
            existingUser.setSurname(user.getSurname());
            existingUser.setAge(user.getAge());
            existingUser.setRoles(user.getRoles());

            // Обновляем пароль только если он был изменен
            String newPassword = user.getPassword();
            if (newPassword != null && !newPassword.isEmpty()) {
                // Проверяем, не является ли это уже зашифрованным паролем
                // BCrypt пароль начинается с $2a$ и имеет длину 60 символов
                if (!newPassword.startsWith("$2a$") || newPassword.length() != 60) {
                    // Это новый пароль - шифруем
                    existingUser.setPassword(passwordEncoder.encode(newPassword));
                    System.out.println("Password updated (encrypted)");
                } else {
                    existingUser.setPassword(newPassword);
                    System.out.println("Password kept as is (already encrypted)");
                }
            } else {
                System.out.println("Password not changed");
            }

            userRepository.save(existingUser);
            System.out.println("User updated successfully with roles: " + existingUser.getRoles());
        }
    }

    @Override
    @Transactional
    public void updateUserWithRoles(Long userId, User userData, List<Long> selectedRoles) {
        User existingUser = userRepository.findById(userId).orElse(null);
        if (existingUser != null) {
            // Сохраняем текущий пароль
            String currentPassword = existingUser.getPassword();
            existingUser.setUsername(userData.getUsername());
            existingUser.setSurname(userData.getSurname());
            existingUser.setAge(userData.getAge());
            // Обновляем пароль только если был введен новый
            if (userData.getPassword() != null && !userData.getPassword().trim().isEmpty()) {
                String newPassword = userData.getPassword();

                if (!newPassword.startsWith("$2a$") || newPassword.length() != 60) {

                    existingUser.setPassword(passwordEncoder.encode(newPassword));
                } else {

                    existingUser.setPassword(newPassword);
                }
            } else {

                existingUser.setPassword(currentPassword);
            }

            // ОБНОВЛЯЕМ РОЛИ
            Set<Role> roles = new HashSet<>();
            if (selectedRoles != null && !selectedRoles.isEmpty()) {
                for (Long roleId : selectedRoles) {
                    roleRepository.findById(roleId).ifPresent(roles::add);
                }
            }

            existingUser.setRoles(roles);
            userRepository.save(existingUser);
        }
    }

    @Override
    @Transactional
    public void deleteUserById(Long id) {
        userRepository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Role> getAllRoles() {
        return roleRepository.findAll();
    }
}