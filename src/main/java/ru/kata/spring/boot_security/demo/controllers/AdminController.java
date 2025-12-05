package ru.kata.spring.boot_security.demo.controllers;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import ru.kata.spring.boot_security.demo.entities.User;
import ru.kata.spring.boot_security.demo.service.UserService;
import java.util.List;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private final UserService userService;

    public AdminController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping
    public String adminPage(Model model, @AuthenticationPrincipal UserDetails userDetails) {
        List<User> users = userService.index();
        model.addAttribute("users", users);
        model.addAttribute("allRoles", userService.getAllRoles());
        model.addAttribute("newUser", new User());
        model.addAttribute("currentUsername", userDetails.getUsername());
        return "admin-page";
    }


    @PostMapping("/add")
    public String addUser(@ModelAttribute("newUser") User user,
                          @RequestParam(value = "selectedRoles", required = false) List<Long> selectedRoles) {

        userService.addUserWithRoles(user, selectedRoles);
        return "redirect:/admin";
    }

    @PostMapping("/update")
    public String updateUser(@ModelAttribute User user,
                             @RequestParam(value = "selectedRoles", required = false) List<Long> selectedRoles) {

        userService.updateUserWithRoles(user.getId(), user, selectedRoles);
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
        List<ru.kata.spring.boot_security.demo.entities.Role> allRoles = userService.getAllRoles();
        StringBuilder sb = new StringBuilder();
        sb.append("=== ROLE IDs in database ===<br>");
        for (ru.kata.spring.boot_security.demo.entities.Role role : allRoles) {
            sb.append("ID: ").append(role.getId())
                    .append(" | Name: ").append(role.getName())
                    .append("<br>");
        }
        sb.append("============================");
        return sb.toString();
    }
}