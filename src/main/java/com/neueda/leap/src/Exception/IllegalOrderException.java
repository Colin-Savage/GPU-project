package com.neueda.leap.src.Exception;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.BAD_REQUEST)
public class IllegalOrderException extends RuntimeException {
    public IllegalOrderException(String message) {
        super(message);
    }
}
