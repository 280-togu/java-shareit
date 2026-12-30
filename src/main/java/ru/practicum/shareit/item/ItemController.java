package ru.practicum.shareit.item;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import ru.practicum.shareit.booking.Booking;
import ru.practicum.shareit.booking.BookingService;
import ru.practicum.shareit.item.dto.CommentDto;
import ru.practicum.shareit.item.dto.ItemDto;
import ru.practicum.shareit.item.model.Comment;
import ru.practicum.shareit.item.model.Item;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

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
        List<Long> itemIds = items.stream().map(Item::getId).toList();
        List<Comment> itemComments = itemService.getCommentsByItemIds(itemIds);
        Map<Long, List<Comment>> commentsByItemId = itemComments.stream()
                .collect(Collectors.groupingBy(comment -> comment.getItem().getId()));
        Map<Long, List<Booking>> bookingsByItemId = bookingService.getApprovedBookingsByItemIds(itemIds).stream()
                .collect(Collectors.groupingBy(booking -> booking.getItem().getId()));
        LocalDateTime now = LocalDateTime.now();

        return items.stream().map(item -> {
                    List<Booking> itemBookings = bookingsByItemId.getOrDefault(item.getId(), List.of());
                    ItemDto dto = ItemMapper.toItemDto(item);
                    LocalDateTime lastBooking = itemBookings.stream()
                            .map(Booking::getStart)
                            .filter(start -> start.isBefore(now))
                            .max(LocalDateTime::compareTo)
                            .orElse(null);

                    dto.setLastBooking(lastBooking);
                    LocalDateTime nextBooking = itemBookings.stream()
                            .map(Booking::getStart)
                            .filter(start -> start.isAfter(now))
                            .min(LocalDateTime::compareTo)
                            .orElse(null);

                    dto.setNextBooking(nextBooking);
                    List<CommentDto> comments = commentsByItemId
                            .getOrDefault(item.getId(), List.of())
                            .stream()
                            .map(CommentMapper::toCommentDto)
                            .toList();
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
