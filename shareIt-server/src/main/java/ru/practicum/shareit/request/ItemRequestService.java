package ru.practicum.shareit.request;

import ru.practicum.shareit.request.dto.ItemRequestDto;
import ru.practicum.shareit.request.dto.NewItemRequestDto;

import java.util.List;

public interface ItemRequestService {

    ItemRequest createItemRequest(NewItemRequestDto newItemRequestDto, Long userId);

    List<ItemRequestDto> getRequestsByUserId(Long userId);

    List<ItemRequestDto> getAllOtherRequests(Long userId);

    ItemRequestDto getItemRequestById(Long requestId);
}
