package ru.practicum.shareit.item;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import ru.practicum.shareit.booking.BookingService;
import ru.practicum.shareit.item.dto.CommentDto;
import ru.practicum.shareit.item.dto.ItemDto;
import ru.practicum.shareit.item.model.Comment;
import ru.practicum.shareit.item.model.Item;

import java.util.List;

/**
 * TODO Sprint add-controllers.
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/items")
public class ItemController {
    private final ItemService itemService;
    private final BookingService bookingService;

    @PostMapping
    public ItemDto createItem(@RequestHeader("X-Sharer-User-Id") Long userId, @RequestBody ItemDto itemDto) {
        Item item = ItemMapper.toItem(itemDto);
        item = itemService.createItem(item, userId);
        return ItemMapper.toItemDto(item);
    }

    @GetMapping("/{itemId}")
    public ItemDto getItemById(@PathVariable("itemId") Long itemId) {
        Item item = itemService.getItemById(itemId);
        ItemDto dto = ItemMapper.toItemDto(item);

        List<CommentDto> comments = itemService.getCommentsByItemId(itemId)
                .stream().map(CommentMapper::toCommentDto).toList();
        dto.setComments(comments);
        return dto;
    }

    @GetMapping
    public List<ItemDto> getItems(@RequestHeader("X-Sharer-User-Id") Long userId) {
        List<Item> items = itemService.getItems(userId);
        return items.stream().map(item -> {
                    ItemDto dto = ItemMapper.toItemDto(item);
                    dto.setLastBooking(bookingService.getLastBooking(item.getId()));
                    dto.setNextBooking(bookingService.getNextBooking(item.getId()));
                    List<CommentDto> comments = itemService.getCommentsByItemId(item.getId())
                            .stream().map(CommentMapper::toCommentDto).toList();
                    dto.setComments(comments);
                    return dto;
                })
                .toList();
    }

    @PatchMapping("/{itemId}")
    public ItemDto updateItem(@RequestHeader("X-Sharer-User-Id") Long userId, @PathVariable("itemId") Long itemId, @RequestBody ItemDto itemDto) {
        Item item = ItemMapper.toItem(itemDto);
        item.setId(itemId);
        item = itemService.updateItem(item, userId);
        return ItemMapper.toItemDto(item);
    }

    @GetMapping("/search")
    public List<ItemDto> searchItem(@RequestParam("text") String text) {
        List<Item> items = itemService.searchItem(text);
        return items.stream().map(ItemMapper::toItemDto).toList();
    }

    @PostMapping("/{itemId}/comment")
    public CommentDto createComment(@PathVariable("itemId") Long itemId, @RequestHeader("X-Sharer-User-Id") Long userId, @RequestBody CommentDto commentDto) {
        Comment comment = itemService.createComment(itemId, userId, commentDto.getText());
        return CommentMapper.toCommentDto(comment);
    }
}
