package com.polishpro.backend.event;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import java.time.format.DateTimeFormatter;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class BookingEmailListener {

    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("d MMM yyyy");

    private final JavaMailSender mailSender;

    @Value("${app.mail.from}")
    private String from;

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onBookingApproved(BookingApprovedEvent e) {
        String text = """
                Hello %s,

                Good news! Your booking #%d has been confirmed.

                Confirmed date: %s
                Address: %s

                Services:
                %s

                Total: Rs. %s

                Log in to PolishPro and open My bookings to complete the payment.

                Thank you,
                PolishPro
                """.formatted(
                e.customerName(),
                e.bookingId(),
                e.confirmedDate().format(DATE),
                e.address(),
                bullets(e.lines()),
                String.format("%,d", e.total()));

        send(e.customerEmail(),
                "Your PolishPro booking #" + e.bookingId() + " is confirmed",
                text,
                e.bookingId());
    }

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onBookingRejected(BookingRejectedEvent e) {
        String text = """
                Hello %s,

                We are sorry, but we could not confirm your booking #%d.

                Preferred date: %s

                Services:
                %s

                Total: Rs. %s

                You are welcome to place a new booking from your PolishPro dashboard.

                Thank you,
                PolishPro
                """.formatted(
                e.customerName(),
                e.bookingId(),
                e.preferredDate().format(DATE),
                bullets(e.lines()),
                String.format("%,d", e.total()));

        send(e.customerEmail(),
                "Update on your PolishPro booking #" + e.bookingId(),
                text,
                e.bookingId());
    }

    private String bullets(List<String> lines) {
        return String.join("\n", lines.stream().map(line -> "- " + line).toList());
    }

    private void send(String to, String subject, String text, Long bookingId) {
        try {
            SimpleMailMessage mail = new SimpleMailMessage();
            mail.setFrom(from);
            mail.setTo(to);
            mail.setSubject(subject);
            mail.setText(text);

            mailSender.send(mail);
            log.info("Email '{}' sent for booking {}", subject, bookingId);
        } catch (Exception ex) {
            log.error("Could not send email for booking {}", bookingId, ex);
        }
    }
}