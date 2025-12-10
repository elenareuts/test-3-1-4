package ru.kata.spring.boot_security.demo.Util;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

@ControllerAdvice
public class GlobalUserExceotionHandler {

    //специальный класс, в который вынесены методы обработки исключений
    @ExceptionHandler
    public ResponseEntity<UserException> handleException (UserNotFoundException exception) {
        UserException data = new UserException();
        data.setMessage(exception.getMessage());
        return new ResponseEntity<>(data, HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler
    public ResponseEntity <UserException> handleException (Exception exception) {
        UserException data = new UserException();
        data.setMessage(exception.getMessage());
        return new ResponseEntity<>(data, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler
    public ResponseEntity <UserException> handleException (UserNotCreatedException exception) {
        UserException data = new UserException();
        data.setMessage(exception.getMessage());
        return new ResponseEntity<>(data, HttpStatus.BAD_REQUEST);
    }


}
