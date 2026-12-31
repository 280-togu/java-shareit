package ru.practicum.shareit.request;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ru.practicum.shareit.exception.ItemRequestNotFoundException;
import ru.practicum.shareit.item.ItemRepository;
import ru.practicum.shareit.item.model.Item;
import ru.practicum.shareit.request.dto.ItemRequestDto;
import ru.practicum.shareit.request.dto.ItemRequestItemDto;
import ru.practicum.shareit.request.dto.NewItemRequestDto;
import ru.practicum.shareit.user.UserService;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ItemRequestServiceImpl implements ItemRequestService {
    private final ItemRepository itemRepository;
    private final ItemRequestRepository itemRequestRepository;
    private final UserService userService;

    @Override
    public ItemRequest createItemRequest(NewItemRequestDto newItemRequestDto, Long userId) {
        ItemRequest itemRequest = new ItemRequest();
        itemRequest.setDescription(newItemRequestDto.getDescription());
        itemRequest.setCreated(LocalDateTime.now());
        itemRequest.setRequester(userService.getUserById(userId));
        return itemRequestRepository.save(itemRequest);
    }

    @Override
    public List<ItemRequestDto> getRequestsByUserId(Long userId) {
        userService.getUserById(userId);
        List<ItemRequest> requests = itemRequestRepository.findByRequesterIdOrderByCreatedDesc(userId);
        return toItemRequestDtos(requests);
    }

    @Override
    public List<ItemRequestDto> getAllOtherRequests(Long userId) {
        userService.getUserById(userId);
        List<ItemRequest> requests = itemRequestRepository.findByRequesterIdNotOrderByCreatedDesc(userId);
        return toItemRequestDtos(requests);
    }

    @Override
    public ItemRequestDto getItemRequestById(Long requestId) {
        ItemRequest request = itemRequestRepository.findById(requestId)
                .orElseThrow(() -> new ItemRequestNotFoundException("Запрос вещи с id " + requestId + " не найден"));
        return toItemRequestDtos(List.of(request)).get(0);
    }

    private List<ItemRequestDto> toItemRequestDtos(List<ItemRequest> requests) {
        if (requests.isEmpty()) {
            return List.of();
        }
        List<Long> requestIds = requests.stream()
                .map(ItemRequest::getId)
                .toList();
        List<Item> responseItems = itemRepository.findByRequest_IdIn(requestIds);
        Map<Long, List<Item>> itemsByRequestId = responseItems.stream()
                .collect(Collectors.groupingBy(item -> item.getRequest().getId()));
        return requests.stream()
                .map(request -> {
                    ItemRequestDto requestDto = ItemRequestMapper.toItemRequestDto(request);

                    List<ItemRequestItemDto> itemDtos = itemsByRequestId
                            .getOrDefault(request.getId(), List.of())
                            .stream()
                            .map(ItemRequestMapper::toItemRequestItemDto)
                            .toList();

                    requestDto.setItems(itemDtos);
                    return requestDto;
                })
                .toList();
    }
}
