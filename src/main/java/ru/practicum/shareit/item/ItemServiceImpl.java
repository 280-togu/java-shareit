package ru.practicum.shareit.item;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ru.practicum.shareit.exception.ItemAccessDeniedException;
import ru.practicum.shareit.exception.ItemNotFoundException;
import ru.practicum.shareit.item.model.Item;
import ru.practicum.shareit.user.UserService;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class ItemServiceImpl implements ItemService {
    private final UserService userService;
    private final Map<Long, Item> items = new HashMap<>();
    private Long nextId = 1L;

    @Override
    public Item createItem(Item item, Long userId) {
        if (item.getName() == null || item.getName().isBlank()) {
            throw new IllegalArgumentException("Название вещи не может быть пустым");
        }
        if (item.getDescription() == null || item.getDescription().isBlank()) {
            throw new IllegalArgumentException("Описание вещи не может быть пустым");
        }
        if (item.getAvailable() == null) {
            throw new IllegalArgumentException("Статус доступности вещи не может быть пустым");
        }
        item.setId(nextId++);
        item.setUser(userService.getUserById(userId));
        items.put(item.getId(), item);
        return item;
    }

    @Override
    public Item getItemById(Long itemId) {
        if (items.containsKey(itemId)) {
            return items.get(itemId);
        } else {
            throw new ItemNotFoundException("Вещь с id " + itemId + " не найдена");
        }
    }

    @Override
    public List<Item> getItems(Long userId) {
        userService.getUserById(userId);
        return items.values().stream()
                .filter(item -> item.getUser().getId().equals(userId))
                .toList();
    }

    @Override
    public List<Item> searchItem(String text) {
        if (text == null || text.isBlank()) {
            return List.of();
        }
        String searchText = text.trim().toLowerCase();
        return items.values().stream()
                .filter(item -> item.getAvailable() != null && item.getAvailable()
                        && (item.getName().toLowerCase().contains(searchText)
                        || item.getDescription().toLowerCase().contains(searchText)))
                .toList();
    }

    @Override
    public Item updateItem(Item item, Long userId) {
        Item oldItem = getItemById(item.getId());
        if (!oldItem.getUser().getId().equals(userId)) {
            throw new ItemAccessDeniedException("Пользователь не является владельцем вещи");
        }
        if (item.getName() != null) {
            oldItem.setName(item.getName());
        }
        if (item.getDescription() != null) {
            oldItem.setDescription(item.getDescription());
        }
        if (item.getAvailable() != null) {
            oldItem.setAvailable(item.getAvailable());
        }
        return oldItem;
    }
}
