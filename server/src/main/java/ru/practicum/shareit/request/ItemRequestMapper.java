package ru.practicum.shareit.request;

import ru.practicum.shareit.item.model.Item;
import ru.practicum.shareit.request.dto.ItemRequestDto;
import ru.practicum.shareit.request.dto.ItemRequestItemDto;

import java.util.List;

public class ItemRequestMapper {
    public static ItemRequestDto toItemRequestDto(ItemRequest itemRequest) {
        ItemRequestDto itemRequestDto = new ItemRequestDto();
        itemRequestDto.setId(itemRequest.getId());
        itemRequestDto.setDescription(itemRequest.getDescription());
        itemRequestDto.setCreated(itemRequest.getCreated());
        itemRequestDto.setItems(List.of());
        return itemRequestDto;
    }

    public static ItemRequestItemDto toItemRequestItemDto(Item item) {
        ItemRequestItemDto itemRequestItemDto = new ItemRequestItemDto();
        itemRequestItemDto.setId(item.getId());
        itemRequestItemDto.setName(item.getName());
        itemRequestItemDto.setOwnerId(item.getUser().getId());
        return itemRequestItemDto;
    }
}
