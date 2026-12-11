package iga.pgligakordula.dto;

import iga.pgligakordula.model.FlightType;

import java.time.LocalDateTime;

public record FlightResponse(
        Long id,
        String departurePlace,
        String arrivalPlace,
        Integer durationMinutes,
        LocalDateTime departureTime,
        String flightNumber,
        FlightType flightType,
        Integer totalSeats
) {
}
