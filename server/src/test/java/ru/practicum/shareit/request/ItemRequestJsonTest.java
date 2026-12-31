package ru.practicum.shareit.request;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.json.JsonTest;
import org.springframework.boot.test.json.JacksonTester;
import ru.practicum.shareit.request.dto.ItemRequestDto;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

@JsonTest
class ItemRequestJsonTest {
    @Autowired
    private JacksonTester<ItemRequestDto> json;

    @Test
    void serializesCreatedToWholeSecondsWithoutRounding() throws Exception {
        ItemRequestDto dto = new ItemRequestDto();
        dto.setCreated(LocalDateTime.of(2026, 12, 30, 10, 15, 42, 987_654_321));

        assertThat(json.write(dto)).extractingJsonPathStringValue("$.created")
                .isEqualTo("2026-12-30T10:15:42");
    }
}
