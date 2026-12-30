package ru.practicum.shareit.gateway.client;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.Map;

public abstract class BaseClient {
    private static final String USER_HEADER = "X-Sharer-User-Id";
    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;
    private final String baseUrl;

    protected BaseClient(RestTemplate restTemplate, ObjectMapper objectMapper, String serverUrl, String endpoint) {
        this.restTemplate = restTemplate;
        this.objectMapper = objectMapper;
        this.baseUrl = serverUrl + endpoint;
    }

    protected ResponseEntity<Object> get(String path, Long userId) {
        return exchange(path, HttpMethod.GET, userId, null, null);
    }

    protected ResponseEntity<Object> get(String path, Long userId, Map<String, String> queryParameters) {
        return exchange(path, HttpMethod.GET, userId, null, queryParameters);
    }

    protected ResponseEntity<Object> post(String path, Long userId, Object body) {
        return exchange(path, HttpMethod.POST, userId, body, null);
    }

    protected ResponseEntity<Object> patch(String path, Long userId, Object body) {
        return exchange(path, HttpMethod.PATCH, userId, body, null);
    }

    protected ResponseEntity<Object> patch(String path, Long userId, Object body,
                                           Map<String, String> queryParameters) {
        return exchange(path, HttpMethod.PATCH, userId, body, queryParameters);
    }

    protected ResponseEntity<Object> delete(String path, Long userId) {
        return exchange(path, HttpMethod.DELETE, userId, null, null);
    }

    private ResponseEntity<Object> exchange(String path, HttpMethod method, Long userId, Object body,
                                             Map<String, String> queryParameters) {
        HttpHeaders headers = new HttpHeaders();
        if (userId != null) {
            headers.set(USER_HEADER, userId.toString());
        }
        HttpEntity<Object> request = new HttpEntity<>(body, headers);
        UriComponentsBuilder uriBuilder = UriComponentsBuilder.fromUriString(baseUrl + path);
        if (queryParameters != null) {
            queryParameters.forEach(uriBuilder::queryParam);
        }
        try {
            ResponseEntity<Object> response = restTemplate.exchange(
                    uriBuilder.build().encode().toUri(), method, request, Object.class);
            return ResponseEntity.status(response.getStatusCode()).body(response.getBody());
        } catch (HttpStatusCodeException exception) {
            Object responseBody;
            try {
                responseBody = objectMapper.readTree(exception.getResponseBodyAsString());
            } catch (JsonProcessingException parseException) {
                responseBody = exception.getResponseBodyAsString();
            }
            return ResponseEntity.status(exception.getStatusCode()).body(responseBody);
        }
    }
}
