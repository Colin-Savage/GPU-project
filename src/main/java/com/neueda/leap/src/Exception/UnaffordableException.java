package com.neueda.leap.src.Exception;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.UNPROCESSABLE_ENTITY)
public class UnaffordableException extends RuntimeException {
    public UnaffordableException(String message) {
        super(message);
    }
}
