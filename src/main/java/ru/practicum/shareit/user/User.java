package ru.practicum.shareit.user;

import jakarta.validation.constraints.Email;
import lombok.Data;

/**
 * TODO Sprint add-controllers.
 */
@Data
public class User {
    private Long id;
    @Email
    private String email;
    private String name;
}
