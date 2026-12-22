package ru.practicum.shareit.item;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ru.practicum.shareit.booking.BookingRepository;
import ru.practicum.shareit.booking.BookingStatus;
import ru.practicum.shareit.exception.BadRequestException;
import ru.practicum.shareit.exception.ItemAccessDeniedException;
import ru.practicum.shareit.exception.ItemNotFoundException;
import ru.practicum.shareit.item.model.Comment;
import ru.practicum.shareit.item.model.Item;
import ru.practicum.shareit.user.User;
import ru.practicum.shareit.user.UserService;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ItemServiceImpl implements ItemService {
    private final UserService userService;
    private final ItemRepository itemRepository;
    private final CommentRepository commentRepository;
    private final BookingRepository bookingRepository;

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
        item.setUser(userService.getUserById(userId));
        return itemRepository.save(item);
    }

    @Override
    public Item getItemById(Long itemId) {
        return itemRepository.findById(itemId).orElseThrow(() -> new ItemNotFoundException("Вещь с id " + itemId + " не найдена"));
    }

    @Override
    public List<Item> getItems(Long userId) {
        userService.getUserById(userId);
        return itemRepository.findByUserId(userId);
    }

    @Override
    public List<Item> searchItem(String text) {
        if (text == null || text.isBlank()) {
            return List.of();
        }
        String searchText = text.trim().toLowerCase();
        return itemRepository.searchAvailableItems(searchText);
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
        return itemRepository.save(oldItem);
    }

    @Override
    public Comment createComment(Long itemId, Long userId, String text) {
        if (text == null || text.isBlank() || text.length() > 1024) {
            throw new BadRequestException("Текст отзыва должен содержать от 1 до 1024 символов");
        }
        Item item = getItemById(itemId);
        User user = userService.getUserById(userId);
        if (!bookingRepository.existsByItem_IdAndBooker_IdAndStatusAndEndBefore(
                itemId, userId, BookingStatus.APPROVED, LocalDateTime.now())) {
            throw new BadRequestException("Оставить отзыв можно после завершённой аренды");
        }
        Comment comment = new Comment();
        comment.setText(text);
        comment.setItem(item);
        comment.setAuthor(user);
        comment.setCommentDate(LocalDateTime.now());

        return  commentRepository.save(comment);
    }

    @Override
    public List<Comment> getCommentsByItemId(Long itemId) {
        getItemById(itemId);
        return  commentRepository.findByItem_IdOrderByCommentDateDesc(itemId);
    }

    @Override
    public List<Comment> getCommentsByItemIds(List<Long> itemIds) {
        return commentRepository.findByItem_IdInOrderByCommentDateDesc(itemIds);
    }
}
