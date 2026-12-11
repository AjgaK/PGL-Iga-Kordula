package iga.pgligakordula.dto;

import iga.pgligakordula.model.FlightType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.time.LocalDateTime;

public record FlightRequest(
        @NotBlank
        String departurePlace,
        @NotBlank
        String arrivalPlace,
        @Positive
        @NotNull
        Integer durationMinutes,
        @NotNull
        LocalDateTime departureTime,
        @NotBlank
        String flightNumber,
        @NotNull
        FlightType flightType,
        @Positive
        @NotNull
        Integer totalSeats
) {
}
