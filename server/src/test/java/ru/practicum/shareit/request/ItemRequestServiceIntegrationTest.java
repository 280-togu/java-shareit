package ru.practicum.shareit.request;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.test.context.ActiveProfiles;
import ru.practicum.shareit.exception.ItemRequestNotFoundException;
import ru.practicum.shareit.item.ItemMapper;
import ru.practicum.shareit.item.ItemRepository;
import ru.practicum.shareit.item.ItemService;
import ru.practicum.shareit.item.model.Item;
import ru.practicum.shareit.request.dto.ItemRequestDto;
import ru.practicum.shareit.request.dto.NewItemRequestDto;
import ru.practicum.shareit.user.User;
import ru.practicum.shareit.user.UserRepository;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class ItemRequestServiceIntegrationTest {
    @Autowired
    private ItemRequestService itemRequestService;
    @Autowired
    private ItemRequestRepository itemRequestRepository;
    @Autowired
    private ItemRepository itemRepository;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private ItemService itemService;

    @BeforeEach
    void setUp() {
        itemRepository.deleteAll();
        itemRequestRepository.deleteAll();
        userRepository.deleteAll();
    }

    @Test
    void createItemRequestStoresDescriptionAndRequester() {
        User requester = createUser("requester@example.com");
        ItemRequest saved = itemRequestService.createItemRequest(newRequest("Need a drill"), requester.getId());

        assertNotNull(saved.getId());
        assertEquals("Need a drill", saved.getDescription());
        assertNotNull(saved.getCreated());
        assertEquals(requester.getId(), saved.getRequester().getId());
    }

    @Test
    void getRequestsByUserIdIncludesAnswerItems() {
        User requester = createUser("requester@example.com");
        User owner = createUser("owner@example.com");
        ItemRequest request = itemRequestService.createItemRequest(newRequest("Need a drill"), requester.getId());
        Item item = createItem("Drill", owner.getId(), request);

        List<ItemRequestDto> result = itemRequestService.getRequestsByUserId(requester.getId());

        assertEquals(1, result.size());
        assertEquals(request.getId(), result.get(0).getId());
        assertEquals("Need a drill", result.get(0).getDescription());
        assertEquals(1, result.get(0).getItems().size());
        assertEquals(item.getId(), result.get(0).getItems().get(0).getId());
        assertEquals("Drill", result.get(0).getItems().get(0).getName());
        assertEquals(owner.getId(), result.get(0).getItems().get(0).getOwnerId());
    }

    @Test
    void getAllOtherRequestsAndSingleRequestReturnRequestedData() {
        User firstUser = createUser("first@example.com");
        User secondUser = createUser("second@example.com");
        itemRequestService.createItemRequest(newRequest("My request"), firstUser.getId());
        ItemRequest otherRequest = itemRequestService.createItemRequest(newRequest("Other request"), secondUser.getId());

        List<ItemRequestDto> otherRequests = itemRequestService.getAllOtherRequests(firstUser.getId());
        ItemRequestDto singleRequest = itemRequestService.getItemRequestById(otherRequest.getId());

        assertEquals(1, otherRequests.size());
        assertEquals(otherRequest.getId(), otherRequests.get(0).getId());
        assertEquals("Other request", singleRequest.getDescription());
        assertNotNull(singleRequest.getItems());
        assertEquals(0, singleRequest.getItems().size());
    }

    @Test
    void unknownRequestCannotBeViewedOrUsedToCreateAnItem() {
        User owner = createUser("owner@example.com");
        ItemRequest missing = new ItemRequest();
        missing.setId(99999L);
        assertThrows(ItemRequestNotFoundException.class, () -> itemRequestService.getItemRequestById(missing.getId()));
        assertThrows(ItemRequestNotFoundException.class, () -> createItem("Drill", owner.getId(), missing));
        assertEquals(0, itemRepository.count());
        assertEquals(List.of(), itemRequestService.getRequestsByUserId(owner.getId()));
    }

    @Test
    void partialUpdatePreservesOriginalRequest() {
        User owner = createUser("owner@example.com");
        User requester = createUser("requester@example.com");
        ItemRequest request = itemRequestService.createItemRequest(newRequest("Need a drill"), requester.getId());
        Item item = createItem("Drill", owner.getId(), request);
        Item update = new Item();
        update.setId(item.getId());
        update.setName("New drill");
        Item updated = itemService.updateItem(update, owner.getId());
        assertEquals(request.getId(), ItemMapper.toItemDto(updated).getRequestId());
        assertEquals("New drill", itemRequestService.getItemRequestById(request.getId()).getItems().getFirst().getName());
    }

    private User createUser(String email) {
        User user = new User();
        user.setName("Test user");
        user.setEmail(email);
        return userRepository.save(user);
    }

    private NewItemRequestDto newRequest(String description) {
        NewItemRequestDto dto = new NewItemRequestDto();
        dto.setDescription(description);
        return dto;
    }

    private Item createItem(String name, Long ownerId, ItemRequest request) {
        Item item = new Item();
        item.setName(name);
        item.setDescription("Test item");
        item.setAvailable(true);
        item.setRequest(request);
        return itemService.createItem(item, ownerId);
    }
}
