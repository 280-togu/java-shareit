package ru.practicum.shareit;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;
import ru.practicum.shareit.booking.*;
import ru.practicum.shareit.item.ItemService;
import ru.practicum.shareit.item.model.Comment;
import ru.practicum.shareit.item.model.Item;
import ru.practicum.shareit.request.ItemRequest;
import ru.practicum.shareit.request.ItemRequestService;
import ru.practicum.shareit.request.dto.ItemRequestDto;
import ru.practicum.shareit.user.User;
import ru.practicum.shareit.user.UserService;

import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest
class ServerControllersTest {
    private static final String HEADER = "X-Sharer-User-Id";
    @Autowired
    private MockMvc mvc;
    @MockBean
    private UserService users;
    @MockBean
    private ItemService items;
    @MockBean
    private BookingService bookings;
    @MockBean
    private ItemRequestService requests;

    private final User user = new User();
    private final Item item = new Item();

    @BeforeEach
    void prepareData() {
        user.setId(1L);
        user.setName("Bob");
        item.setId(2L);
        item.setName("Drill");
    }

    @Test
    void userRoutes() throws Exception {
        when(users.createUser(any())).thenReturn(user);
        when(users.updateUser(any())).thenReturn(user);
        when(users.getAllUsers()).thenReturn(List.of(user));
        when(users.getUserById(1L)).thenReturn(user);

        mvc.perform(post("/users").contentType(APPLICATION_JSON).content("{\"name\":\"Bob\",\"email\":\"bob@example.com\"}")).andExpect(status().isOk()).andExpect(jsonPath("$.id").value(1));
        mvc.perform(get("/users")).andExpect(jsonPath("$[0].name").value("Bob"));
        mvc.perform(get("/users/1")).andExpect(jsonPath("$.id").value(1));
        mvc.perform(patch("/users/1").contentType(APPLICATION_JSON).content("{\"name\":\"Bob\"}")).andExpect(jsonPath("$.name").value("Bob"));
        mvc.perform(delete("/users/1")).andExpect(status().isOk());
        verify(users).deleteUserById(1L);
    }

    @Test
    void itemsAndComments() throws Exception {
        Comment comment = new Comment();
        comment.setItem(item);
        comment.setAuthor(user);
        comment.setText("Thanks");
        when(items.createItem(any(), eq(1L))).thenReturn(item);
        when(items.updateItem(any(), eq(1L))).thenReturn(item);
        when(items.getItems(1L)).thenReturn(List.of(item));
        when(items.getItemById(2L)).thenReturn(item);
        when(items.searchItem("drill")).thenReturn(List.of(item));
        when(items.getCommentsByItemId(2L)).thenReturn(List.of(comment));
        when(items.getCommentsByItemIds(List.of(2L))).thenReturn(List.of(comment));
        when(items.createComment(2L, 1L, "Thanks")).thenReturn(comment);

        mvc.perform(post("/items").header(HEADER, 1).contentType(APPLICATION_JSON).content("{\"name\":\"Drill\",\"description\":\"Blue\",\"available\":true}")).andExpect(jsonPath("$.id").value(2));
        mvc.perform(patch("/items/2").header(HEADER, 1).contentType(APPLICATION_JSON).content("{\"name\":\"Drill\"}")).andExpect(jsonPath("$.name").value("Drill"));
        mvc.perform(get("/items/2")).andExpect(jsonPath("$.comments[0].authorName").value("Bob"));
        mvc.perform(get("/items").header(HEADER, 1)).andExpect(jsonPath("$[0].comments[0].text").value("Thanks"));
        mvc.perform(get("/items/search").param("text", "drill")).andExpect(jsonPath("$[0].id").value(2));
        mvc.perform(post("/items/2/comment").header(HEADER, 1).contentType(APPLICATION_JSON).content("{\"text\":\"Thanks\"}")).andExpect(jsonPath("$.text").value("Thanks"));
    }

    @Test
    void bookingRoutes() throws Exception {
        Booking booking = new Booking();
        booking.setItem(item);
        booking.setBooker(user);
        booking.setId(3L);
        booking.setStatus(BookingStatus.WAITING);
        when(bookings.createBooking(any(), eq(1L))).thenReturn(booking);
        when(bookings.approveBooking(3L, 4L, true)).thenReturn(booking);
        when(bookings.getBookingById(3L, 1L)).thenReturn(booking);
        when(bookings.getBookingsByOwnerId(4L, BookingState.ALL)).thenReturn(List.of(booking));
        when(bookings.getBookingsByUserId(1L, BookingState.FUTURE)).thenReturn(List.of(booking));

        mvc.perform(post("/bookings").header(HEADER, 1).contentType(APPLICATION_JSON).content("{\"itemId\":2,\"start\":\"2035-01-01T10:00:00\",\"end\":\"2035-01-02T10:00:00\"}")).andExpect(jsonPath("$.status").value("WAITING"));
        booking.setStatus(BookingStatus.APPROVED);
        mvc.perform(patch("/bookings/3").header(HEADER, 4).param("approved", "true"))
                .andExpect(jsonPath("$.status").value("APPROVED"));
        mvc.perform(get("/bookings/3").header(HEADER, 1)).andExpect(jsonPath("$.item.id").value(2));
        mvc.perform(get("/bookings").header(HEADER, 1).param("state", "FUTURE"))
                .andExpect(jsonPath("$[0].id").value(3));
        mvc.perform(get("/bookings/owner").header(HEADER, 4)).andExpect(jsonPath("$[0].booker.id").value(1));
    }

    @Test
    void itemRequestRoutes() throws Exception {
        ItemRequest request = new ItemRequest();
        request.setId(7L);
        ItemRequestDto dto = new ItemRequestDto();
        dto.setId(7L);
        dto.setItems(List.of());
        when(requests.createItemRequest(any(), eq(1L))).thenReturn(request);
        when(requests.getRequestsByUserId(1L)).thenReturn(List.of(dto));
        when(requests.getAllOtherRequests(4L)).thenReturn(List.of(dto));
        when(requests.getItemRequestById(7L)).thenReturn(dto);

        mvc.perform(post("/requests").header(HEADER, 1).contentType(APPLICATION_JSON).content("{\"description\":\"Need a drill\"}")).andExpect(jsonPath("$.id").value(7));
        mvc.perform(get("/requests").header(HEADER, 1)).andExpect(jsonPath("$[0].id").value(7));
        mvc.perform(get("/requests/all").header(HEADER, 4)).andExpect(jsonPath("$[0].id").value(7));
        mvc.perform(get("/requests/7")).andExpect(jsonPath("$.items").isEmpty());
    }
}
