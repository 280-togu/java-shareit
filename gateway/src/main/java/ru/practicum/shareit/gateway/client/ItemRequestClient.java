package ru.practicum.shareit.gateway.client;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import ru.practicum.shareit.gateway.dto.NewItemRequestDto;

@Component
public class ItemRequestClient extends BaseClient {
    public ItemRequestClient(RestTemplate restTemplate, ObjectMapper objectMapper,
                             @Value("${shareit-server.url}") String serverUrl) {
        super(restTemplate, objectMapper, serverUrl, "/requests");
    }

    public ResponseEntity<Object> create(Long userId, NewItemRequestDto requestDto) {
        return post("", userId, requestDto);
    }

    public ResponseEntity<Object> getByRequester(Long userId) {
        return get("", userId);
    }

    public ResponseEntity<Object> getOtherRequests(Long userId) {
        return get("/all", userId);
    }

    public ResponseEntity<Object> getById(Long requestId) {
        return get("/" + requestId, null);
    }
}
