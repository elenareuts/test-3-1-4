package ru.kata.spring.boot_security.demo.controllers;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import ru.kata.spring.boot_security.demo.entities.Role;
import ru.kata.spring.boot_security.demo.entities.User;
import ru.kata.spring.boot_security.demo.repositories.RoleRepository;
import ru.kata.spring.boot_security.demo.repositories.UserRepository;
import ru.kata.spring.boot_security.demo.service.UserService;


import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private final UserService userService;
    private final RoleRepository roleRepository;

    public AdminController(UserService userService, RoleRepository roleRepository) {
        this.userService = userService;
        this.roleRepository = roleRepository;
    }

    @GetMapping
    public String adminPage(Model model, @AuthenticationPrincipal UserDetails userDetails) {
        List<User> users = userService.index();
        List<Role> allRoles = roleRepository.findAll();

        // Отладочная информация в консоль
        System.out.println("=== DEBUG ROLE IDs ===");
        for (Role role : allRoles) {
            System.out.println("Role: " + role.getName() + " | ID: " + role.getId());
        }
        System.out.println("======================");

        model.addAttribute("users", users);
        model.addAttribute("allRoles", allRoles);
        model.addAttribute("newUser", new User());
        model.addAttribute("currentUsername", userDetails.getUsername());

        return "admin-page";
    }

    @GetMapping("/users")
    public String showUsersTable(Model model) {
        List<User> users = userService.index();
        model.addAttribute("users", users);
        return "admin-page :: users-table";
    }

    @GetMapping("/new")
    public String showNewUserForm(Model model) {
        List<Role> allRoles = roleRepository.findAll();
        model.addAttribute("newUser", new User());
        model.addAttribute("allRoles", allRoles);
        return "admin-page :: new-user-form";
    }

    @PostMapping("/add")
    public String addUser(@ModelAttribute("newUser") User user,
                          @RequestParam(value = "selectedRoles", required = false) List<Long> selectedRoles) {

        System.out.println("=== DEBUG: Adding new user ===");
        System.out.println("Username: " + user.getUsername());
        System.out.println("Selected roles IDs: " + selectedRoles);

        Set<Role> roles = new HashSet<>();

        if (selectedRoles != null && !selectedRoles.isEmpty()) {
            for (Long roleId : selectedRoles) {
                System.out.println("Looking for role with ID: " + roleId);
                roleRepository.findById(roleId).ifPresent(role -> {
                    System.out.println("Found role: " + role.getName() + " (ID: " + role.getId() + ")");
                    roles.add(role);
                });
            }
        } else {
            System.out.println("No roles selected - will add default USER role");
        }

        // Если не выбрано ни одной роли - устанавливаем USER по умолчанию
        if (roles.isEmpty()) {
            Role userRole = roleRepository.findByName("ROLE_USER");
            if (userRole != null) {
                roles.add(userRole);
                System.out.println("Added default USER role");
            }
        }

        user.setRoles(roles);
        System.out.println("Final roles for new user: " + roles);

        userService.addUser(user);

        return "redirect:/admin";
    }

    @PostMapping("/update")
    public String updateUser(@ModelAttribute User user,
                             @RequestParam(value = "selectedRoles", required = false) List<Long> selectedRoles) {

        System.out.println("=== DEBUG: Updating user ===");
        System.out.println("User ID: " + user.getId());
        System.out.println("Selected roles IDs: " + selectedRoles);

        User existingUser = userService.findById(user.getId());
        if (existingUser != null) {
            // Сохраняем текущий пароль
            String currentPassword = existingUser.getPassword();

            // Обновляем базовые поля
            existingUser.setUsername(user.getUsername());
            existingUser.setSurname(user.getSurname());
            existingUser.setAge(user.getAge());

            // Обновляем пароль только если был введен новый
            if (user.getPassword() != null && !user.getPassword().trim().isEmpty()) {
                existingUser.setPassword(user.getPassword());
            } else {
                // Сохраняем старый пароль
                existingUser.setPassword(currentPassword);
            }

            // ОБНОВЛЯЕМ РОЛИ - КЛЮЧЕВОЕ ИСПРАВЛЕНИЕ!
            Set<Role> roles = new HashSet<>();
            if (selectedRoles != null && !selectedRoles.isEmpty()) {
                for (Long roleId : selectedRoles) {
                    roleRepository.findById(roleId).ifPresent(role -> {
                        System.out.println("Adding role: " + role.getName() + " (ID: " + role.getId() + ")");
                        roles.add(role);
                    });
                }
            }
            // Если ничего не выбрано - пользователь будет без ролей
            // (можно добавить USER по умолчанию, если нужно)

            System.out.println("New roles for user: " + roles);
            existingUser.setRoles(roles);

            userService.updateUser(existingUser);
        }

        return "redirect:/admin";
    }

    @PostMapping("/delete/{id}")
    public String deleteUser(@PathVariable("id") Long id) {
        userService.deleteUserById(id);
        return "redirect:/admin";
    }

    // Отладочный endpoint для проверки ID ролей
    @GetMapping("/debug/roles")
    @ResponseBody
    public String debugRoles() {
        List<Role> allRoles = roleRepository.findAll();
        StringBuilder sb = new StringBuilder();
        sb.append("=== ROLE IDs in database ===<br>");
        for (Role role : allRoles) {
            sb.append("ID: ").append(role.getId())
                    .append(" | Name: ").append(role.getName())
                    .append("<br>");
        }
        sb.append("============================");
        return sb.toString();
    }
}