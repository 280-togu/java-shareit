package ru.practicum.shareit.booking;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ru.practicum.shareit.booking.dto.NewBookingDto;
import ru.practicum.shareit.exception.BadRequestException;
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
        if (newBookingDto == null
                || newBookingDto.getItemId() == null
                || newBookingDto.getStart() == null
                || newBookingDto.getEnd() == null) {
            throw new BadRequestException("Вещь, дата начала и дата окончания обязательны");
        }
        Item item = itemService.getItemById(newBookingDto.getItemId());
        User user = userService.getUserById(userId);
        if (item.getUser().getId().equals(userId)) {
            throw new BadRequestException("Пользователь не может забронировать свою вещь");
        }
        if (item.getAvailable()) {
            if (newBookingDto.getStart().isAfter(newBookingDto.getEnd()) || newBookingDto.getStart().isEqual(newBookingDto.getEnd())) {
                throw new BadRequestException("Дата начала бронирования должна быть раньше даты окончания бронирования");
            }
            if (newBookingDto.getStart().isBefore(LocalDateTime.now())) {
                throw new BadRequestException("Дата начала бронирования не может быть в прошлом");
            }
            if (bookingRepository.existsByItem_IdAndStatusAndStartBeforeAndEndAfter(item.getId(), BookingStatus.APPROVED, newBookingDto.getEnd(), newBookingDto.getStart())) {
                throw new BadRequestException("Вещь уже забронирована на эти даты.");
            }
            Booking booking = new Booking();
            booking.setItem(item);
            booking.setBooker(user);
            booking.setStart(newBookingDto.getStart());
            booking.setEnd(newBookingDto.getEnd());
            booking.setStatus(BookingStatus.WAITING);
            return bookingRepository.save(booking);
        } else {
            throw new BadRequestException("Вещь недоступна для бронирования");
        }
    }

    @Override
    public Booking approveBooking(Long bookingId, Long userId, Boolean approved) {
        Booking booking = bookingRepository.findById(bookingId).orElseThrow(() -> new BookingNotFoundException("Бронирование с id " + bookingId + " не найдено"));
        if (approved == null) {
            throw new BadRequestException("Статус подтверждения не может быть пустым");
        }
        if (!booking.getItem().getUser().getId().equals(userId)) {
            throw new ItemAccessDeniedException("Пользователь не является владельцем вещи");
        }
        if (booking.getStatus() != BookingStatus.WAITING) {
            throw new BadRequestException("Бронирование уже было подтверждено или отклонено");
        }
        if (approved) {
            if (bookingRepository.existsByItem_IdAndStatusAndStartBeforeAndEndAfter(booking.getItem().getId(), BookingStatus.APPROVED, booking.getEnd(), booking.getStart())) {
                throw new BadRequestException("Вещь уже забронирована на эти даты.");
            }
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
        userService.getUserById(userId);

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
                    .filter(booking -> booking.getStart().isAfter(now)).toList();
        }
        if (state == BookingState.WAITING) {
            return bookingRepository.findByBookerIdOrderByStartDesc(userId).stream()
                    .filter(booking -> booking.getStatus() == BookingStatus.WAITING).toList();
        }
        if (state == BookingState.REJECTED) {
            return bookingRepository.findByBookerIdOrderByStartDesc(userId).stream()
                    .filter(booking -> booking.getStatus() == BookingStatus.REJECTED).toList();
        }
        throw new BadRequestException("Недопустимое состояние бронирования.");
    }

    @Override
    public List<Booking> getBookingsByOwnerId(Long ownerId, BookingState state) {
        userService.getUserById(ownerId);

        if (state == BookingState.ALL) {
            return bookingRepository.findByItemUserIdOrderByStartDesc(ownerId);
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
                    .filter(booking -> booking.getStart().isAfter(now)).toList();
        }
        if (state == BookingState.WAITING) {
            return bookingRepository.findByItemUserIdOrderByStartDesc(ownerId).stream()
                    .filter(booking -> booking.getStatus() == BookingStatus.WAITING).toList();
        }
        if (state == BookingState.REJECTED) {
            return bookingRepository.findByItemUserIdOrderByStartDesc(ownerId).stream()
                    .filter(booking -> booking.getStatus() == BookingStatus.REJECTED).toList();
        }
        throw new BadRequestException("Недопустимое состояние бронирования.");
    }

    @Override
    public LocalDateTime getLastBooking(Long itemId) {
        return bookingRepository.findFirstByItem_IdAndStatusAndStartBeforeOrderByStartDesc(itemId, BookingStatus.APPROVED, LocalDateTime.now())
                .map(Booking::getStart).orElse(null);
    }

    @Override
    public LocalDateTime getNextBooking(Long itemId) {
        return bookingRepository.findFirstByItem_IdAndStatusAndStartAfterOrderByStartAsc(itemId, BookingStatus.APPROVED, LocalDateTime.now())
                .map(Booking::getStart).orElse(null);
    }

    @Override
    public List<Booking> getApprovedBookingsByItemIds(List<Long> itemIds) {
        return bookingRepository.findByItem_IdInAndStatus(itemIds, BookingStatus.APPROVED);
    }
}