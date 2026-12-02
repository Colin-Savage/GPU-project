package com.neueda.leap.src.Exception;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.SERVICE_UNAVAILABLE)
public class FauxnanceException extends RuntimeException {
    public FauxnanceException(String message) {
        super(message);
    }

    public FauxnanceException(String message, Throwable cause) {
        super(message, cause);
    }
}
