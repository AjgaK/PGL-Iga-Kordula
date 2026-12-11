package iga.pgligakordula.event;

import iga.pgligakordula.service.EmailService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.MailException;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
@RequiredArgsConstructor
@Slf4j
public class ReservationEventListener {

    private final EmailService emailService;

    @TransactionalEventListener(
            phase = TransactionPhase.AFTER_COMMIT
    )
    public void handleReservationCreated(
            ReservationCreatedEvent event) {

        try {
            emailService.sendEmail(
                    event.reservation()
            );
        } catch (MailException exception) {
            log.error(
                    "Failed to send confirmation for reservation {}",
                    event.reservation().reservationNumber(),
                    exception
            );
        }
    }
}
