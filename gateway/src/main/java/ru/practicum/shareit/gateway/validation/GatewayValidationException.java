package ru.practicum.shareit.gateway.validation;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.BAD_REQUEST)
public class GatewayValidationException extends RuntimeException {
    public GatewayValidationException(String message) {
        super(message);
    }
}
