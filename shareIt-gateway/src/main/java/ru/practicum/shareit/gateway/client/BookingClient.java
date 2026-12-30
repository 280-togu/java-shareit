package ru.practicum.shareit.gateway.client;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import ru.practicum.shareit.gateway.dto.NewBookingDto;

import java.util.Map;

@Component
public class BookingClient extends BaseClient {
    public BookingClient(RestTemplate restTemplate, ObjectMapper objectMapper,
                         @Value("${shareit-server.url}") String serverUrl) {
        super(restTemplate, objectMapper, serverUrl, "/bookings");
    }

    public ResponseEntity<Object> create(Long userId, NewBookingDto bookingDto) {
        return post("", userId, bookingDto);
    }

    public ResponseEntity<Object> approve(Long userId, Long bookingId, Boolean approved) {
        return patch("/" + bookingId, userId, null, Map.of("approved", approved.toString()));
    }

    public ResponseEntity<Object> getById(Long userId, Long bookingId) {
        return get("/" + bookingId, userId);
    }

    public ResponseEntity<Object> getByBooker(Long userId, String state) {
        return get("", userId, Map.of("state", state));
    }

    public ResponseEntity<Object> getByOwner(Long userId, String state) {
        return get("/owner", userId, Map.of("state", state));
    }
}
