package ru.practicum.shareit.gateway.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class NewBookingDto {
    private Long itemId;
    private LocalDateTime start;
    private LocalDateTime end;
}
