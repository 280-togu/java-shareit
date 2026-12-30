package ru.practicum.shareit.gateway.controller;

import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ru.practicum.shareit.gateway.client.UserClient;
import ru.practicum.shareit.gateway.validation.GatewayValidationService;
import ru.practicum.shareit.gateway.dto.UserDto;

@RestController
@RequiredArgsConstructor
@RequestMapping("/users")
public class UserGatewayController {
    private final UserClient userClient;
    private final GatewayValidationService validationService;

    @PostMapping
    public ResponseEntity<Object> create(@RequestBody UserDto userDto) {
        validationService.validateNewUser(userDto);
        return userClient.create(userDto);
    }

    @PatchMapping("/{userId}")
    public ResponseEntity<Object> update(@PathVariable @Positive Long userId, @RequestBody UserDto userDto) {
        validationService.validateUserUpdate(userDto);
        return userClient.update(userId, userDto);
    }

    @GetMapping
    public ResponseEntity<Object> getAll() {
        return userClient.getAll();
    }

    @GetMapping("/{userId}")
    public ResponseEntity<Object> getById(@PathVariable @Positive Long userId) {
        return userClient.getById(userId);
    }

    @DeleteMapping("/{userId}")
    public ResponseEntity<Object> delete(@PathVariable @Positive Long userId) {
        return userClient.delete(userId);
    }
}
