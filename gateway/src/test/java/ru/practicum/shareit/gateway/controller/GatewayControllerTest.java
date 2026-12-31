package ru.practicum.shareit.gateway.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.test.web.servlet.MockMvc;
import ru.practicum.shareit.gateway.client.BookingClient;
import ru.practicum.shareit.gateway.client.ItemClient;
import ru.practicum.shareit.gateway.client.ItemRequestClient;
import ru.practicum.shareit.gateway.client.UserClient;
import ru.practicum.shareit.gateway.validation.GatewayValidationService;

import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = {
        UserGatewayController.class,
        ItemGatewayController.class,
        BookingGatewayController.class,
        ItemRequestGatewayController.class
})
@Import(GatewayValidationService.class)
class GatewayControllerTest {
    private static final String USER_HEADER = "X-Sharer-User-Id";

    @Autowired
    private MockMvc mockMvc;
    @MockBean
    private UserClient userClient;
    @MockBean
    private ItemClient itemClient;
    @MockBean
    private BookingClient bookingClient;
    @MockBean
    private ItemRequestClient itemRequestClient;

    @Test
    void rejectsNonPositiveIdsBeforeCallingServer() throws Exception {
        mockMvc.perform(get("/users/0")).andExpect(status().isBadRequest());
        mockMvc.perform(get("/items").header(USER_HEADER, -1)).andExpect(status().isBadRequest());
        verify(userClient, never()).getById(any());
        verify(itemClient, never()).getByOwner(any());
    }

    @Test
    void userEndpointsForwardRequests() throws Exception {
        when(userClient.create(any())).thenReturn(ResponseEntity.ok(Map.of("id", 1)));
        when(userClient.getAll()).thenReturn(ResponseEntity.ok(Map.of("count", 1)));
        when(userClient.getById(1L)).thenReturn(ResponseEntity.ok(Map.of("id", 1)));
        when(userClient.update(org.mockito.ArgumentMatchers.eq(1L), any()))
                .thenReturn(ResponseEntity.ok(Map.of("id", 1)));
        when(userClient.delete(1L)).thenReturn(ResponseEntity.noContent().build());

        mockMvc.perform(post("/users").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Alex\",\"email\":\"alex@example.com\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.id").value(1));
        mockMvc.perform(get("/users")).andExpect(status().isOk());
        mockMvc.perform(get("/users/1")).andExpect(status().isOk());
        mockMvc.perform(patch("/users/1").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Alex New\"}"))
                .andExpect(status().isOk());
        mockMvc.perform(delete("/users/1")).andExpect(status().isNoContent());
        verify(userClient).create(any());
        verify(userClient).getAll();
        verify(userClient).getById(1L);
        verify(userClient).update(org.mockito.ArgumentMatchers.eq(1L), any());
        verify(userClient).delete(1L);
    }

    @Test
    void invalidUserDoesNotReachServer() throws Exception {
        mockMvc.perform(post("/users").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Alex\",\"email\":\"invalid-email\"}"))
                .andExpect(status().isBadRequest());

        verify(userClient, never()).create(any());
    }

    @Test
    void itemEndpointsForwardRequests() throws Exception {
        when(itemClient.create(org.mockito.ArgumentMatchers.eq(2L), any()))
                .thenReturn(ResponseEntity.ok(Map.of("id", 3)));
        when(itemClient.update(org.mockito.ArgumentMatchers.eq(2L), org.mockito.ArgumentMatchers.eq(3L), any()))
                .thenReturn(ResponseEntity.ok(Map.of("id", 3)));
        when(itemClient.getById(3L)).thenReturn(ResponseEntity.ok(Map.of("id", 3)));
        when(itemClient.getByOwner(2L)).thenReturn(ResponseEntity.ok(Map.of("count", 1)));
        when(itemClient.search("drill")).thenReturn(ResponseEntity.ok(Map.of("count", 1)));
        when(itemClient.createComment(org.mockito.ArgumentMatchers.eq(2L), org.mockito.ArgumentMatchers.eq(3L), any()))
                .thenReturn(ResponseEntity.ok(Map.of("id", 4)));

        mockMvc.perform(post("/items").header(USER_HEADER, 2).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Drill\",\"description\":\"A drill\",\"available\":true}"))
                .andExpect(status().isOk());
        mockMvc.perform(patch("/items/3").header(USER_HEADER, 2).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Updated drill\"}"))
                .andExpect(status().isOk());
        mockMvc.perform(get("/items/3")).andExpect(status().isOk());
        mockMvc.perform(get("/items").header(USER_HEADER, 2)).andExpect(status().isOk());
        mockMvc.perform(get("/items/search").param("text", "drill")).andExpect(status().isOk());
        mockMvc.perform(post("/items/3/comment").header(USER_HEADER, 2)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"text\":\"Thanks\"}"))
                .andExpect(status().isOk());
        verify(itemClient).create(org.mockito.ArgumentMatchers.eq(2L), any());
        verify(itemClient).update(org.mockito.ArgumentMatchers.eq(2L), org.mockito.ArgumentMatchers.eq(3L), any());
        verify(itemClient).getById(3L);
        verify(itemClient).getByOwner(2L);
        verify(itemClient).search("drill");
        verify(itemClient).createComment(org.mockito.ArgumentMatchers.eq(2L), org.mockito.ArgumentMatchers.eq(3L), any());
    }

    @Test
    void invalidItemDoesNotReachServer() throws Exception {
        mockMvc.perform(post("/items").header(USER_HEADER, 2).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"\",\"description\":\"A drill\",\"available\":true}"))
                .andExpect(status().isBadRequest());

        verify(itemClient, never()).create(org.mockito.ArgumentMatchers.eq(2L), any());
    }

    @Test
    void bookingEndpointsForwardRequests() throws Exception {
        when(bookingClient.create(org.mockito.ArgumentMatchers.eq(2L), any()))
                .thenReturn(ResponseEntity.ok(Map.of("id", 5)));
        when(bookingClient.approve(2L, 5L, true)).thenReturn(ResponseEntity.ok(Map.of("id", 5)));
        when(bookingClient.getById(2L, 5L)).thenReturn(ResponseEntity.ok(Map.of("id", 5)));
        when(bookingClient.getByBooker(2L, "ALL")).thenReturn(ResponseEntity.ok(Map.of("count", 1)));
        when(bookingClient.getByOwner(2L, "ALL")).thenReturn(ResponseEntity.ok(Map.of("count", 1)));

        mockMvc.perform(post("/bookings").header(USER_HEADER, 2).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"itemId\":3,\"start\":\"2030-01-01T10:00:00\",\"end\":\"2030-01-02T10:00:00\"}"))
                .andExpect(status().isOk());
        mockMvc.perform(patch("/bookings/5").header(USER_HEADER, 2).param("approved", "true"))
                .andExpect(status().isOk());
        mockMvc.perform(get("/bookings/5").header(USER_HEADER, 2)).andExpect(status().isOk());
        mockMvc.perform(get("/bookings").header(USER_HEADER, 2)).andExpect(status().isOk());
        mockMvc.perform(get("/bookings/owner").header(USER_HEADER, 2)).andExpect(status().isOk());
        verify(bookingClient).create(org.mockito.ArgumentMatchers.eq(2L), any());
        verify(bookingClient).approve(2L, 5L, true);
        verify(bookingClient).getById(2L, 5L);
        verify(bookingClient).getByBooker(2L, "ALL");
        verify(bookingClient).getByOwner(2L, "ALL");
    }

    @Test
    void invalidBookingDoesNotReachServer() throws Exception {
        mockMvc.perform(post("/bookings").header(USER_HEADER, 2).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"itemId\":3,\"start\":\"2030-01-02T10:00:00\",\"end\":\"2030-01-01T10:00:00\"}"))
                .andExpect(status().isBadRequest());

        verify(bookingClient, never()).create(org.mockito.ArgumentMatchers.eq(2L), any());
    }

    @Test
    void itemRequestEndpointsForwardRequests() throws Exception {
        when(itemRequestClient.create(org.mockito.ArgumentMatchers.eq(2L), any()))
                .thenReturn(ResponseEntity.ok(Map.of("id", 6)));
        when(itemRequestClient.getByRequester(2L)).thenReturn(ResponseEntity.ok(Map.of("count", 1)));
        when(itemRequestClient.getOtherRequests(2L)).thenReturn(ResponseEntity.ok(Map.of("count", 1)));
        when(itemRequestClient.getById(6L)).thenReturn(ResponseEntity.ok(Map.of("id", 6)));

        mockMvc.perform(post("/requests").header(USER_HEADER, 2).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"description\":\"Need a drill\"}"))
                .andExpect(status().isOk());
        mockMvc.perform(get("/requests").header(USER_HEADER, 2)).andExpect(status().isOk());
        mockMvc.perform(get("/requests/all").header(USER_HEADER, 2)).andExpect(status().isOk());
        mockMvc.perform(get("/requests/6")).andExpect(status().isOk());
        verify(itemRequestClient).create(org.mockito.ArgumentMatchers.eq(2L), any());
        verify(itemRequestClient).getByRequester(2L);
        verify(itemRequestClient).getOtherRequests(2L);
        verify(itemRequestClient).getById(6L);
    }

    @Test
    void invalidItemRequestDoesNotReachServer() throws Exception {
        mockMvc.perform(post("/requests").header(USER_HEADER, 2).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"description\":\"   \"}"))
                .andExpect(status().isBadRequest());

        verify(itemRequestClient, never()).create(org.mockito.ArgumentMatchers.eq(2L), any());
    }
}
