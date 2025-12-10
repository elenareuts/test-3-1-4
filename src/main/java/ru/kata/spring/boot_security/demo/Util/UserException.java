package ru.kata.spring.boot_security.demo.Util;

public class UserException {
    private String message;

    public UserException() {
    }

    public UserException(String message) {
        this.message = message;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
