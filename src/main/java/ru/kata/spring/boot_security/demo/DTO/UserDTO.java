package ru.kata.spring.boot_security.demo.DTO;

import java.util.List;

public class UserDTO {
//новый слой, чтобы не работать напрямую с сущностью
    private int age;
    private String username;
    private String surname;
    private String password;
    private List<String> roles;

    public UserDTO() {
    }

    public UserDTO(int age, String username, String surname, String password, List<String> roles) {
        this.age = age;
        this.username = username;
        this.surname = surname;
        this.password = password;
        this.roles = roles;
    }

    public int getAge() {
        return age;
    }

    public void setAge(int age) {
        this.age = age;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getSurname() {
        return surname;
    }

    public void setSurname(String surname) {
        this.surname = surname;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public List<String> getRoles() {
        return roles;
    }

    public void setRoles(List<String> roles) {
        this.roles = roles;
    }
}
