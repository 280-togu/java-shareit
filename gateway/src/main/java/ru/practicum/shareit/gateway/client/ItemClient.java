package ru.practicum.shareit.gateway.client;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import ru.practicum.shareit.gateway.dto.CommentDto;
import ru.practicum.shareit.gateway.dto.ItemDto;

import java.util.Map;

@Component
public class ItemClient extends BaseClient {
    public ItemClient(RestTemplate restTemplate, ObjectMapper objectMapper,
                      @Value("${shareit-server.url}") String serverUrl) {
        super(restTemplate, objectMapper, serverUrl, "/items");
    }

    public ResponseEntity<Object> create(Long userId, ItemDto itemDto) {
        return post("", userId, itemDto);
    }

    public ResponseEntity<Object> update(Long userId, Long itemId, ItemDto itemDto) {
        return patch("/" + itemId, userId, itemDto);
    }

    public ResponseEntity<Object> getById(Long itemId) {
        return get("/" + itemId, null);
    }

    public ResponseEntity<Object> getByOwner(Long userId) {
        return get("", userId);
    }

    public ResponseEntity<Object> search(String text) {
        return get("/search", null, Map.of("text", text));
    }

    public ResponseEntity<Object> createComment(Long userId, Long itemId, CommentDto commentDto) {
        return post("/" + itemId + "/comment", userId, commentDto);
    }
}
