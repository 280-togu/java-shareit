package ru.practicum.shareit.gateway.controller;

import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ru.practicum.shareit.gateway.client.ItemRequestClient;
import ru.practicum.shareit.gateway.validation.GatewayValidationService;
import ru.practicum.shareit.gateway.dto.NewItemRequestDto;

@RestController
@RequiredArgsConstructor
@RequestMapping("/requests")
public class ItemRequestGatewayController {
    private final ItemRequestClient itemRequestClient;
    private final GatewayValidationService validationService;

    @PostMapping
    public ResponseEntity<Object> create(@RequestHeader("X-Sharer-User-Id") @Positive Long userId,
                                         @RequestBody NewItemRequestDto requestDto) {
        validationService.validateNewRequest(requestDto);
        return itemRequestClient.create(userId, requestDto);
    }

    @GetMapping
    public ResponseEntity<Object> getByRequester(@RequestHeader("X-Sharer-User-Id") @Positive Long userId) {
        return itemRequestClient.getByRequester(userId);
    }

    @GetMapping("/all")
    public ResponseEntity<Object> getOtherRequests(@RequestHeader("X-Sharer-User-Id") @Positive Long userId) {
        return itemRequestClient.getOtherRequests(userId);
    }

    @GetMapping("/{requestId}")
    public ResponseEntity<Object> getById(@PathVariable @Positive Long requestId) {
        return itemRequestClient.getById(requestId);
    }
}
