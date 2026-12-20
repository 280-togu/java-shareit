package ru.practicum.shareit.booking;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ru.practicum.shareit.booking.dto.NewBookingDto;
import ru.practicum.shareit.exception.BookingNotFoundException;
import ru.practicum.shareit.exception.ItemAccessDeniedException;
import ru.practicum.shareit.item.ItemService;
import ru.practicum.shareit.item.model.Item;
import ru.practicum.shareit.user.User;
import ru.practicum.shareit.user.UserService;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class BookingServiceImpl implements BookingService {
    private final BookingRepository bookingRepository;
    private final ItemService itemService;
    private final UserService userService;

    @Override
    public Booking createBooking(NewBookingDto newBookingDto, Long userId) {
        Item item = itemService.getItemById(newBookingDto.getItemId());
        User user = userService.getUserById(userId);
        if (item.getUser().getId().equals(userId)) {
            throw new IllegalArgumentException("Пользователь не может забронировать свою вещь");
        }
        if (item.getAvailable()) {
            if (newBookingDto.getStart() == null || newBookingDto.getEnd() == null) {
                throw new IllegalArgumentException("Даты начала и окончания бронирования не могут быть пустыми");
            }
            if (newBookingDto.getStart().isAfter(newBookingDto.getEnd()) || newBookingDto.getStart().isEqual(newBookingDto.getEnd())) {
                throw new IllegalArgumentException("Дата начала бронирования должна быть раньше даты окончания бронирования");
            }
            if (newBookingDto.getStart().isBefore(LocalDateTime.now())) {
                throw new IllegalArgumentException("Дата начала бронирования не может быть в прошлом");
            }
            Booking booking = new Booking();
            booking.setItem(item);
            booking.setBooker(user);
            booking.setStart(newBookingDto.getStart());
            booking.setEnd(newBookingDto.getEnd());
            booking.setStatus(BookingStatus.WAITING);
            return bookingRepository.save(booking);
        } else {
            throw new IllegalArgumentException("Вещь недоступна для бронирования");
        }
    }

    @Override
    public Booking approveBooking(Long bookingId, Long userId, Boolean approved) {
        Booking booking = bookingRepository.findById(bookingId).orElseThrow(() -> new BookingNotFoundException("Бронирование с id " + bookingId + " не найдено"));
        if (approved == null) {
            throw new IllegalArgumentException("Статус подтверждения не может быть пустым");
        }
        if (!booking.getItem().getUser().getId().equals(userId)) {
            throw new ItemAccessDeniedException("Пользователь не является владельцем вещи");
        }
        if (booking.getStatus() != BookingStatus.WAITING) {
            throw new IllegalArgumentException("Бронирование уже было подтверждено или отклонено");
        }
        booking.setStatus(approved ? BookingStatus.APPROVED : BookingStatus.REJECTED);
        return bookingRepository.save(booking);
    }

    @Override
    public Booking getBookingById(Long bookingId, Long userId) {
        Booking booking = bookingRepository.findById(bookingId).orElseThrow(() -> new BookingNotFoundException("Бронирование с id " + bookingId + " не найдено"));
        if (userId.equals(booking.getBooker().getId()) || userId.equals(booking.getItem().getUser().getId())) {
            return booking;
        } else {
            throw new ItemAccessDeniedException("Нет доступа к бронированию");
        }
    }

    @Override
    public List<Booking> getBookingsByUserId(Long userId, BookingState state) {
        if (state == BookingState.ALL) {
            return bookingRepository.findByBookerIdOrderByStartDesc(userId);
        }
        LocalDateTime now = LocalDateTime.now();
        if (state == BookingState.CURRENT) {
            return bookingRepository.findByBookerIdOrderByStartDesc(userId).stream()
                    .filter(booking -> booking.getStart().isBefore(now) && booking.getEnd().isAfter(now)).toList();
        }
        if (state == BookingState.PAST) {
            return bookingRepository.findByBookerIdOrderByStartDesc(userId).stream()
                    .filter(booking -> booking.getEnd().isBefore(now)).toList();
        }
        if (state == BookingState.FUTURE) {
            return bookingRepository.findByBookerIdOrderByStartDesc(userId).stream()
                    .filter(booking ->  booking.getStart().isAfter(now)).toList();
        }
        if (state == BookingState.WAITING) {
            return bookingRepository.findByBookerIdOrderByStartDesc(userId).stream()
                    .filter(booking -> booking.getStatus() == BookingStatus.WAITING).toList();
        }
        if (state == BookingState.REJECTED) {
            return bookingRepository.findByBookerIdOrderByStartDesc(userId).stream()
                    .filter(booking ->  booking.getStatus() == BookingStatus.REJECTED).toList();
        }
        throw new IllegalArgumentException();
    }

    @Override
    public List<Booking> getBookingsByOwnerId(Long ownerId, BookingState state) {
        if (state == BookingState.ALL) {
            return  bookingRepository.findByItemUserIdOrderByStartDesc(ownerId);
        }
        LocalDateTime now = LocalDateTime.now();
        if (state == BookingState.CURRENT) {
            return bookingRepository.findByItemUserIdOrderByStartDesc(ownerId).stream()
                    .filter(booking -> booking.getStart().isBefore(now) && booking.getEnd().isAfter(now)).toList();
        }
        if (state == BookingState.PAST) {
            return bookingRepository.findByItemUserIdOrderByStartDesc(ownerId).stream()
                    .filter(booking -> booking.getEnd().isBefore(now)).toList();
        }
        if (state == BookingState.FUTURE) {
            return bookingRepository.findByItemUserIdOrderByStartDesc(ownerId).stream()
                    .filter(booking ->  booking.getStart().isAfter(now)).toList();
        }
        if (state == BookingState.WAITING) {
            return bookingRepository.findByItemUserIdOrderByStartDesc(ownerId).stream()
                    .filter(booking -> booking.getStatus() == BookingStatus.WAITING).toList();
        }
        if (state == BookingState.REJECTED) {
            return bookingRepository.findByItemUserIdOrderByStartDesc(ownerId).stream()
                    .filter(booking ->  booking.getStatus() == BookingStatus.REJECTED).toList();
        }
        throw new IllegalArgumentException();
    }
}
