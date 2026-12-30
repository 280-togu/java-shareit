package ru.practicum.shareit.gateway.validation;

import org.junit.jupiter.api.Test;
import ru.practicum.shareit.gateway.dto.NewBookingDto;
import ru.practicum.shareit.gateway.dto.ItemDto;
import ru.practicum.shareit.gateway.dto.NewItemRequestDto;
import ru.practicum.shareit.gateway.dto.UserDto;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

class GatewayValidationServiceTest {
    private final GatewayValidationService validationService = new GatewayValidationService();

    @Test
    void acceptsValidUser() {
        UserDto userDto = new UserDto();
        userDto.setName("Alex");
        userDto.setEmail("alex@example.com");

        assertDoesNotThrow(() -> validationService.validateNewUser(userDto));
    }

    @Test
    void rejectsMalformedEmail() {
        UserDto userDto = new UserDto();
        userDto.setName("Alex");
        userDto.setEmail("alex.example.com");

        assertThrows(GatewayValidationException.class, () -> validationService.validateNewUser(userDto));
    }

    @Test
    void allowsItemWithoutRequestId() {
        ItemDto itemDto = new ItemDto();
        itemDto.setName("Drill");
        itemDto.setDescription("A working drill");
        itemDto.setAvailable(true);

        assertDoesNotThrow(() -> validationService.validateNewItem(itemDto));
    }

    @Test
    void rejectsBookingWithEndBeforeStart() {
        NewBookingDto bookingDto = new NewBookingDto();
        bookingDto.setItemId(1L);
        bookingDto.setStart(LocalDateTime.now().plusDays(2));
        bookingDto.setEnd(LocalDateTime.now().plusDays(1));

        assertThrows(GatewayValidationException.class, () -> validationService.validateNewBooking(bookingDto));
    }

    @Test
    void rejectsBlankRequestDescription() {
        NewItemRequestDto requestDto = new NewItemRequestDto();
        requestDto.setDescription("   ");

        assertThrows(GatewayValidationException.class, () -> validationService.validateNewRequest(requestDto));
    }
}
