package ru.practicum.shareit.user;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ru.practicum.shareit.exception.UserNotFoundException;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {
    private final UserRepository userRepository;

    @Override
    public User createUser(User user) {
        if (user.getName() == null || user.getEmail() == null || user.getName().isBlank() || user.getEmail().isBlank()) {
            throw new IllegalArgumentException("Имя и email пользователя не могут быть пустыми");
        }
        if (userRepository.existsByEmail(user.getEmail())) {
            throw new IllegalArgumentException("Пользователь с email " + user.getEmail() + " уже существует");
        }
        return userRepository.save(user);
    }

    @Override
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    @Override
    public User getUserById(Long id) {
        return userRepository.findById(id).orElseThrow(() -> new UserNotFoundException("Пользователь с id " + id + " не найден"));
    }

    @Override
    public User updateUser(User newUser) {
        User oldUser = getUserById(newUser.getId());

        if (newUser.getName() != null) {
            oldUser.setName(newUser.getName());
        }
        if (newUser.getEmail() != null) {
            if (!newUser.getEmail().equals(oldUser.getEmail()) && userRepository.existsByEmail(newUser.getEmail())) {
                throw new IllegalArgumentException("Пользователь с email " + newUser.getEmail() + " уже существует");
            }
            oldUser.setEmail(newUser.getEmail());
        }
        return userRepository.save(oldUser);
    }

    @Override
    public void deleteUserById(Long userId) {
        if (userRepository.existsById(userId)) {
            userRepository.deleteById(userId);
        } else {
            throw new UserNotFoundException("Пользователь с id " + userId + " не найден");
        }
    }
}
