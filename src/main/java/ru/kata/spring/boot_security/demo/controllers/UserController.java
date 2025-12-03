package ru.kata.spring.boot_security.demo.controllers;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import ru.kata.spring.boot_security.demo.entities.User;
import ru.kata.spring.boot_security.demo.repositories.UserRepository;
import ru.kata.spring.boot_security.demo.service.UserService;

import java.util.List;

@Controller
@RequestMapping("/user")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping
    public String userPage(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        // Получаем всех пользователей и находим текущего по username
        List<User> allUsers = userService.index();
        User currentUser = null;

        for (User user : allUsers) {
            if (user.getUsername().equals(userDetails.getUsername())) {
                currentUser = user;
                break;
            }
        }

        model.addAttribute("user", currentUser);
        return "user-page";
    }
}