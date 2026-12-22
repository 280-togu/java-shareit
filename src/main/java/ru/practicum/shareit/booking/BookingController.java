package ru.practicum.shareit.booking;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import ru.practicum.shareit.booking.dto.BookingDto;
import ru.practicum.shareit.booking.dto.NewBookingDto;

import java.util.List;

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

    @GetMapping("/{bookingId}")
    public BookingDto getBookingById(@PathVariable("bookingId") Long bookingId, @RequestHeader("X-Sharer-User-Id") Long userId) {
        Booking booking = bookingService.getBookingById(bookingId, userId);
        return BookingMapper.toBookingDto(booking);
    }

    @GetMapping
    public List<BookingDto> getBookingsByUserId(@RequestHeader("X-Sharer-User-Id") Long userId, @RequestParam(value = "state", defaultValue = "ALL") BookingState state) {
        List<Booking> bookings = bookingService.getBookingsByUserId(userId, state);
        return bookings.stream().map(BookingMapper::toBookingDto).toList();
    }

    @GetMapping("/owner")
    public List<BookingDto> getBookingsByOwnerId(@RequestHeader("X-Sharer-User-Id") Long ownerId, @RequestParam(value = "state", defaultValue = "ALL") BookingState state) {
        List<Booking> bookings = bookingService.getBookingsByOwnerId(ownerId, state);
        return bookings.stream().map(BookingMapper::toBookingDto).toList();
    }
}