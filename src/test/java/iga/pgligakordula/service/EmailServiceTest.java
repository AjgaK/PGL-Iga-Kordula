package iga.pgligakordula.service;

import iga.pgligakordula.dto.ReservationResponse;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class EmailServiceTest {

    @Mock
    private JavaMailSender mailSender;

    @InjectMocks
    private EmailService emailService;

    @Test
    void shouldSendReservationConfirmation() {
        ReservationResponse reservation =
                new ReservationResponse(
                        1L,
                        "RESERVATION-1576",
                        "7B",
                        1L,
                        "LO535",
                        LocalDateTime.of(2027, 7, 15, 12, 30),
                        1L,
                        "Stefan Batory",
                        "stefan.batory@gmail.com",
                        "+48500000001",
                        false
                );

        emailService.sendEmail(reservation);

        ArgumentCaptor<SimpleMailMessage> messageCaptor =
                ArgumentCaptor.forClass(SimpleMailMessage.class);

        verify(mailSender).send(messageCaptor.capture());

        SimpleMailMessage message = messageCaptor.getValue();

        assertArrayEquals(
                new String[]{"stefan.batory@gmail.com"},
                message.getTo()
        );

        assertEquals(
                "Reservation confirmation",
                message.getSubject()
        );

        assertNotNull(message.getText());

        assertTrue(message.getText().contains("Stefan Batory"));
        assertTrue(message.getText().contains("RESERVATION-1576"));
        assertTrue(message.getText().contains("LO535"));
        assertTrue(message.getText().contains("15.07.2027 12:30"));
        assertTrue(message.getText().contains("7B"));
    }
}
