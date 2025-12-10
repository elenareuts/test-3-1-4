package ru.kata.spring.boot_security.demo.controllers;


import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.annotation.*;
import ru.kata.spring.boot_security.demo.DTO.UserDTO;
import ru.kata.spring.boot_security.demo.Util.UserNotCreatedException;
import ru.kata.spring.boot_security.demo.Util.UserNotFoundException;
import ru.kata.spring.boot_security.demo.entities.Role;
import ru.kata.spring.boot_security.demo.entities.User;
import ru.kata.spring.boot_security.demo.repositories.RoleRepository;
import ru.kata.spring.boot_security.demo.service.UserService;

import javax.validation.Valid;
import java.util.ArrayList;
import java.util.List;

@org.springframework.web.bind.annotation.RestController
@RequestMapping("/api")
public class RestController {
    private final UserService userService;
    private final ModelMapper modelMapper;
    private final RoleRepository roleRepository;


    @Autowired
    public RestController(UserService userService, ModelMapper modelMapper, RoleRepository roleRepository) {
        this.userService = userService;
        this.modelMapper = modelMapper;
        this.roleRepository = roleRepository;
    }
    @GetMapping
    public List <User> getUsers () {
        //список всех пользователей
    return userService.index();
}
    @GetMapping("/{id}")
    public User getUsers (@PathVariable("id") Long id) {
        //конкретный пользователь по id
        if (userService.findById(id)==null){
            throw new UserNotFoundException("There is no user with ID = " + id + " in Database") ;
        }
        return userService.findById(id);
    }

    @PostMapping
    public ResponseEntity <HttpStatus> create (@RequestBody @Valid UserDTO userDTO, BindingResult bindingResult) {
            //добавление нового пользователя через DTO-слой
        if (bindingResult.hasErrors()) {
            StringBuilder errorMessage = new StringBuilder();
            List <FieldError> errors = bindingResult.getFieldErrors();
            for (FieldError error: errors) {
                errorMessage.append(error.getField())
                        . append(" - ").append(error.getDefaultMessage())
                        .append(";");
            }
            throw new UserNotCreatedException(errorMessage.toString());
        }
        userService.addUser(convertToUser(userDTO));
        return ResponseEntity.ok(HttpStatus.OK);

        //{
        //  "age": 30,
        //  "username": "Username",
        //  "surname": "Surname",
        //  "password": "100",
        //  "roles": ["ROLE_ADMIN", "ROLE_USER"]
        //}     - Json для добавления
    }

    @PutMapping("/{id}")
    public ResponseEntity<HttpStatus> update(@PathVariable("id") Long id,
                                    @RequestBody @Valid UserDTO userDTO,
                                    BindingResult bindingResult) {

        //изменение пользователя
        if (bindingResult.hasErrors()) {
            StringBuilder errorMessage = new StringBuilder();
            for (FieldError error : bindingResult.getFieldErrors()) {
                errorMessage.append(error.getField())
                        .append(" - ").append(error.getDefaultMessage())
                        .append("; ");
            }
            throw new UserNotCreatedException(errorMessage.toString());
        }
        User existingUser = userService.findById(id);
        if (existingUser == null) {
            throw new UserNotFoundException("User with ID = " + id + " not found");
        }
        User updatedUser = convertToUser(userDTO); // преобразование DTO в User
        updatedUser.setId(id); // чтобы было понятно, что это существующий пользователь
        userService.updateUser(updatedUser); // вызов метода обновления в сервисе
        return ResponseEntity.ok(HttpStatus.OK);
    }

    @DeleteMapping("/{id}")
    public String delete (@PathVariable Long id) {
        //удаление пользователя
        User user =userService.findById(id);
        if (user == null){
            throw new UserNotFoundException("User with ID = " + id + " not found");
        }
        userService.deleteUserById(id);
        return "User with ID = " + id + " was deleted";
    }




    private User convertToUser(UserDTO userDTO) {
        //доп метод конвертации User в UserDTO

        User user = modelMapper.map(userDTO, User.class);
        if (userDTO.getRoles() != null && !userDTO.getRoles().isEmpty()) {
            List<Role> roleEntities = new ArrayList<>();
            for (String roleName : userDTO.getRoles()) {
                Role role = roleRepository.findByName(roleName);
                if (role == null) {
                    throw new RuntimeException("Role not found: " + roleName);
                }
                roleEntities.add(role);
            }
            user.setRoles(roleEntities);
        } else {
            throw new RuntimeException("Roles list is null or empty");
        }
        return user;
    }

    private UserDTO convertToUserDTO(User user) {
        //доп метод конвертации User в UserDTO

        return modelMapper.map(user, UserDTO.class);
    }
}
