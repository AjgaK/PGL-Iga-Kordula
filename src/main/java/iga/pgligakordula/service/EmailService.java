package iga.pgligakordula.service;

import iga.pgligakordula.dto.ReservationResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import java.time.format.DateTimeFormatter;

@Service
@RequiredArgsConstructor
public class EmailService {
    private final JavaMailSender mailSender;

    public void sendEmail (ReservationResponse reservation) {
        SimpleMailMessage mailMessage = new SimpleMailMessage();

        mailMessage.setFrom("reservations@pgl.pl");
        mailMessage.setTo(reservation.passengerEmail());
        mailMessage.setSubject("Reservation confirmation");
        mailMessage.setText("""
                Dear %s,

                Your reservation has been successfully created.

                Reservation number: %s
                Flight number: %s
                Departure time: %s
                Seat number: %s

                Thank you for your reservation!
                """.formatted(
                reservation.passengerFullName(),
                reservation.reservationNumber(),
                reservation.flightNumber(),
                reservation.departureTime().format(
                        DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm")
                ),
                reservation.seatNumber()
        ));

        mailSender.send(mailMessage);
    }
}
