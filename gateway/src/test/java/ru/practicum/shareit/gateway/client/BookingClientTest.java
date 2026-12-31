package ru.practicum.shareit.gateway.client;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.Test;
import ru.practicum.shareit.gateway.config.RestTemplateConfig;

import java.net.InetSocketAddress;

import static org.junit.jupiter.api.Assertions.assertEquals;

class BookingClientTest {
    @Test
    void sendsApprovalWithPatchAndUserHeader() throws Exception {
        HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/bookings/5", exchange -> {
            try (exchange) {
                boolean valid = "PATCH".equals(exchange.getRequestMethod())
                        && "approved=true".equals(exchange.getRequestURI().getQuery())
                        && "2".equals(exchange.getRequestHeaders().getFirst("X-Sharer-User-Id"));
                exchange.sendResponseHeaders(valid ? 204 : 400, -1);
            }
        });
        server.start();
        try {
            BookingClient client = new BookingClient(new RestTemplateConfig().restTemplate(), new ObjectMapper(),
                    "http://127.0.0.1:" + server.getAddress().getPort());
            assertEquals(204, client.approve(2L, 5L, true).getStatusCode().value());
        } finally {
            server.stop(0);
        }
    }
}
