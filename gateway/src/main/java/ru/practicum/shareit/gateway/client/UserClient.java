package ru.practicum.shareit.gateway.client;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import ru.practicum.shareit.gateway.dto.UserDto;

@Component
public class UserClient extends BaseClient {
    public UserClient(RestTemplate restTemplate, ObjectMapper objectMapper,
                      @Value("${shareit-server.url}") String serverUrl) {
        super(restTemplate, objectMapper, serverUrl, "/users");
    }

    public ResponseEntity<Object> create(UserDto userDto) {
        return post("", null, userDto);
    }

    public ResponseEntity<Object> update(Long userId, UserDto userDto) {
        return patch("/" + userId, null, userDto);
    }

    public ResponseEntity<Object> getAll() {
        return get("", null);
    }

    public ResponseEntity<Object> getById(Long userId) {
        return get("/" + userId, null);
    }

    public ResponseEntity<Object> delete(Long userId) {
        return delete("/" + userId, null);
    }
}
