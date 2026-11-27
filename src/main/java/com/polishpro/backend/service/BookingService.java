package com.polishpro.backend.service;

import com.polishpro.backend.dto.*;
import com.polishpro.backend.entity.*;
import com.polishpro.backend.event.BookingApprovedEvent;
import com.polishpro.backend.event.BookingRejectedEvent;
import com.polishpro.backend.repository.BookingRepository;
import com.polishpro.backend.repository.ReviewRepository;
import com.polishpro.backend.repository.ServiceItemRepository;
import com.polishpro.backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class BookingService {

    // Saved as the remark when a customer cancels (the React pages check for this same text)
    public static final String CANCELLED_BY_CUSTOMER = "Cancelled by customer";

    private final BookingRepository bookingRepository;
    private final ServiceItemRepository itemRepository;
    private final UserRepository userRepository;
    private final ReviewRepository reviewRepository;
    private final ApplicationEventPublisher eventPublisher;

    // ---------- Customer ----------

    @Transactional
    public BookingResponse create(String email, BookingRequest req) {
        User customer = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User not found"));

        Booking booking = Booking.builder()
                .customer(customer)
                .phone(req.phone().trim())
                .address(req.address().trim())
                .preferredDate(req.preferredDate())
                .status(BookingStatus.PENDING)
                .verified(false)
                .createdAt(LocalDateTime.now())
                .build();

        int total = 0;
        for (BookingItemRequest line : req.items()) {
            ServiceItem item = itemRepository.findById(line.itemId())
                    .filter(ServiceItem::isActive)
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.BAD_REQUEST, "A service in your cart is no longer available"));

            booking.getItems().add(BookingItem.builder()
                    .booking(booking)
                    .serviceName(item.getName())
                    .categoryTitle(item.getCategory().getTitle())
                    .price(item.getPrice())
                    .quantity(line.quantity())
                    .build());

            total += item.getPrice() * line.quantity();   // price comes from the database
        }
        booking.setTotalAmount(total);

        return toResponse(bookingRepository.save(booking));
    }

    @Transactional(readOnly = true)
    public List<BookingResponse> getMine(String email) {
        return bookingRepository.findByCustomerEmailOrderByIdDesc(email).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public BookingResponse cancel(String email, Long id) {
        Booking booking = bookingRepository.findById(id)
                .filter(b -> b.getCustomer().getEmail().equalsIgnoreCase(email))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Booking not found"));

        if (booking.getStatus() == BookingStatus.REJECTED) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "This booking is already cancelled or rejected");
        }
        if (booking.getReview() != null) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "A reviewed booking cannot be cancelled");
        }

        booking.setRemarks(CANCELLED_BY_CUSTOMER);
        booking.setStatus(BookingStatus.REJECTED);
        return toResponse(bookingRepository.save(booking));
    }

    @Transactional
    public BookingResponse submitReview(String email, Long id, ReviewRequest req) {
        Booking booking = bookingRepository.findById(id)
                .filter(b -> b.getCustomer().getEmail().equalsIgnoreCase(email))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Booking not found"));

        if (booking.getStatus() != BookingStatus.APPROVED || !booking.isReviewEnabled()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Review is not enabled for this booking");
        }
        if (booking.getReview() != null) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "You have already reviewed this booking");
        }

        Review review = Review.builder()
                .booking(booking)
                .email(booking.getCustomer().getEmail())
                .phone(booking.getPhone())
                .rating(req.rating())
                .message(req.message().trim())
                .createdAt(LocalDateTime.now())
                .build();

        booking.setReview(reviewRepository.save(review));
        return toResponse(booking);
    }

    // ---------- Admin ----------

    @Transactional(readOnly = true)
    public List<BookingResponse> getAll() {
        return bookingRepository.findAllByOrderByIdDesc().stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public BookingResponse setVerified(Long id, boolean verified) {
        Booking booking = findPending(id);
        booking.setVerified(verified);
        return toResponse(bookingRepository.save(booking));
    }

    @Transactional
    public BookingResponse approve(Long id, ApproveRequest req) {
        Booking booking = findPending(id);
        if (!booking.isVerified()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Verify the booking before approving");
        }
        booking.setConfirmedDate(req.confirmedDate());
        booking.setConfirmedName(req.confirmedName().trim());
        booking.setStatus(BookingStatus.APPROVED);

        Booking saved = bookingRepository.save(booking);

        // The email is sent after this transaction commits (see BookingEmailListener)
        eventPublisher.publishEvent(new BookingApprovedEvent(
                saved.getId(),
                saved.getCustomer().getName(),
                saved.getCustomer().getEmail(),
                saved.getConfirmedDate(),
                saved.getAddress(),
                lineSummary(saved),
                saved.getTotalAmount()));

        return toResponse(saved);
    }

    @Transactional
    public BookingResponse reject(Long id, RejectRequest req) {
        Booking booking = findPending(id);
        booking.setRemarks(req.remarks().trim());
        booking.setStatus(BookingStatus.REJECTED);

        Booking saved = bookingRepository.save(booking);

        eventPublisher.publishEvent(new BookingRejectedEvent(
                saved.getId(),
                saved.getCustomer().getName(),
                saved.getCustomer().getEmail(),
                saved.getPreferredDate(),
                lineSummary(saved),
                saved.getTotalAmount()));

        return toResponse(saved);
    }

    @Transactional
    public BookingResponse enableReview(Long id) {
        Booking booking = bookingRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Booking not found"));

        if (booking.getStatus() != BookingStatus.APPROVED) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Only accepted orders can have reviews enabled");
        }

        booking.setReviewEnabled(true);
        return toResponse(bookingRepository.save(booking));
    }

    // ---------- helpers ----------

    private Booking findPending(Long id) {
        Booking booking = bookingRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Booking not found"));

        if (booking.getStatus() != BookingStatus.PENDING) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "This booking has already been decided");
        }
        return booking;
    }

    private List<String> lineSummary(Booking booking) {
        return booking.getItems().stream()
                .map(i -> i.getServiceName() + " x " + i.getQuantity())
                .toList();
    }

    private BookingResponse toResponse(Booking b) {
        List<BookingItemResponse> lines = b.getItems().stream()
                .map(i -> new BookingItemResponse(
                        i.getServiceName(), i.getCategoryTitle(), i.getPrice(), i.getQuantity()))
                .toList();

        Review review = b.getReview();

        return new BookingResponse(
                b.getId(),
                b.getCustomer().getName(),
                b.getCustomer().getEmail(),
                b.getPhone(),
                b.getAddress(),
                b.getPreferredDate(),
                b.getConfirmedDate(),
                b.getConfirmedName(),
                b.getRemarks(),
                b.isReviewEnabled(),
                review == null ? null : review.getRating(),
                review == null ? null : review.getMessage(),
                b.getStatus().name(),
                b.isVerified(),
                b.getTotalAmount(),
                b.getCreatedAt(),
                lines);
    }
}