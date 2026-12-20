package ru.practicum.shareit.booking;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import ru.practicum.shareit.booking.dto.BookingDto;
import ru.practicum.shareit.booking.dto.NewBookingDto;

/**
 * TODO Sprint add-bookings.
 */
@RestController
@RequiredArgsConstructor
@RequestMapping(path = "/bookings")
public class BookingController {
    private final BookingService bookingService;

    @PostMapping
    public BookingDto createBooking(@RequestHeader("X-Sharer-User-Id") Long userId, @RequestBody NewBookingDto newBookingDto) {
        Booking booking = bookingService.createBooking(newBookingDto, userId);
        return BookingMapper.toBookingDto(booking);
    }

    @PatchMapping("/{bookingId}")
    public BookingDto approveBooking(@PathVariable("bookingId") Long bookingId, @RequestParam("approved") Boolean approved, @RequestHeader("X-Sharer-User-Id") Long userId) {
        Booking booking = bookingService.approveBooking(bookingId, userId, approved);
        return BookingMapper.toBookingDto(booking);
    }
}