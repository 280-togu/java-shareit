package ru.practicum.shareit.request;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.json.JsonTest;
import org.springframework.boot.test.json.JacksonTester;
import ru.practicum.shareit.request.dto.ItemRequestDto;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@JsonTest
class ItemRequestJsonTest {
    @Autowired
    private JacksonTester<ItemRequestDto> json;

    @Test
    void serializesRequestDateAndAnswerItems() throws Exception {
        ItemRequestDto dto = new ItemRequestDto();
        dto.setId(7L);
        dto.setDescription("Need a drill");
        dto.setCreated(LocalDateTime.of(2026, 12, 30, 10, 15));
        dto.setItems(List.of());

        assertThat(json.write(dto))
                .extractingJsonPathNumberValue("$.id").isEqualTo(7);
        assertThat(json.write(dto))
                .extractingJsonPathStringValue("$.created").isEqualTo("2026-12-30T10:15:00");
        assertThat(json.write(dto))
                .extractingJsonPathArrayValue("$.items").isEmpty();
    }
}
