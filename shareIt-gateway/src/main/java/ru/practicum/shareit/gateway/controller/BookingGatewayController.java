package ru.practicum.shareit.gateway.controller;

import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ru.practicum.shareit.gateway.dto.BookingState;
import ru.practicum.shareit.gateway.dto.NewBookingDto;
import ru.practicum.shareit.gateway.client.BookingClient;
import ru.practicum.shareit.gateway.validation.GatewayValidationService;

@RestController
@RequiredArgsConstructor
@RequestMapping("/bookings")
public class BookingGatewayController {
    private final BookingClient bookingClient;
    private final GatewayValidationService validationService;

    @PostMapping
    public ResponseEntity<Object> create(@RequestHeader("X-Sharer-User-Id") @Positive Long userId,
                                         @RequestBody NewBookingDto bookingDto) {
        validationService.validateNewBooking(bookingDto);
        return bookingClient.create(userId, bookingDto);
    }

    @PatchMapping("/{bookingId}")
    public ResponseEntity<Object> approve(@RequestHeader("X-Sharer-User-Id") @Positive Long userId,
                                          @PathVariable @Positive Long bookingId, @RequestParam Boolean approved) {
        return bookingClient.approve(userId, bookingId, approved);
    }

    @GetMapping("/{bookingId}")
    public ResponseEntity<Object> getById(@RequestHeader("X-Sharer-User-Id") @Positive Long userId,
                                          @PathVariable @Positive Long bookingId) {
        return bookingClient.getById(userId, bookingId);
    }

    @GetMapping
    public ResponseEntity<Object> getByBooker(@RequestHeader("X-Sharer-User-Id") @Positive Long userId,
                                              @RequestParam(defaultValue = "ALL") BookingState state) {
        return bookingClient.getByBooker(userId, state.name());
    }

    @GetMapping("/owner")
    public ResponseEntity<Object> getByOwner(@RequestHeader("X-Sharer-User-Id") @Positive Long userId,
                                             @RequestParam(defaultValue = "ALL") BookingState state) {
        return bookingClient.getByOwner(userId, state.name());
    }
}
