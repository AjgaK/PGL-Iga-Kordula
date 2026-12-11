package iga.pgligakordula.dto;

import java.time.LocalDateTime;

public record ReservationResponse(
        Long id,
        String reservationNumber,
        String seatNumber,
        Long flightId,
        String flightNumber,
        LocalDateTime departureTime,
        Long passengerId,
        String passengerFullName,
        String passengerEmail,
        String passengerPhoneName,
        boolean hasDeparted
) {
}
