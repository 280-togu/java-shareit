package ru.practicum.shareit.booking;

import ru.practicum.shareit.booking.dto.NewBookingDto;

import java.time.LocalDateTime;
import java.util.List;

public interface BookingService {

    Booking createBooking(NewBookingDto bookingDto, Long userId);

    Booking approveBooking(Long bookingId, Long userId, Boolean approved);

    Booking getBookingById(Long bookingId, Long userId);

    List<Booking> getBookingsByUserId(Long userId, BookingState state);

    List<Booking> getBookingsByOwnerId(Long ownerId, BookingState state);

    LocalDateTime getLastBooking(Long itemId);

    LocalDateTime getNextBooking(Long itemId);

    List<Booking> getApprovedBookingsByItemIds(List<Long> itemIds);
}
