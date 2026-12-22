package ru.practicum.shareit.item;

import ru.practicum.shareit.item.model.Comment;
import ru.practicum.shareit.item.model.Item;

import java.util.List;

public interface ItemService {
    Item createItem(Item item, Long userId);

    Item updateItem(Item item, Long userId);

    Item getItemById(Long itemId);

    List<Item> getItems(Long userId);

    List<Item> searchItem(String text);

    Comment createComment(Long itemId, Long userId, String text);

    List<Comment> getCommentsByItemId(Long itemId);

    List<Comment> getCommentsByItemIds(List<Long> itemIds);
}