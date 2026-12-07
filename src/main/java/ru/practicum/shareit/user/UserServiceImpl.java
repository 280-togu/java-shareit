package ru.practicum.shareit.user;

import org.springframework.stereotype.Service;
import ru.practicum.shareit.exception.UserNotFoundException;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class UserServiceImpl implements UserService {
    private final Map<Long, User> users = new HashMap<>();
    private Long nextId = 1L;

    @Override
    public User createUser(User user) {
        if (user.getName() == null || user.getEmail() == null) {
            throw new IllegalArgumentException("Имя и email пользователя не могут быть пустыми");
        }
        if (users.values().stream().anyMatch(u -> u.getEmail().equals(user.getEmail()))) {
            throw new IllegalArgumentException("Пользователь с email " + user.getEmail() + " уже существует");
        }
        user.setId(nextId++);
        users.put(user.getId(), user);
        return user;
    }

    @Override
    public List<User> getAllUsers() {
        return List.copyOf(users.values());
    }

    @Override
    public User getUserById(Long id) {
        if (users.containsKey(id)) {
            return users.get(id);
        } else {
            throw new UserNotFoundException("Пользователь с id " + id + " не найден");
        }
    }

    @Override
    public User updateUser(User newUser) {
        User oldUser = getUserById(newUser.getId());

        if (newUser.getName() != null) {
            oldUser.setName(newUser.getName());
        }
        if (newUser.getEmail() != null) {
            if (users.values().stream().anyMatch(u -> u.getEmail().equals(newUser.getEmail())
                    && !u.getId().equals(oldUser.getId()))) {
                throw new IllegalArgumentException("Пользователь с email " + newUser.getEmail() + " уже существует");
            }
            oldUser.setEmail(newUser.getEmail());
        }
        return oldUser;
    }

    @Override
    public void deleteUserById(Long userId) {
        if (users.containsKey(userId)) {
            users.remove(userId);
        } else {
            throw new IllegalArgumentException("Пользователь с id " + userId + " не найден");
        }
    }
}
