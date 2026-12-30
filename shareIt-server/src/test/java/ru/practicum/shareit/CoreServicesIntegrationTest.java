package ru.practicum.shareit;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.test.context.ActiveProfiles;
import ru.practicum.shareit.booking.Booking;
import ru.practicum.shareit.booking.BookingRepository;
import ru.practicum.shareit.booking.BookingService;
import ru.practicum.shareit.booking.BookingState;
import ru.practicum.shareit.booking.BookingStatus;
import ru.practicum.shareit.booking.dto.NewBookingDto;
import ru.practicum.shareit.exception.EmailConflictException;
import ru.practicum.shareit.exception.UserNotFoundException;
import ru.practicum.shareit.item.CommentRepository;
import ru.practicum.shareit.item.ItemRepository;
import ru.practicum.shareit.item.ItemService;
import ru.practicum.shareit.item.model.Comment;
import ru.practicum.shareit.item.model.Item;
import ru.practicum.shareit.request.ItemRequestRepository;
import ru.practicum.shareit.user.User;
import ru.practicum.shareit.user.UserRepository;
import ru.practicum.shareit.user.UserService;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class CoreServicesIntegrationTest {
    @Autowired
    private UserService userService;
    @Autowired
    private ItemService itemService;
    @Autowired
    private BookingService bookingService;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private ItemRepository itemRepository;
    @Autowired
    private BookingRepository bookingRepository;
    @Autowired
    private CommentRepository commentRepository;
    @Autowired
    private ItemRequestRepository itemRequestRepository;

    @BeforeEach
    void setUp() {
        bookingRepository.deleteAll();
        commentRepository.deleteAll();
        itemRepository.deleteAll();
        itemRequestRepository.deleteAll();
        userRepository.deleteAll();
    }

    @Test
    void duplicateEmailIsRejectedOnCreateAndUpdate() {
        User first = createUser("first@example.com", "First");
        User second = createUser("second@example.com", "Second");
        assertThrows(EmailConflictException.class, () -> createUser(first.getEmail(), "Duplicate"));
        User update = new User();
        update.setId(second.getId());
        update.setEmail(first.getEmail());
        assertThrows(EmailConflictException.class, () -> userService.updateUser(update));
    }

    @Test
    void userCanBeCreatedReadUpdatedAndDeleted() {
        User user = createUser("one@example.com", "One");
        assertNotNull(user.getId());
        assertEquals(1, userService.getAllUsers().size());

        User update = new User();
        update.setId(user.getId());
        update.setName("Updated");
        User updated = userService.updateUser(update);
        assertEquals("Updated", updated.getName());
        assertEquals(user.getId(), userService.getUserById(user.getId()).getId());

        userService.deleteUserById(user.getId());
        assertThrows(UserNotFoundException.class, () -> userService.getUserById(user.getId()));
    }

    @Test
    void itemSearchUpdateAndCommentUsePersistedData() {
        User owner = createUser("owner@example.com", "Owner");
        User booker = createUser("booker@example.com", "Booker");
        Item availableItem = createItem("Cordless Drill", owner.getId(), true);
        createItem("Unavailable drill", owner.getId(), false);

        assertEquals(1, itemService.searchItem("DRILL").size());
        Item update = new Item();
        update.setId(availableItem.getId());
        update.setName("Updated drill");
        assertEquals("Updated drill", itemService.updateItem(update, owner.getId()).getName());
        assertEquals(2, itemService.getItems(owner.getId()).size());

        Booking completedBooking = new Booking();
        completedBooking.setItem(availableItem);
        completedBooking.setBooker(booker);
        completedBooking.setStart(LocalDateTime.now().minusDays(2));
        completedBooking.setEnd(LocalDateTime.now().minusDays(1));
        completedBooking.setStatus(BookingStatus.APPROVED);
        bookingRepository.save(completedBooking);

        Comment comment = itemService.createComment(availableItem.getId(), booker.getId(), "Worked well");
        assertNotNull(comment.getId());
        assertEquals(1, itemService.getCommentsByItemId(availableItem.getId()).size());
        assertEquals(1, itemService.getCommentsByItemIds(List.of(availableItem.getId())).size());
    }

    @Test
    void bookingCanBeCreatedApprovedListedAndFoundAroundNow() {
        User owner = createUser("owner@example.com", "Owner");
        User booker = createUser("booker@example.com", "Booker");
        Item item = createItem("Hammer", owner.getId(), true);

        NewBookingDto newBookingDto = new NewBookingDto();
        newBookingDto.setItemId(item.getId());
        newBookingDto.setStart(LocalDateTime.now().plusDays(2));
        newBookingDto.setEnd(LocalDateTime.now().plusDays(3));
        Booking booking = bookingService.createBooking(newBookingDto, booker.getId());
        assertEquals(BookingStatus.WAITING, booking.getStatus());

        Booking approved = bookingService.approveBooking(booking.getId(), owner.getId(), true);
        assertEquals(BookingStatus.APPROVED, approved.getStatus());
        assertEquals(booking.getId(), bookingService.getBookingById(booking.getId(), booker.getId()).getId());
        assertEquals(1, bookingService.getBookingsByUserId(booker.getId(), BookingState.ALL).size());
        assertEquals(1, bookingService.getBookingsByOwnerId(owner.getId(), BookingState.ALL).size());

        Booking past = new Booking();
        past.setItem(item);
        past.setBooker(booker);
        past.setStart(LocalDateTime.now().minusDays(5));
        past.setEnd(LocalDateTime.now().minusDays(4));
        past.setStatus(BookingStatus.APPROVED);
        bookingRepository.save(past);
        Booking future = new Booking();
        future.setItem(item);
        future.setBooker(booker);
        future.setStart(LocalDateTime.now().plusDays(5));
        future.setEnd(LocalDateTime.now().plusDays(6));
        future.setStatus(BookingStatus.APPROVED);
        bookingRepository.save(future);

        assertTrue(bookingService.getLastBooking(item.getId()).isBefore(LocalDateTime.now()));
        assertTrue(bookingService.getNextBooking(item.getId()).isAfter(LocalDateTime.now()));
        assertEquals(3, bookingService.getApprovedBookingsByItemIds(List.of(item.getId())).size());
    }

    private User createUser(String email, String name) {
        User user = new User();
        user.setEmail(email);
        user.setName(name);
        return userService.createUser(user);
    }

    private Item createItem(String name, Long ownerId, boolean available) {
        Item item = new Item();
        item.setName(name);
        item.setDescription("Test description");
        item.setAvailable(available);
        return itemService.createItem(item, ownerId);
    }
}
