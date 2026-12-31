package ru.practicum.shareit.gateway.validation;

import org.springframework.stereotype.Service;
import ru.practicum.shareit.gateway.dto.NewBookingDto;
import ru.practicum.shareit.gateway.dto.CommentDto;
import ru.practicum.shareit.gateway.dto.ItemDto;
import ru.practicum.shareit.gateway.dto.NewItemRequestDto;
import ru.practicum.shareit.gateway.dto.UserDto;

import java.time.LocalDateTime;

@Service
public class GatewayValidationService {
    public void validateNewUser(UserDto userDto) {
        if (userDto == null) {
            throw new GatewayValidationException("Пользователь не может быть пустым");
        }
        validateName(userDto.getName());
        validateEmail(userDto.getEmail());
    }

    public void validateUserUpdate(UserDto userDto) {
        if (userDto == null) {
            throw new GatewayValidationException("Данные пользователя не могут быть пустыми");
        }
        if (userDto.getName() != null) {
            validateName(userDto.getName());
        }
        if (userDto.getEmail() != null) {
            validateEmail(userDto.getEmail());
        }
    }

    public void validateNewItem(ItemDto itemDto) {
        if (itemDto == null) {
            throw new GatewayValidationException("Вещь не может быть пустой");
        }
        validateText(itemDto.getName(), "Название", 255, true);
        validateText(itemDto.getDescription(), "Описание", 512, true);
        if (itemDto.getAvailable() == null) {
            throw new GatewayValidationException("Статус доступности вещи обязателен");
        }
        if (itemDto.getRequestId() != null && itemDto.getRequestId() <= 0) {
            throw new GatewayValidationException("requestId должен быть положительным числом");
        }
    }

    public void validateItemUpdate(ItemDto itemDto) {
        if (itemDto == null) {
            throw new GatewayValidationException("Данные вещи не могут быть пустыми");
        }
        if (itemDto.getName() != null) {
            validateText(itemDto.getName(), "Название", 255, false);
        }
        if (itemDto.getDescription() != null) {
            validateText(itemDto.getDescription(), "Описание", 512, false);
        }
    }

    public void validateNewBooking(NewBookingDto bookingDto) {
        if (bookingDto == null || bookingDto.getItemId() == null
                || bookingDto.getStart() == null || bookingDto.getEnd() == null) {
            throw new GatewayValidationException("Вещь, дата начала и дата окончания обязательны");
        }
        if (bookingDto.getItemId() <= 0) {
            throw new GatewayValidationException("itemId должен быть положительным числом");
        }
        if (!bookingDto.getStart().isBefore(bookingDto.getEnd())) {
            throw new GatewayValidationException("Дата начала должна быть раньше даты окончания");
        }
        if (bookingDto.getStart().isBefore(LocalDateTime.now())) {
            throw new GatewayValidationException("Дата начала бронирования не может быть в прошлом");
        }
    }

    public void validateComment(CommentDto commentDto) {
        if (commentDto == null) {
            throw new GatewayValidationException("Комментарий не может быть пустым");
        }
        validateText(commentDto.getText(), "Текст отзыва", 1024, true);
    }

    public void validateNewRequest(NewItemRequestDto requestDto) {
        if (requestDto == null) {
            throw new GatewayValidationException("Запрос вещи не может быть пустым");
        }
        validateText(requestDto.getDescription(), "Описание запроса", 1024, true);
    }

    private void validateName(String name) {
        validateText(name, "Имя", 255, true);
    }

    private void validateEmail(String email) {
        validateText(email, "Email", 512, true);
        if (!email.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {
            throw new GatewayValidationException("Некорректный email");
        }
    }

    private void validateText(String value, String fieldName, int maxLength, boolean required) {
        if (value == null) {
            if (required) {
                throw new GatewayValidationException(fieldName + " обязателен");
            }
            return;
        }
        if (value.isBlank()) {
            throw new GatewayValidationException(fieldName + " не может быть пустым");
        }
        if (value.length() > maxLength) {
            throw new GatewayValidationException(fieldName + " превышает допустимую длину " + maxLength);
        }
    }
}
